package com.thecreepercow;


import java.io.IOException;

/**
 * PiShock Authentication Integration Example
 * 
 * This class demonstrates how to integrate the PiShockAuthentication server
 * into your Minecraft mod using Forge events.
 */

public class PiShockAuthIntegration {
    
    private static PiShockAuthentication authServer;
    
    /**
     * Initialize the authentication server when the mod starts
     */

    public static void onModInit() {
        new Thread(() -> {
            try {
                // Create and start the authentication server
                authServer = PiShockAuthentication.createAndStart();
                System.out.println("[PiShock] Authentication server initialized successfully");
                
                // You can now use the auth server in your mod
                // Example: check if credentials are available
                if (authServer.hasCredentials()) {
                    System.out.println("[PiShock] Credentials already available - UserID: " + authServer.getUserId());
                } else {
                    System.out.println("[PiShock] No credentials available. Please authenticate via web app.");
                }
                
            } catch (IOException e) {
                System.err.println("[PiShock] Failed to start authentication server: " + e.getMessage());
                System.err.println("[PiShock] Make sure port 7638 is not already in use");
            }
        });
    }
    
    /**
     * Clean up the authentication server when the mod shuts down
     */

    public static void onModShutdown() {
        if (authServer != null) {
            authServer.stop();
            System.out.println("[PiShock] Authentication server stopped");
        }
    }
    
    /**
     * Get the authentication server instance
     * 
     * @return the PiShockAuthentication instance, or null if not initialized
     */
    public static PiShockAuthentication getAuthServer() {
        return authServer;
    }
    
    /**
     * Check if the authentication server is available and has credentials
     * 
     * @return true if credentials are available, false otherwise
     */
    public static boolean hasCredentials() {
        return authServer != null && authServer.hasCredentials();
    }
    
    /**
     * Get the current user ID
     * 
     * @return the user ID, or null if not available
     */
    public static String getUserId() {
        return authServer != null ? authServer.getUserId() : null;
    }
    
    /**
     * Get the current authentication token
     * 
     * @return the token, or null if not available
     */
    public static String getToken() {
        return authServer != null ? authServer.getToken() : null;
    }
    
    /**
     * Clear stored credentials
     */
    public static void clearCredentials() {
        if (authServer != null) {
            authServer.clearCredentials();
        }
    }
    
    /**
     * Example method showing how to use credentials for PiShock API calls
     */
    public static void exampleApiUsage() {
        if (!hasCredentials()) {
            System.out.println("[PiShock] No credentials available. Please authenticate via web app first.");
            return;
        }
        
        String userId = getUserId();
        String token = getToken();
        
        System.out.println("[PiShock] Making API call with UserID: " + userId);
        System.out.println("[PiShock] Token: " + maskToken(token));
        
        // Here you would make your actual PiShock API calls
        // Example:
        // sendShock(userId, token, shockerId, intensity, duration);
        // sendVibration(userId, token, shockerId, intensity, duration);
        // sendBeep(userId, token, shockerId, duration);
    }
    
    /**
     * Example method for sending a shock via PiShock API
     * 
     * @param shockerId the ID of the shocker
     * @param intensity the intensity (1-100)
     * @param duration the duration in seconds
     */
    public static void sendShock(int shockerId, int intensity, int duration) {
        if (!hasCredentials()) {
            System.out.println("[PiShock] No credentials available. Please authenticate via web app first.");
            return;
        }

    }
    
    /**
     * Utility method to mask a token for logging
     * 
     * @param token the token to mask
     * @return the masked token
     */
    private static String maskToken(String token) {
        if (token == null || token.length() <= 8) {
            return "***";
        }
        return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
    }
}
