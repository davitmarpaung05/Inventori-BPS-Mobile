package com.example.inventori_bps.notification

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.model.Notifikasi

/**
 * CoroutineWorker yang berjalan secara berkala di background.
 * Mengecek API notifikasi dan menampilkan system notification untuk notifikasi baru.
 */
class NotificationPollingWorker(
    private val context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "sibas_notification_polling"
        private const val TAG = "NotifPollingWorker"
        private const val PREFS_NAME = "sibas_notification_prefs"
        private const val KEY_LAST_SEEN_IDS = "last_seen_notification_ids"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun doWork(): Result {
        Log.d(TAG, "Polling notifikasi...")

        // Cek apakah user masih logged in
        val tokenManager = TokenManager(context)
        if (!tokenManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, skipping poll")
            return Result.success()
        }

        // Pastikan RetrofitClient sudah di-init
        RetrofitClient.init(tokenManager)

        return try {
            val response = RetrofitClient.apiService.getNotifikasi()
            if (response.isSuccessful && response.body()?.success == true) {
                val notifikasiList = response.body()!!.data!!.notifikasi
                handleNewNotifications(notifikasiList)
            } else {
                Log.w(TAG, "API response unsuccessful: ${response.code()}")
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Polling failed: ${e.message}")
            Result.retry()
        }
    }

    /**
     * Membandingkan notifikasi dari API dengan yang sudah ditampilkan sebelumnya.
     * Menampilkan system notification untuk yang baru.
     */
    private fun handleNewNotifications(notifikasiList: List<Notifikasi>) {
        if (notifikasiList.isEmpty()) return

        // Ambil set ID notifikasi yang sudah pernah ditampilkan
        val seenIds = getSeenNotificationIds()

        // Filter hanya notifikasi baru
        val newNotifications = notifikasiList.filter { notif ->
            val uniqueKey = "${notif.type}_${notif.id}_${notif.status}"
            uniqueKey !in seenIds
        }

        Log.d(TAG, "Found ${newNotifications.size} new notification(s)")

        // Tampilkan system notification untuk setiap notifikasi baru
        for (notif in newNotifications) {
            val title = getNotificationTitle(notif)
            val body = notif.barangs

            // Gunakan hash dari unique key sebagai notification ID
            val notifId = "${notif.type}_${notif.id}_${notif.status}".hashCode()
            NotificationHelper.showNotification(context, notifId, title, body)
        }

        // Update set ID yang sudah ditampilkan
        // Simpan semua ID saat ini (termasuk yang lama) agar tetap track
        val allIds = notifikasiList.map { "${it.type}_${it.id}_${it.status}" }.toSet()
        saveSeenNotificationIds(allIds)
    }

    private fun getNotificationTitle(notif: Notifikasi): String {
        return when {
            notif.type == "pemakaian" && notif.status == "approved" -> "Permintaan Pemakaian Disetujui ✅"
            notif.type == "pemakaian" && notif.status == "rejected" -> "Permintaan Pemakaian Ditolak ❌"
            notif.type == "pengadaan" && notif.status == "completed" -> "Pengadaan Selesai Diproses ✅"
            notif.type == "pengadaan" && notif.status == "approved_l2" -> "Pengadaan Disetujui Divisi Umum ✅"
            notif.type == "pengadaan" && notif.status == "rejected" -> "Permintaan Pengadaan Ditolak ❌"
            else -> "SIBAS - Notifikasi Baru"
        }
    }

    private fun getSeenNotificationIds(): Set<String> {
        return prefs.getStringSet(KEY_LAST_SEEN_IDS, emptySet()) ?: emptySet()
    }

    private fun saveSeenNotificationIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_LAST_SEEN_IDS, ids).apply()
    }
}
