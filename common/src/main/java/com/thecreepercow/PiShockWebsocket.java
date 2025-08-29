package com.thecreepercow;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

public class PiShockWebsocket {
    private WebSocket socket;
    private final HttpClient httpClient;
    private final Gson gson;
    private final String username;
    private final String apiKey;
    private final String userId;
    private final String token;
    private final Consumer<String> messageHandler;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);
    private final AtomicBoolean isConnecting = new AtomicBoolean(false);
    private CompletableFuture<WebSocket> connectionFuture;
    
    // V2 API response structure
    public static class V2Response {
        public String ErrorCode;
        public boolean IsError;
        public String Message;
        public String OriginalCommand;
    }
    
    // Command structure for sending shocks
    public static class ShockCommand {
        public String id;
        public String m; // 'v', 's', 'b', or 'e'
        public int i; // intensity
        public int d; // duration in milliseconds
        public boolean r; // repeating
        public LogInfo l;
        
        public static class LogInfo {
            public String u; // userID
            public String ty; // 'sc' for ShareCode, 'api' for Normal
            public boolean w; // warning_flag
            public boolean h; // hold
            public String o; // origin
        }
    }
    
    /**
     * Constructor for V2 API using Username + API Key with message handler
     */
    public PiShockWebsocket(String username, String apiKey, Consumer<String> messageHandler) {
        this.username = username;
        this.apiKey = apiKey;
        this.userId = null;
        this.token = null;
        this.messageHandler = messageHandler;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }
    
    /**
     * Constructor for V2 API using Username + API Key without message handler
     */
    public PiShockWebsocket(String username, String apiKey) {
        this.username = username;
        this.apiKey = apiKey;
        this.userId = null;
        this.token = null;
        this.messageHandler = null;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }
    
    /**
     * Constructor for V2 API using UserId + Token with message handler
     */
    public PiShockWebsocket(String userId, String token, boolean useToken, Consumer<String> messageHandler) {
        this.username = null;
        this.apiKey = null;
        this.userId = userId;
        this.token = token;
        this.messageHandler = messageHandler;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }
    
    /**
     * Constructor for V2 API using UserId + Token without message handler
     */
    public PiShockWebsocket(String userId, String token, boolean useToken) {
        this.username = null;
        this.apiKey = null;
        this.userId = userId;
        this.token = token;
        this.messageHandler = null;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }
    
    /**
     * Ensure connection is established before sending commands
     */
    private CompletableFuture<Void> ensureConnected() {
        if (isConnected.get()) {
            return CompletableFuture.completedFuture(null);
        }
        
        if (isConnecting.get()) {
            // Wait for existing connection attempt
            return connectionFuture.thenApply(ws -> null);
        }
        
        isConnecting.set(true);
        connectionFuture = connect();
        
        return connectionFuture.thenAccept(ws -> {
            isConnecting.set(false);
        }).exceptionally(throwable -> {
            isConnecting.set(false);
            throw new RuntimeException("Failed to connect to PiShock WebSocket", throwable);
        });
    }
    
    /**
     * Connect to the PiShock WebSocket broker
     */
    private CompletableFuture<WebSocket> connect() {
        String uri;
        
        if (username != null && apiKey != null) {
            // V2 Option 1: Username + API Key
            uri = String.format("wss://broker.pishock.com/v2?Username=%s&ApiKey=%s", username, apiKey);
        } else {
            // V2 Option 2: UserId + Token
            uri = String.format("wss://broker.pishock.com/v2?UserId=%s&Token=%s", userId, token);
        }
        
        return httpClient.newWebSocketBuilder()
                .buildAsync(URI.create(uri), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket webSocket) {
                        socket = webSocket;
                        isConnected.set(true);
                        if (messageHandler != null) {
                            messageHandler.accept("Connected to PiShock WebSocket");
                        }
                    }
                    
                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        String message = data.toString();
                        if (messageHandler != null) {
                            messageHandler.accept(message);
                        }
                        return CompletableFuture.completedFuture(null);
                    }
                    
                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        isConnected.set(false);
                        if (messageHandler != null) {
                            messageHandler.accept("WebSocket error: " + error.getMessage());
                        }
                    }
                    
                    @Override
                    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                        isConnected.set(false);
                        if (messageHandler != null) {
                            messageHandler.accept("WebSocket closed: " + reason);
                        }
                        return CompletableFuture.completedFuture(null);
                    }
                });
    }
    
    /**
     * Send a ping to verify connection
     */
    public CompletableFuture<Void> ping() {
        return ensureConnected().thenRun(() -> {
            JsonObject pingCommand = new JsonObject();
            pingCommand.addProperty("Operation", "PING");
            socket.sendText(gson.toJson(pingCommand), true);
        });
    }
    
    /**
     * Subscribe to ping and log channels
     */
    public CompletableFuture<Void> subscribe(List<String> targets) {
        return ensureConnected().thenRun(() -> {
            JsonObject subscribeCommand = new JsonObject();
            subscribeCommand.addProperty("Operation", "SUBSCRIBE");
            JsonArray targetsArray = new JsonArray();
            for (String target : targets) {
                targetsArray.add(target);
            }
            subscribeCommand.add("Targets", targetsArray);
            socket.sendText(gson.toJson(subscribeCommand), true);
        });
    }
    
    /**
     * Unsubscribe from all channels
     */
    public CompletableFuture<Void> unsubscribeAll() {
        return ensureConnected().thenRun(() -> {
            JsonObject unsubscribeCommand = new JsonObject();
            unsubscribeCommand.addProperty("Operation", "UNSUBSCRIBE");
            JsonArray targetsArray = new JsonArray();
            targetsArray.add("*");
            unsubscribeCommand.add("Targets", targetsArray);
            socket.sendText(gson.toJson(unsubscribeCommand), true);
        });
    }
    
    /**
     * Unsubscribe from specific channels
     */
    public CompletableFuture<Void> unsubscribe(List<String> targets) {
        return ensureConnected().thenRun(() -> {
            JsonObject unsubscribeCommand = new JsonObject();
            unsubscribeCommand.addProperty("Operation", "UNSUBSCRIBE");
            JsonArray targetsArray = new JsonArray();
            for (String target : targets) {
                targetsArray.add(target);
            }
            unsubscribeCommand.add("Targets", targetsArray);
            socket.sendText(gson.toJson(unsubscribeCommand), true);
        });
    }
    
    /**
     * Send a shock command
     */
    public CompletableFuture<Void> sendShock(String channel, ShockCommand command) {
        return ensureConnected().thenRun(() -> {
            JsonObject publishCommand = new JsonObject();
            publishCommand.addProperty("Operation", "PUBLISH");
            
            JsonArray publishCommands = new JsonArray();
            JsonObject publishCommandItem = new JsonObject();
            publishCommandItem.addProperty("Target", channel);
            publishCommandItem.add("Body", gson.toJsonTree(command));
            publishCommands.add(publishCommandItem);
            publishCommand.add("PublishCommands", publishCommands);
            
            socket.sendText(gson.toJson(publishCommand), true);
        });
    }
    
    /**
     * Create a shock command with all parameters
     */
    public static ShockCommand createShockCommand(String shockerId, String mode, int intensity, int duration, 
                                                 boolean repeating, String userId, String type, 
                                                 boolean warning, boolean hold, String origin) {
        ShockCommand command = new ShockCommand();
        command.id = shockerId;
        command.m = mode;
        command.i = intensity;
        command.d = duration;
        command.r = repeating;
        
        ShockCommand.LogInfo logInfo = new ShockCommand.LogInfo();
        logInfo.u = userId;
        logInfo.ty = type;
        logInfo.w = warning;
        logInfo.h = hold;
        logInfo.o = origin;
        command.l = logInfo;
        
        return command;
    }
    
    /**
     * Create a simple shock command with basic parameters
     */
    public static ShockCommand createSimpleShockCommand(String shockerId, String mode, int intensity, int duration, String userId) {
        return createShockCommand(shockerId, mode, intensity, duration, true, userId, "api", false, false, "PiShockMod");
    }
    
    /**
     * Close the WebSocket connection
     */
    public void disconnect() {
        if (socket != null && isConnected.get()) {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "Disconnecting");
            isConnected.set(false);
        }
    }
    
    /**
     * Check if the WebSocket is connected
     */
    public boolean isConnected() {
        return isConnected.get();
    }
    
    /**
     * Check if the WebSocket is currently connecting
     */
    public boolean isConnecting() {
        return isConnecting.get();
    }
}
