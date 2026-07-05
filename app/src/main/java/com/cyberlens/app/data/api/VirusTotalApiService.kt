package com.cyberlens.app.data.api

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

data class VtLastAnalysisStats(
    val harmless: Int = 0,
    val malicious: Int = 0,
    val suspicious: Int = 0,
    val undetected: Int = 0,
    val timeout: Int = 0
)

data class VtAttributes(
    val last_analysis_stats: VtLastAnalysisStats? = null,
    val reputation: Int? = null,
    val country: String? = null,
    val as_owner: String? = null
)

data class VtData(val attributes: VtAttributes? = null)
data class VtResponse(val data: VtData? = null)

interface VirusTotalApiService {
    @GET("ip_addresses/{ip}")
    suspend fun getIpReport(@Path("ip") ip: String, @Header("x-apikey") apiKey: String): VtResponse

    @GET("domains/{domain}")
    suspend fun getDomainReport(@Path("domain") domain: String, @Header("x-apikey") apiKey: String): VtResponse
}
