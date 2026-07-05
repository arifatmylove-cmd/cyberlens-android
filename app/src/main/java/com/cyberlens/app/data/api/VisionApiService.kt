package com.cyberlens.app.data.api

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

data class VisionImageSource(val content: String)
data class VisionImage(val image: VisionImageSource, val features: List<VisionFeature>)
data class VisionFeature(val type: String, val maxResults: Int = 10)
data class VisionRequest(val requests: List<VisionImage>)

data class WebEntity(val description: String? = null, val score: Double? = null)
data class WebImage(val url: String, val score: Double? = null)
data class WebDetection(
    val webEntities: List<WebEntity>? = null,
    val fullMatchingImages: List<WebImage>? = null,
    val partialMatchingImages: List<WebImage>? = null,
    val pagesWithMatchingImages: List<Map<String, Any>>? = null,
    val visuallySimilarImages: List<WebImage>? = null
)
data class VisionAnnotation(val webDetection: WebDetection? = null)
data class VisionResponse(val responses: List<VisionAnnotation>)

interface VisionApiService {
    @POST("v1/images:annotate")
    suspend fun annotate(@Query("key") apiKey: String, @Body body: VisionRequest): VisionResponse
}
