package com.cyberlens.app.data.api

import retrofit2.http.GET
import retrofit2.http.Query

data class DnsAnswer(
    val name: String,
    val type: Int,
    val TTL: Int,
    val data: String
)

data class DnsResponse(
    val Status: Int,
    val Answer: List<DnsAnswer>? = null
)

interface DnsApiService {
    @GET("resolve")
    suspend fun resolve(@Query("name") name: String, @Query("type") type: String): DnsResponse
}
