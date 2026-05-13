package com.example.inventori_bps.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.inventori_bps.MainActivity
import com.example.inventori_bps.R

/**
 * Helper untuk membuat notification channel dan menampilkan system notification.
 */
object NotificationHelper {

    private const val CHANNEL_ID = "sibas_notifikasi_channel"
    private const val CHANNEL_NAME = "SIBAS Notifikasi"
    private const val CHANNEL_DESCRIPTION = "Notifikasi pembaruan status pemakaian dan pengadaan"

    /**
     * Membuat notification channel (wajib untuk Android 8.0+).
     * Aman dipanggil berulang kali — Android mengabaikan jika channel sudah ada.
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                setShowBadge(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Menampilkan system notification.
     *
     * @param context Application context
     * @param notificationId Unique ID agar setiap notifikasi bisa ditampilkan terpisah
     * @param title Judul notifikasi (e.g. "Permintaan Pemakaian Disetujui")
     * @param body Isi notifikasi (e.g. "Kertas HVS ×5, Tinta ×2")
     */
    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
    ) {
        // Intent untuk membuka aplikasi saat notifikasi di-tap
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "notifikasi")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
