package com.dpensky.firebasemessaging

import org.godotengine.godot.Dictionary
import java.util.concurrent.ConcurrentLinkedQueue

object FCMHolder {
    // Queue for messages (thread-safe)
    @JvmField
    val pendingMessages: ConcurrentLinkedQueue<FCMMessage?> = ConcurrentLinkedQueue<FCMMessage?>()
    @JvmField
    var latestToken: String? = null

    // Call this from the plugin when it's ready / or periodically
    fun clear() {
        pendingMessages.clear()
        latestToken = null
    }

    class FCMMessage(@JvmField var title: String?, @JvmField var data: Dictionary?)
}
