# PiShock Authentication - Java Implementation

This document explains how to use the `PiShockAuthentication` class in your Minecraft mod.

## Overview

The `PiShockAuthentication` class provides a local HTTP server that receives PiShock credentials from the web authentication app and makes them available to your Minecraft mod.

## Files

- **`PiShockAuthentication.java`** - Main authentication server implementation
- **`PiShockAuthIntegration.java`** - Example integration with Forge mod lifecycle

## Quick Start

### 1. Basic Usage

```java
// Create and start the authentication server
PiShockAuthentication auth = PiShockAuthentication.createAndStart();

// Check if credentials are available
if (auth.hasCredentials()) {
    String userId = auth.getUserId();
    String token = auth.getToken();
    System.out.println("Authenticated with UserID: " + userId);
} else {
    System.out.println("No credentials available. Please authenticate via web app.");
}

// Stop the server when done
auth.stop();
```

### 2. Integration with Forge Mod

The `PiShockAuthIntegration` class shows how to integrate with Forge's mod lifecycle:

```java
// The integration is already set up with @Mod.EventBusSubscriber
// Just use the static methods:

if (PiShockAuthIntegration.hasCredentials()) {
    String userId = PiShockAuthIntegration.getUserId();
    String token = PiShockAuthIntegration.getToken();
    
    // Make your PiShock API calls here
    sendShock(userId, token, shockerId, intensity, duration);
}
```

## API Reference

### PiShockAuthentication Class

#### Constructor
```java
PiShockAuthentication auth = new PiShockAuthentication();
```

#### Methods

- **`void start()`** - Starts the authentication server on localhost:7638
- **`void stop()`** - Stops the authentication server
- **`boolean isRunning()`** - Checks if the server is currently running
- **`boolean hasCredentials()`** - Checks if valid credentials are available
- **`String getUserId()`** - Gets the current user ID
- **`String getToken()`** - Gets the current authentication token
- **`LocalDateTime getLastAuthTime()`** - Gets the timestamp of the last authentication
- **`void clearCredentials()`** - Clears the stored credentials

#### Static Methods

- **`PiShockAuthentication createAndStart()`** - Creates and starts a new authentication server

### PiShockAuthIntegration Class

#### Static Methods

- **`PiShockAuthentication getAuthServer()`** - Gets the authentication server instance
- **`boolean hasCredentials()`** - Checks if credentials are available
- **`String getUserId()`** - Gets the current user ID
- **`String getToken()`** - Gets the current authentication token
- **`void clearCredentials()`** - Clears stored credentials
- **`void exampleApiUsage()`** - Example of how to use credentials
- **`void sendShock(int shockerId, int intensity, int duration)`** - Example shock method

## Authentication Flow

1. **Mod Starts**: The authentication server starts automatically on port 7638
2. **User Authenticates**: User opens the web app and logs in with PiShock
3. **Credentials Received**: Web app sends credentials to localhost:7638/auth
4. **Mod Uses Credentials**: Your mod can now access the credentials via the API

## Example Usage in Your Mod

```java
// In your mod's main class or event handler
public void onPlayerDeath(PlayerDeathEvent event) {
    if (PiShockAuthIntegration.hasCredentials()) {
        // Send a shock when player dies
        PiShockAuthIntegration.sendShock(123, 50, 2); // shockerId=123, intensity=50, duration=2s
    }
}

public void onPlayerJoin(PlayerJoinEvent event) {
    if (PiShockAuthIntegration.hasCredentials()) {
        // Send a beep when player joins
        // Implement your beep method here
    }
}
```

## Security Features

- **Localhost Only**: Server only accepts connections from localhost
- **Token Masking**: Tokens are masked in logs for security
- **Memory Storage**: Credentials are stored in memory only (not persisted)
- **CORS Support**: Proper CORS headers for web app communication

## Error Handling

The authentication server includes comprehensive error handling:

- **Port Already in Use**: Clear error message if port 7638 is occupied
- **Invalid JSON**: Handles malformed requests gracefully
- **Missing Credentials**: Validates required fields
- **Network Errors**: Proper exception handling and logging

## Testing

You can test the authentication server standalone:

```java
public static void main(String[] args) {
    PiShockAuthentication auth = new PiShockAuthentication();
    try {
        auth.start();
        System.out.println("Server running. Press Enter to stop...");
        System.in.read();
    } catch (IOException e) {
        System.err.println("Failed to start: " + e.getMessage());
    } finally {
        auth.stop();
    }
}
```

## Troubleshooting

### Server Won't Start
- Check if port 7638 is already in use
- Ensure you have proper permissions
- Check firewall settings

### No Credentials Available
- Make sure the web app is running and authenticated
- Check that the web app is sending to localhost:7638
- Verify the authentication flow completed successfully

### Integration Issues
- Ensure the mod is properly initialized before using credentials
- Check that the authentication server started successfully
- Verify you're using the correct static methods from PiShockAuthIntegration

## Next Steps

1. **Implement API Calls**: Use the credentials to make actual PiShock API calls
2. **Add Event Handlers**: Connect PiShock actions to Minecraft events
3. **Configuration**: Add mod configuration for shocker IDs and settings
4. **Error Recovery**: Implement retry logic for failed API calls

## Dependencies

The implementation requires:
- **Gson**: Already included in the common module for JSON handling
- **Java HTTP Server**: Built into Java (com.sun.net.httpserver)
- **Forge**: For mod lifecycle integration (optional)

All dependencies are already configured in the build.gradle file.
