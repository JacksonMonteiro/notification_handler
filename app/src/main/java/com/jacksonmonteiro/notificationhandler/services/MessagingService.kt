package com.jacksonmonteiro.notificationhandler.services

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.jacksonmonteiro.notificationhandler.NotificationItem
import com.jacksonmonteiro.notificationhandler.helpers.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MessagingService : FirebaseMessagingService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Message content: $message")
        if (message.data.isNotEmpty()) {
            val restricoes = message.data["restricoes"].orEmpty()
            val placa = message.data["placa"].orEmpty()

            if (restricoes.isNotBlank() && placa.isNotBlank()) {
                val newItem = NotificationItem(restricoes, placa)
                val dataStoreManager = DataStoreManager(applicationContext)
                serviceScope.launch {
                    dataStoreManager.saveNotification(newItem)
                }
            }
        }
    }
}
