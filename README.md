# Godot Firebase Cloud Messaging (Android)

A Godot 3.x plugin for Android that integrates Firebase Cloud Messaging (FCM).

## Features

- Retrieve FCM registration token.
- Subscribe/Unsubscribe to topics.
- Receive messages (notifications and data) in Godot.
- Handles pending messages and tokens received while the app was starting or in the background.

## Versions
- **Firebase BOM:** `34.11.0`
- **Godot:** `3.6.x` (Android plugin API v1)

## Installation

1.  **Configure Firebase**:
    - Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
    - Add an Android app to your project.
    - Download `google-services.json` and place it in your Godot project's `android/build` directory.

2.  **Plugin Setup**:
    - Download the plugin `.aar` file (or build it from source).
    - Place the `.aar` and the plugin configuration file (`FirebaseMessaging.gdap`) in your Godot project's `android/plugins` directory.
    - In Godot, go to **Project -> Export -> Android** and ensure "Use Custom Build" is enabled.
    - Enable the "FirebaseMessaging" plugin in the Plugins section.

## Usage

### Initialization

```gdscript
var _fcm_plugin = null

func _ready():
    if Engine.has_singleton("FirebaseMessaging"):
        _fcm_plugin = Engine.get_singleton("FirebaseMessaging")
        _fcm_plugin.connect("on_token_received", _on_token_received)
        _fcm_plugin.connect("on_message_received", _on_message_received)
        
        # Process any messages/tokens that were received before the plugin was ready
        _fcm_plugin.processPendingEvents()
    else:
        print("FCM Plugin not found")

func _on_token_received(token):
    if token == "error":
        print("Failed to get FCM token")
    else:
        print("FCM Token: ", token)

func _on_message_received(title, data):
    print("Received message: ", title)
    print("Data: ", data)
```

### Methods

- `getToken()`: Triggers the retrieval of the FCM token. The result is returned via the `on_token_received` signal. (Note: The plugin also automatically emits this signal if the token is refreshed).
- `subscribeToTopic(topic: String)`: Subscribes to a specific FCM topic.
- `unsubscribeFromTopic(topic: String)`: Unsubscribes from a FCM topic.
- `processPendingEvents()`: Important to call this during `_ready()` or periodically to handle messages that arrived while the Godot app was initializing.

### Signals

- `on_token_received(token: String)`: Emitted when a new token is retrieved or refreshed.
- `on_message_received(title: String, data: Dictionary)`: Emitted when a message is received. `data` contains the FCM data payload.

## Building from source

1.  Clone this repository.
2.  Open the project in Android Studio.
3.  Run the `./gradlew assemble` command.
4.  The output `.aar` will be in `GodotFirebaseCloudMessaging/build/outputs/aar/`.
