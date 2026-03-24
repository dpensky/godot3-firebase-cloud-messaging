package com.dpensky.firebasemessaging

import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import org.godotengine.godot.Dictionary
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

class GodotFirebaseMessaging(godot: Godot?) : GodotPlugin(godot) {
    init {
        FirebaseMessaging.getInstance().isAutoInitEnabled = true
    }

    override fun getPluginName(): String {
        return "FirebaseMessaging"
    }

    override fun getPluginSignals(): MutableSet<SignalInfo?> {
        return HashSet(
            listOf<SignalInfo?>(
                SignalInfo("on_token_received", String::class.java),
                SignalInfo("on_message_received", String::class.java, Dictionary::class.java)
            )
        )
    }

    @get:UsedByGodot
    val token: Unit
        // ─── Exposed methods ─────────────────────────────────────────────
        get() {
            FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener { task: Task<String?>? ->
                    if (task!!.isSuccessful) {
                        val token = task.getResult()
                        emitSignal("on_token_received", token)
                    } else {
                        emitSignal("on_token_received", "error")
                    }
                }
        }

    @UsedByGodot
    fun subscribeToTopic(topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
    }

    @UsedByGodot
    fun unsubscribeFromTopic(topic: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
    }

    @UsedByGodot
    fun processPendingEvents() {
        // Handle token if available
        if (FCMHolder.latestToken != null) {
            emitSignal("on_token_received", FCMHolder.latestToken)
            FCMHolder.latestToken = null // clear after emit
        }

        // Handle queued messages
        while (!FCMHolder.pendingMessages.isEmpty()) {
            val msg = FCMHolder.pendingMessages.poll()
            if (msg != null) {
                emitSignal("on_message_received", msg.title, msg.data)
            }
        }
    }
}
