package com.cyberlens.app.data.api

import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.cert.X509Certificate
import javax.inject.Inject
import javax.net.ssl.HttpsURLConnection
import java.net.URL

data class WebsiteScanResult(
    val url: String,
    val httpsEnabled: Boolean,
    val statusCode: Int,
    val headers: Map<String, String>,
    val hasCsp: Boolean,
    val hasHsts: Boolean,
    val hasXFrameOptions: Boolean,
    val hasXContentTypeOptions: Boolean,
    val server: String?,
    val certIssuer: String?,
    val certExpiry: String?,
    val securityScore: Int
)

class HeaderCheckService @Inject constructor(private val client: OkHttpClient) {

    fun scan(rawUrl: String): WebsiteScanResult {
        val normalizedUrl = if (!rawUrl.startsWith("http")) "https://$rawUrl" else rawUrl
        val request = Request.Builder().url(normalizedUrl).head().build()
        val response = client.newCall(request).execute()
        val headers = response.headers.toMap()

        val hasCsp = headers.keys.any { it.equals("Content-Security-Policy", true) }
        val hasHsts = headers.keys.any { it.equals("Strict-Transport-Security", true) }
        val hasXFrame = headers.keys.any { it.equals("X-Frame-Options", true) }
        val hasXContentType = headers.keys.any { it.equals("X-Content-Type-Options", true) }
        val isHttps = normalizedUrl.startsWith("https")

        var certIssuer: String? = null
        var certExpiry: String? = null
        if (isHttps) {
            try {
                val conn = URL(normalizedUrl).openConnection() as HttpsURLConnection
                conn.connect()
                val cert = conn.serverCertificates.firstOrNull() as? X509Certificate
                certIssuer = cert?.issuerDN?.name
                certExpiry = cert?.notAfter?.toString()
                conn.disconnect()
            } catch (e: Exception) {
                certIssuer = null
            }
        }

        var score = 0
        if (isHttps) score += 30
        if (hasCsp) score += 20
        if (hasHsts) score += 20
        if (hasXFrame) score += 15
        if (hasXContentType) score += 15

        return WebsiteScanResult(
            url = normalizedUrl,
            httpsEnabled = isHttps,
            statusCode = response.code,
            headers = headers,
            hasCsp = hasCsp,
            hasHsts = hasHsts,
            hasXFrameOptions = hasXFrame,
            hasXContentTypeOptions = hasXContentType,
            server = headers.entries.firstOrNull { it.key.equals("Server", true) }?.value,
            certIssuer = certIssuer,
            certExpiry = certExpiry,
            securityScore = score
        )
    }
}

private fun okhttp3.Headers.toMap(): Map<String, String> {
    val map = mutableMapOf<String, String>()
    for (i in 0 until size) {
        map[name(i)] = value(i)
    }
    return map
}
