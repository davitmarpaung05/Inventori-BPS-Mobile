package com.example.inventori_bps.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.inventori_bps.data.api.TokenManager

/**
 * Utility to print documents via Android's PrintManager.
 *
 * Loads an API endpoint (that returns rendered HTML) into a WebView,
 * then triggers the system print dialog (Print / Save as PDF).
 *
 * The API endpoints accept the Sanctum token as a ?token= query parameter
 * since WebView doesn't reliably send Authorization headers.
 */
object PrintHelper {

    // Must match RetrofitClient.BASE_URL (without trailing "api/v1/")
    private const val SERVER_BASE = "http://192.168.0.82:8000/api/v1/"

    /**
     * Print a single pemakaian record.
     */
    fun printPemakaian(context: Context, pemakaianId: Int) {
        val url = buildUrl(context, "print/pemakaian/$pemakaianId")
        doPrint(context, url, "Pemakaian #${pemakaianId.toString().padStart(5, '0')}")
    }

    /**
     * Print a single pengadaan record.
     */
    fun printPengadaan(context: Context, pengadaanId: Int) {
        val url = buildUrl(context, "print/pengadaan/$pengadaanId")
        doPrint(context, url, "Pengadaan #${pengadaanId.toString().padStart(5, '0')}")
    }

    /**
     * Print monthly activity report.
     * @param bulan format "YYYY-MM", e.g. "2026-04"
     */
    fun printAktivitas(context: Context, bulan: String) {
        val url = buildUrl(context, "print/aktivitas", mapOf("bulan" to bulan))
        doPrint(context, url, "Aktivitas $bulan")
    }

    private fun buildUrl(context: Context, path: String, extraParams: Map<String, String> = emptyMap()): String {
        val token = TokenManager(context).getToken() ?: ""
        val params = mutableMapOf("token" to token)
        params.putAll(extraParams)
        val queryString = params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return "$SERVER_BASE$path?$queryString"
    }

    /**
     * Load the URL in a WebView and trigger Android's PrintManager.
     */
    private fun doPrint(context: Context, url: String, jobName: String) {
        // WebView must be created on the main thread
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                super.onPageFinished(view, loadedUrl)
                // Trigger print after page is fully loaded
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return

                val printAdapter = webView.createPrintDocumentAdapter("SIBAS_$jobName")

                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(PrintAttributes.Resolution("default", "Default", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                printManager.print("SIBAS — $jobName", printAdapter, attributes)
            }
        }

        webView.loadUrl(url)
    }
}
