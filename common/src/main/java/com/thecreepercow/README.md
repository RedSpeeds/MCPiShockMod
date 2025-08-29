# PiShock WebSocket Client (V2 API)

A Java WebSocket client for the PiShock V2 API that provides methods for all actions listed in the [PiShock WebSocket API Documentation](https://docs.pishock.com/pishock/api-documentation/websocket-api-documentation.html).

**Connection is handled automatically** - just call the methods directly!

## Features

- Support for PiShock WebSocket V2 API
- Multiple authentication methods (Username + API Key, UserId + Token)
- **Automatic connection management** - no need to manually connect
- **Optional message handling** - use with or without message handlers
- All documented API actions implemented:
  - Connection management (automatic)
  - Pinging for connection verification
  - Subscribing to ping and log channels
  - Unsubscribing from channels
  - Sending shock commands
- Comprehensive error handling
- Asynchronous operation support
- JSON message handling with Gson

## Dependencies

The client requires Gson for JSON handling, which is included in the build.gradle:

```gradle
implementation 'com.google.code.gson:gson:2.10.1'
```

## Quick Start

### 1. Create a WebSocket Client

#### With Message Handler (for subscription messages)
```java
// V2 API with Username + API Key
PiShockWebsocket client = new PiShockWebsocket(username, apiKey, message -> {
    System.out.println("Received: " + message);
});

// V2 API with UserId + Token
PiShockWebsocket client = new PiShockWebsocket(userId, token, true, message -> {
    System.out.println("Received: " + message);
});
```

#### Without Message Handler (simpler, for sending commands only)
```java
// V2 API with Username + API Key
PiShockWebsocket client = new PiShockWebsocket(username, apiKey);

// V2 API with UserId + Token
PiShockWebsocket client = new PiShockWebsocket(userId, token, true);
```

### 2. Send Commands (Connection happens automatically!)

```java
// Send a ping to verify connection (connection happens automatically)
client.ping().thenRun(() -> {
    System.out.println("Ping sent successfully!");
});

// Subscribe to channels (only needed if you want to receive messages)
List<String> targets = Arrays.asList("clientId-ping", "clientId-log");
client.subscribe(targets).thenRun(() -> {
    System.out.println("Subscribed to channels!");
});

// Send a shock command
PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
    shockerId, "v", 50, 1000, userId
);
client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
    System.out.println("Shock command sent!");
});

// Unsubscribe from channels
client.unsubscribe(targets).thenRun(() -> {
    System.out.println("Unsubscribed from channels!");
});

// Disconnect when done
client.disconnect();
```

## API Reference

### Constructors

#### With Message Handler
- `PiShockWebsocket(String username, String apiKey, Consumer<String> messageHandler)` - V2 API with Username + API Key
- `PiShockWebsocket(String userId, String token, boolean useToken, Consumer<String> messageHandler)` - V2 API with UserId + Token

#### Without Message Handler (Simpler)
- `PiShockWebsocket(String username, String apiKey)` - V2 API with Username + API Key
- `PiShockWebsocket(String userId, String token, boolean useToken)` - V2 API with UserId + Token

### Command Methods (All return CompletableFuture<Void>)

- `CompletableFuture<Void> ping()` - Send a ping to verify connection
- `CompletableFuture<Void> subscribe(List<String> targets)` - Subscribe to channels
- `CompletableFuture<Void> unsubscribe(List<String> targets)` - Unsubscribe from specific channels
- `CompletableFuture<Void> unsubscribeAll()` - Unsubscribe from all channels
- `CompletableFuture<Void> sendShock(String channel, ShockCommand command)` - Send shock command

### Utility Methods

- `void disconnect()` - Close the WebSocket connection
- `boolean isConnected()` - Check if the WebSocket is connected
- `boolean isConnecting()` - Check if the WebSocket is currently connecting

### Shock Command Creation

- `static ShockCommand createShockCommand(String shockerId, String mode, int intensity, int duration, boolean repeating, String userId, String type, boolean warning, boolean hold, String origin)` - Create a shock command with all parameters
- `static ShockCommand createSimpleShockCommand(String shockerId, String mode, int intensity, int duration, String userId)` - Create a simple shock command with basic parameters

## Shock Command Parameters

### Mode (`m`)
- `"v"` - Vibration
- `"s"` - Shock
- `"b"` - Beep
- `"e"` - End

### Type (`ty`)
- `"api"` - Normal API call
- `"sc"` - ShareCode

### Log Info (`l`)
- `u` - User ID
- `ty` - Type (api/sc)
- `w` - Warning flag
- `h` - Hold flag
- `o` - Origin (name shown in logs)

## Example Usage

See `PiShockExample.java` for complete examples of all API methods.

### Basic Example (Without Message Handler)

```java
// Create client without message handler - simplest possible usage
PiShockWebsocket client = new PiShockWebsocket(username, apiKey);

// Just send a shock - connection happens automatically!
PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
    shockerId, "v", 50, 1000, userId
);
client.sendShock("c" + clientId + "-ops", command);

// Clean up
client.disconnect();
```

### Advanced Example (With Message Handler)

```java
// Create client with message handler
PiShockWebsocket client = new PiShockWebsocket(username, apiKey, message -> {
    System.out.println("Received: " + message);
});

// Send ping
client.ping().thenRun(() -> {
    System.out.println("Ping sent successfully!");
});
    
// Subscribe to channels
List<String> targets = Arrays.asList("clientId-ping", "clientId-log");
client.subscribe(targets).thenRun(() -> {
    System.out.println("Subscribed to channels!");
});
    
// Send shock
PiShockWebsocket.ShockCommand command = PiShockWebsocket.createSimpleShockCommand(
    shockerId, "v", 50, 1000, userId
);
client.sendShock("c" + clientId + "-ops", command).thenRun(() -> {
    System.out.println("Shock command sent!");
});
    
// Cleanup
client.unsubscribe(targets).thenRun(() -> {
    System.out.println("Unsubscribed from channels!");
    client.disconnect();
});
```

## When to Use Each Constructor

### Use Without Message Handler When:
- You only need to send commands (shocks, pings)
- You don't need to handle subscription messages
- You want the simplest possible API
- You're building a simple command sender

### Use With Message Handler When:
- You need to receive and process subscription messages
- You want to monitor connection status
- You need to handle ping/log responses
- You're building a more complex application

## Connection Management

The WebSocket client automatically handles connection management:

- **Automatic Connection**: When you call any command method, the client automatically connects if not already connected
- **Connection Reuse**: Once connected, the same connection is reused for subsequent commands
- **Connection State**: Use `isConnected()` and `isConnecting()` to check connection status
- **Manual Disconnect**: Call `disconnect()` when you're done to close the connection

## Error Handling

The client includes comprehensive error handling:

- Automatic connection retry on failures
- WebSocket error handling with message callbacks (if handler provided)
- Proper connection cleanup on errors
- Exception throwing for invalid operations
- All methods return `CompletableFuture<Void>` for async error handling

## Thread Safety

The WebSocket client is thread-safe and can be used from multiple threads. All connection state is managed using atomic operations.

## License

This client is part of the PiShockMod project and follows the same license terms.
