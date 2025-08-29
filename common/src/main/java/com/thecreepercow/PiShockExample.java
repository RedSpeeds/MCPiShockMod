package com.thecreepercow;

import java.util.Arrays;
import java.util.List;

/**
 * Example usage of the PiShock WebSocket client (V2 API only)
 * This class demonstrates how to use all the methods available in the PiShockWebsocket class
 * Connection is now handled internally - just call the methods directly!
 */
public class PiShockExample {
    
    public static void main(String[] args) {
        // Example credentials (replace with your actual credentials)
        String username = "your_username";
        String apiKey = "your_api_key";
        String userId = "your_user_id";
        String token = "your_token";
        String shockerId = "your_shocker_id";
        String clientId = "your_client_id";
        
        // Example 1: V2 API with Username + API Key (with message handler)
        exampleWithApiKeyAndHandler(username, apiKey, shockerId, clientId);
        
        // Example 2: V2 API with Username + API Key (without message handler)
        exampleWithApiKeyNoHandler(username, apiKey, shockerId, clientId);
        
        // Example 3: V2 API with UserId + Token (with message handler)
        // exampleWithTokenAndHandler(userId, token, shockerId, clientId);
        
        // Example 4: V2 API with UserId + Token (without message handler)
        // exampleWithTokenNoHandler(userId, token, shockerId, clientId);
    }
    
    /**
     * Example using V2 API with Username + API Key (with message handler)
     * Connection is handled automatically - just call methods!
     */
    public static void exampleWithApiKeyAndHandler(String username, String apiKey, String shockerId, String clientId) {
        // Create WebSocket client with message handler
        PiShockWebsocket client = new PiShockWebsocket(username, apiKey, message -> {
            System.out.println("Received: " + message);
        });
        
        // No need to manually connect! Just call methods directly.
        // The client will automatically connect when needed.
        
        // Send a ping to verify connection (connection happens automatically)
        System.out.println("Sending ping...");
        client.ping().thenRun(() -> {
            System.out.println("Ping sent successfully!");
        });
        
        // Subscribe to ping and log channels
        List<String> targets = Arrays.asList(
            clientId + "-ping",
            clientId + "-log"
        );
        System.out.println("Subscribing to channels...");
        client.subscribe(targets).thenRun(() -> {
            System.out.println("Subscribed to channels!");
        });
        
        // Send a shock command
        System.out.println("Sending shock command...");
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
            shockerId, "v", 50, 1000, username
        );
        client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
            System.out.println("Shock command sent!");
        });
        
        // Unsubscribe from specific channels
        System.out.println("Unsubscribing from channels...");
        client.unsubscribe(targets).thenRun(() -> {
            System.out.println("Unsubscribed from channels!");
        });
        
        // Disconnect when done
        client.disconnect();
    }
    
    /**
     * Example using V2 API with Username + API Key (without message handler)
     * Perfect for cases where you don't need to handle subscription messages
     */
    public static void exampleWithApiKeyNoHandler(String username, String apiKey, String shockerId, String clientId) {
        // Create WebSocket client without message handler - simpler!
        PiShockWebsocket client = new PiShockWebsocket(username, apiKey);
        
        // No need to manually connect! Just call methods directly.
        // The client will automatically connect when needed.
        
        // Send a ping to verify connection (connection happens automatically)
        System.out.println("Sending ping...");
        client.ping().thenRun(() -> {
            System.out.println("Ping sent successfully!");
        });
        
        // Send a shock command directly - no need for subscription handling
        System.out.println("Sending shock command...");
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
            shockerId, "v", 50, 1000, username
        );
        client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
            System.out.println("Shock command sent!");
        });
        
        // Disconnect when done
        client.disconnect();
    }
    
    /**
     * Example using V2 API with UserId + Token (with message handler)
     * Connection is handled automatically - just call methods!
     */
    public static void exampleWithTokenAndHandler(String userId, String token, String shockerId, String clientId) {
        // Create WebSocket client with message handler
        PiShockWebsocket client = new PiShockWebsocket(userId, token, true, message -> {
            System.out.println("Received: " + message);
        });
        
        // No need to manually connect! Just call methods directly.
        // The client will automatically connect when needed.
        
        // Send a ping to verify connection (connection happens automatically)
        System.out.println("Sending ping...");
        client.ping().thenRun(() -> {
            System.out.println("Ping sent successfully!");
        });
        
        // Subscribe to ping and log channels
        List<String> targets = Arrays.asList(
            clientId + "-ping",
            clientId + "-log"
        );
        System.out.println("Subscribing to channels...");
        client.subscribe(targets).thenRun(() -> {
            System.out.println("Subscribed to channels!");
        });
        
        // Send a shock command with full parameters
        System.out.println("Sending shock command...");
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createShockCommand(
            shockerId, "s", 75, 2000, true, userId, "api", false, false, "PiShockMod Example"
        );
        client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
            System.out.println("Shock command sent!");
        });
        
        // Unsubscribe from all channels
        System.out.println("Unsubscribing from all channels...");
        client.unsubscribeAll().thenRun(() -> {
            System.out.println("Unsubscribed from all channels!");
        });
        
        // Disconnect when done
        client.disconnect();
    }
    
    /**
     * Example using V2 API with UserId + Token (without message handler)
     * Perfect for cases where you don't need to handle subscription messages
     */
    public static void exampleWithTokenNoHandler(String userId, String token, String shockerId, String clientId) {
        // Create WebSocket client without message handler - simpler!
        PiShockWebsocket client = new PiShockWebsocket(userId, token, true);
        
        // No need to manually connect! Just call methods directly.
        // The client will automatically connect when needed.
        
        // Send a ping to verify connection (connection happens automatically)
        System.out.println("Sending ping...");
        client.ping().thenRun(() -> {
            System.out.println("Ping sent successfully!");
        });
        
        // Send a shock command directly - no need for subscription handling
        System.out.println("Sending shock command...");
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createShockCommand(
            shockerId, "s", 75, 2000, true, userId, "api", false, false, "PiShockMod Example"
        );
        client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
            System.out.println("Shock command sent!");
        });
        
        // Disconnect when done
        client.disconnect();
    }
    
    /**
     * Simple example showing the most basic usage without message handler
     */
    public static void simpleExampleNoHandler(String username, String apiKey, String shockerId, String clientId) {
        // Create client without message handler - simplest possible usage
        PiShockWebsocket client = new PiShockWebsocket(username, apiKey);
        
        // Just send a shock - connection happens automatically!
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
            shockerId, "v", 50, 1000, username
        );
        client.sendShock("c" + clientId + "-ops", command);
        
        // Clean up
        client.disconnect();
    }
    
    /**
     * Simple example showing the most basic usage with message handler
     */
    public static void simpleExampleWithHandler(String username, String apiKey, String shockerId, String clientId) {
        // Create client with message handler
        PiShockWebsocket client = new PiShockWebsocket(username, apiKey, message -> {
            System.out.println("Received: " + message);
        });
        
        // Just send a shock - connection happens automatically!
        PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
            shockerId, "v", 50, 1000, username
        );
        client.sendShock("c" + clientId + "-ops", command);
        
        // Clean up
        client.disconnect();
    }
}
