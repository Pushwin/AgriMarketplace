package com.example.agrimarketplace

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.app.PendingIntent
import androidx.core.app.NotificationCompat

class MyFirebaseMessagingService : FirebaseMessagingService() {
    private val TAG = "FCMService"

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Check if there is a notification message
        remoteMessage.notification?.let {
            Log.d(TAG, "Notification Message Body: ${it.body}")
            sendNotification(it.body)
        }
    }

    private fun sendNotification(messageBody: String?) {
        // Create an Intent to open the app when the notification is clicked
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT)

        // Create the notification
        val notification = NotificationCompat.Builder(this, "default_channel")
            .setContentTitle("Request Accepted") // Title of the notification
            .setContentText(messageBody) // Message body
            .setSmallIcon(R.drawable.ic_notification) // Use your app's icon
            .setAutoCancel(true) // Automatically removes notification when clicked
            .setContentIntent(pendingIntent) // Opens the app when clicked
            .build()

        // Get the NotificationManager to show the notification
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Show the notification
        notificationManager.notify(0, notification)
    }
}
