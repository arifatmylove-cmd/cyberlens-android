package com.cyberlens.app.data.api

import retrofit2.http.GET
import retrofit2.http.Path

data class IpApiResponse(
    val status: String,
    val message: String? = null,
    val country: String? = null,
    val countryCode: String? = null,
    val region: String? = null,
    val regionName: String? = null,
    val city: String? = null,
    val zip: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val timezone: String? = null,
    val isp: String? = null,
    val org: String? = null,
    val `as`: String? = null,
    val query: String? = null,
    val proxy: Boolean? = null,
    val hosting: Boolean? = null
)

interface IpApiService {
    @GET("json/{ip}?fields=status,message,country,countryCode,region,regionName,city,zip,lat,lon,timezone,isp,org,as,query,proxy,hosting")
    suspend fun lookupIp(@Path("ip") ip: String): IpApiResponse
}
