package com.thecreepercow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * PiShock Authentication Server
 * 
 * This class implements a local HTTP server that receives PiShock credentials
 * from the web authentication app and provides them to the Minecraft mod.
 * 
 * The server runs on localhost:7638 and accepts POST requests at /auth endpoint.
 */
public class PiShockAuthentication {
    
    private static final int PORT = 7638;
    private static final String AUTH_ENDPOINT = "/auth";
    private static final Gson GSON = new GsonBuilder().create();
    
    private com.sun.net.httpserver.HttpServer server;
    private String userId;
    private String token;
    private LocalDateTime lastAuthTime;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    
    /**
     * Data class for authentication requests from the web app
     */
    public static class AuthRequest {
        public String userId;
        public String token;
        public String timestamp;
    }
    
    /**
     * Response class for authentication responses
     */
    public static class AuthResponse {
        public String status;
        public String message;
        public String timestamp;
        
        public AuthResponse(String status, String message) {
            this.status = status;
            this.message = message;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }
    
    /**
     * Starts the authentication server
     * 
     * @throws IOException if the server cannot be started
     */
    public void start() throws IOException {
        if (isRunning.get()) {
            System.out.println("[PiShock] Authentication server is already running");
            return;
        }
        
        try {
            server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress("localhost", PORT), 0);
            server.createContext(AUTH_ENDPOINT, new AuthHandler());
            server.setExecutor(Executors.newFixedThreadPool(1));
            server.start();
            
            isRunning.set(true);
            System.out.println("[PiShock] Authentication server started on localhost:" + PORT);
            System.out.println("[PiShock] Waiting for credentials from web app...");
            
        } catch (IOException e) {
            System.err.println("[PiShock] Failed to start authentication server: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Stops the authentication server
     */
    public void stop() {
        if (!isRunning.get()) {
            return;
        }
        
        if (server != null) {
            server.stop(0);
            server = null;
        }
        
        isRunning.set(false);
        System.out.println("[PiShock] Authentication server stopped");
    }
    
    /**
     * Checks if the server is currently running
     * 
     * @return true if the server is running, false otherwise
     */
    public boolean isRunning() {
        return isRunning.get();
    }
    
    /**
     * Checks if valid credentials are available
     * 
     * @return true if credentials are available, false otherwise
     */
    public boolean hasCredentials() {
        return userId != null && token != null && !userId.isEmpty() && !token.isEmpty();
    }
    
    /**
     * Gets the current user ID
     * 
     * @return the user ID, or null if not available
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Gets the current authentication token
     * 
     * @return the token, or null if not available
     */
    public String getToken() {
        return token;
    }
    
    /**
     * Gets the timestamp of the last authentication
     * 
     * @return the last authentication time, or null if never authenticated
     */
    public LocalDateTime getLastAuthTime() {
        return lastAuthTime;
    }
    
    /**
     * Clears the stored credentials
     */
    public void clearCredentials() {
        userId = null;
        token = null;
        lastAuthTime = null;
        System.out.println("[PiShock] Credentials cleared");
    }
    
    /**
     * HTTP request handler for authentication endpoint
     */
    private class AuthHandler implements com.sun.net.httpserver.HttpHandler {
        
        @Override
        public void handle(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            
            try {
                if ("POST".equals(method)) {
                    handlePostRequest(exchange);
                } else if ("OPTIONS".equals(method)) {
                    handleOptionsRequest(exchange);
                } else {
                    sendErrorResponse(exchange, 405, "Method not allowed");
                }
            } catch (Exception e) {
                System.err.println("[PiShock] Error handling request: " + e.getMessage());
                sendErrorResponse(exchange, 500, "Internal server error");
            } finally {
                exchange.close();
            }
        }
        
        private void handlePostRequest(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
            // Read request body
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            
            try {
                // Parse JSON request
                AuthRequest authRequest = GSON.fromJson(requestBody, AuthRequest.class);
                
                if (authRequest == null || authRequest.userId == null || authRequest.token == null) {
                    sendErrorResponse(exchange, 400, "Invalid request: missing userId or token");
                    return;
                }
                
                // Store credentials
                userId = authRequest.userId;
                token = authRequest.token;
                lastAuthTime = LocalDateTime.now();
                
                // Log successful authentication
                System.out.println("[PiShock] ==========================================");
                System.out.println("[PiShock] CREDENTIALS RECEIVED!");
                System.out.println("[PiShock] ==========================================");
                System.out.println("[PiShock] User ID: " + userId);
                System.out.println("[PiShock] Token: " + maskToken(token));
                System.out.println("[PiShock] Timestamp: " + authRequest.timestamp);
                System.out.println("[PiShock] ==========================================");
                
                // Send success response
                AuthResponse response = new AuthResponse("success", "Credentials received successfully");
                sendJsonResponse(exchange, 200, response);
                
            } catch (JsonSyntaxException e) {
                System.err.println("[PiShock] Invalid JSON in request: " + e.getMessage());
                sendErrorResponse(exchange, 400, "Invalid JSON format");
            }
        }
        
        private void handleOptionsRequest(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
            // Handle CORS preflight requests
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            exchange.sendResponseHeaders(200, -1);
        }
        
        private void sendJsonResponse(com.sun.net.httpserver.HttpExchange exchange, int statusCode, Object response) throws IOException {
            String jsonResponse = GSON.toJson(response);
            byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
            
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            
            exchange.sendResponseHeaders(statusCode, responseBytes.length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        }
        
        private void sendErrorResponse(com.sun.net.httpserver.HttpExchange exchange, int statusCode, String message) throws IOException {
            AuthResponse errorResponse = new AuthResponse("error", message);
            sendJsonResponse(exchange, statusCode, errorResponse);
        }
        
        private String maskToken(String token) {
            if (token == null || token.length() <= 8) {
                return "***";
            }
            return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
        }
    }
    
    /**
     * Utility method to create and start the authentication server
     * 
     * @return the started PiShockAuthentication instance
     * @throws IOException if the server cannot be started
     */
    public static PiShockAuthentication createAndStart() throws IOException {
        PiShockAuthentication auth = new PiShockAuthentication();
        auth.start();
        return auth;
    }
    
    /**
     * Main method for testing the authentication server standalone
     * 
     * @param args command line arguments (ignored)
     */
    public static void main(String[] args) {
        System.out.println("PiShock Authentication Server Test");
        System.out.println("==================================");
        
        PiShockAuthentication auth = new PiShockAuthentication();
        
        try {
            auth.start();
            System.out.println("Server is running. Press Enter to stop...");
            System.in.read();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        } finally {
            auth.stop();
        }
    }
}
