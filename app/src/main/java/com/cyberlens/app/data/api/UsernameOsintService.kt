package com.cyberlens.app.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

data class PlatformResult(
    val platform: String,
    val url: String,
    val found: Boolean,
    val confidence: Int
)

/**
 * Checks whether a username's PUBLIC profile page exists on a fixed list of platforms.
 * Uses only public, unauthenticated HEAD/GET requests to profile URLs -- no login bypass,
 * no brute force, no private data access.
 */
class UsernameOsintService @Inject constructor(private val client: OkHttpClient) {

    private val platforms = listOf(
        "GitHub" to "https://github.com/%s",
        "Reddit" to "https://www.reddit.com/user/%s",
        "Instagram" to "https://www.instagram.com/%s/",
        "X (Twitter)" to "https://x.com/%s",
        "Twitch" to "https://www.twitch.tv/%s",
        "Medium" to "https://medium.com/@%s",
        "GitLab" to "https://gitlab.com/%s",
        "Pinterest" to "https://www.pinterest.com/%s/",
        "TikTok" to "https://www.tiktok.com/@%s",
        "DevTo" to "https://dev.to/%s"
    )

    suspend fun search(username: String): List<PlatformResult> = withContext(Dispatchers.IO) {
        platforms.map { (name, template) ->
            async {
                val url = template.format(username)
                var found = false
                var confidence = 0
                try {
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "Mozilla/5.0 (compatible; CyberLensOSINT/1.0)")
                        .get()
                        .build()
                    client.newCall(request).execute().use { response ->
                        found = response.code in 200..299
                        confidence = if (found) 85 else 10
                    }
                } catch (e: Exception) {
                    found = false
                    confidence = 0
                }
                PlatformResult(platform = name, url = url, found = found, confidence = confidence)
            }
        }.awaitAll()
    }
}
