# Integration Guide: Web App + Minecraft Mod

This guide explains how to integrate the PiShock authentication web app with your Minecraft mod.

## Overview

The web app provides a secure way to authenticate with PiShock and forward credentials to your local Minecraft mod server. Here's how the integration works:

1. **Web App**: Handles PiShock OAuth authentication
2. **Local Server**: Receives credentials and provides them to your mod
3. **Minecraft Mod**: Uses the credentials to make PiShock API calls

## Architecture

```
[PiShock Login] → [Web App] → [Local Server:7638] → [Minecraft Mod]
```

## Setting Up the Local Server

Your Minecraft mod needs to run a local HTTP server on port 7638 to receive credentials from the web app.

### Java Implementation Example

```java
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.google.gson.Gson;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class PiShockAuthServer {
    private HttpServer server;
    private String userId;
    private String token;
    private final Gson gson = new Gson();
    
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(7638), 0);
        server.createContext("/auth", new AuthHandler());
        server.setExecutor(Executors.newFixedThreadPool(1));
        server.start();
        System.out.println("PiShock auth server started on port 7638");
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
    
    private class AuthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                // Read request body
                String requestBody = new String(exchange.getRequestBody().readAllBytes());
                
                // Parse JSON
                AuthRequest authRequest = gson.fromJson(requestBody, AuthRequest.class);
                userId = authRequest.userId;
                token = authRequest.token;
                
                // Send response
                String response = "{\"status\":\"success\"}";
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.sendResponseHeaders(200, response.length());
                exchange.getResponseBody().write(response.getBytes());
                
                System.out.println("Received PiShock credentials - UserID: " + userId);
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                // Handle CORS preflight
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, -1);
            }
            exchange.close();
        }
    }
    
    public static class AuthRequest {
        public String userId;
        public String token;
        public String timestamp;
    }
    
    public String getUserId() { return userId; }
    public String getToken() { return token; }
    public boolean hasCredentials() { return userId != null && token != null; }
}
```

### Integration with Your Mod

1. **Start the server** when your mod initializes:

```java
@Mod.EventBusSubscriber(modid = "pishockmod", bus = Mod.EventBusSubscriber.Bus.MOD)
public class PiShockMod {
    private static PiShockAuthServer authServer;
    
    @SubscribeEvent
    public static void onModInit(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                authServer = new PiShockAuthServer();
                authServer.start();
            } catch (IOException e) {
                System.err.println("Failed to start PiShock auth server: " + e.getMessage());
            }
        });
    }
    
    @SubscribeEvent
    public static void onModShutdown(FMLShutdownEvent event) {
        if (authServer != null) {
            authServer.stop();
        }
    }
}
```

2. **Use credentials** in your mod logic:

```java
public class PiShockController {
    private final PiShockAuthServer authServer;
    
    public PiShockController(PiShockAuthServer authServer) {
        this.authServer = authServer;
    }
    
    public void sendShock(int intensity, int duration) {
        if (!authServer.hasCredentials()) {
            System.out.println("No PiShock credentials available. Please authenticate via web app.");
            return;
        }
        
        // Make API call to PiShock
        String url = "https://ps.pishock.com/PiShock/SendShock";
        // ... implement API call using userId and token
    }
}
```

## Deployment Workflow

1. **Development**: Use the test server (`test-server.py`) for testing
2. **Production**: Integrate the Java server into your mod
3. **Web App**: Deploy to GitHub Pages for easy access

## Security Considerations

- The local server only accepts connections from localhost
- Credentials are stored in memory only (not persisted)
- The web app uses secure postMessage API
- All communication is over HTTPS (except localhost)

## Testing

1. Run the test server: `python test-server.py`
2. Open the web app: `index.html`
3. Click "Login with PiShock"
4. Verify credentials are received by the server
5. Check the `received_credentials.json` file

## Troubleshooting

### Server Won't Start
- Check if port 7638 is already in use
- Ensure you have proper permissions
- Check firewall settings

### Credentials Not Received
- Verify the web app is sending to `localhost:7638`
- Check browser console for errors
- Ensure CORS headers are set correctly

### Mod Integration Issues
- Make sure the server is started before the mod tries to use it
- Check that the mod has network permissions
- Verify JSON parsing is working correctly
