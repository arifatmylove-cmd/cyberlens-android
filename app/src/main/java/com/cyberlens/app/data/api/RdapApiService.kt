package com.cyberlens.app.data.api

import retrofit2.http.GET
import retrofit2.http.Path

data class RdapEvent(val eventAction: String? = null, val eventDate: String? = null)
data class RdapEntity(val roles: List<String>? = null)

data class RdapResponse(
    val ldhName: String? = null,
    val handle: String? = null,
    val status: List<String>? = null,
    val events: List<RdapEvent>? = null,
    val nameservers: List<Map<String, Any>>? = null,
    val entities: List<RdapEntity>? = null
)

interface RdapApiService {
    @GET("domain/{domain}")
    suspend fun lookupDomain(@Path("domain") domain: String): RdapResponse
}
