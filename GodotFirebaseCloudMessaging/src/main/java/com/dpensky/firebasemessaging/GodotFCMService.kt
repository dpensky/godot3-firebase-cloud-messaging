package com.dpensky.firebasemessaging

import android.util.Log
import com.dpensky.firebasemessaging.FCMHolder.FCMMessage
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.godotengine.godot.Dictionary

class GodotFCMService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token: $token")
        FCMHolder.latestToken = token
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "From: " + remoteMessage.from)

        var title: String? = null
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification()!!.title
        }

        val dataDict = Dictionary()
        if (!remoteMessage.getData().isEmpty()) {
            dataDict.putAll(remoteMessage.getData())
        }

        // Queue the message
        FCMHolder.pendingMessages.add(FCMMessage(title ?: "", dataDict))
    }

    companion object {
        private const val TAG = "GodotFCMService"
    }
}
