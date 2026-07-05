package com.cyberlens.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.util.Base64
import com.cyberlens.app.BuildConfig
import com.cyberlens.app.data.api.VisionApiService
import com.cyberlens.app.data.api.VisionFeature
import com.cyberlens.app.data.api.VisionImage
import com.cyberlens.app.data.api.VisionImageSource
import com.cyberlens.app.data.api.VisionRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

data class ImageMatch(val sourceUrl: String, val similarity: Int)

data class ImageSearchResult(
    val apiKeyConfigured: Boolean,
    val labels: List<String>,
    val matches: List<ImageMatch>,
    val message: String
)

class ImageSearchRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val visionApiService: VisionApiService
) {
    suspend fun search(uri: Uri): Result<ImageSearchResult> = runCatching {
        if (BuildConfig.VISION_API_KEY.isBlank()) {
            return@runCatching ImageSearchResult(
                apiKeyConfigured = false,
                labels = listOf("demo-mode"),
                matches = emptyList(),
                message = "Demo mode: add a Vision API key (VISION_API_KEY) to enable live reverse image search against indexed web images."
            )
        }

        val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        val base64 = bitmapToBase64(bitmap)

        val request = VisionRequest(
            requests = listOf(
                VisionImage(
                    image = VisionImageSource(content = base64),
                    features = listOf(VisionFeature(type = "WEB_DETECTION", maxResults = 15))
                )
            )
        )

        val response = visionApiService.annotate(BuildConfig.VISION_API_KEY, request)
        val web = response.responses.firstOrNull()?.webDetection

        val labels = web?.webEntities?.mapNotNull { it.description }?.take(10) ?: emptyList()
        val matches = (web?.fullMatchingImages.orEmpty() + web?.visuallySimilarImages.orEmpty())
            .distinctBy { it.url }
            .map { ImageMatch(sourceUrl = it.url, similarity = ((it.score ?: 0.5) * 100).toInt().coerceIn(1, 100)) }

        ImageSearchResult(
            apiKeyConfigured = true,
            labels = labels,
            matches = matches,
            message = "Matches found via indexed public image database (not full-internet scanning)."
        )
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }
}
