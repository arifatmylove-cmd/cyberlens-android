package com.cyberlens.app.data.repository

import com.cyberlens.app.BuildConfig
import com.cyberlens.app.data.api.IpApiResponse
import com.cyberlens.app.data.api.IpApiService
import com.cyberlens.app.data.api.VirusTotalApiService
import javax.inject.Inject

enum class RiskLevel { SAFE, SUSPICIOUS, MALICIOUS, UNKNOWN }

data class IpIntelResult(
    val ip: String,
    val country: String,
    val region: String,
    val city: String,
    val isp: String,
    val org: String,
    val asn: String,
    val timezone: String,
    val lat: Double?,
    val lon: Double?,
    val isProxy: Boolean,
    val riskLevel: RiskLevel,
    val riskReason: String,
    val threatSource: String
)

class IpRepository @Inject constructor(
    private val ipApiService: IpApiService,
    private val virusTotalApiService: VirusTotalApiService
) {
    suspend fun lookup(ip: String): Result<IpIntelResult> {
        return try {
            val res: IpApiResponse = ipApiService.lookupIp(ip)
            if (res.status != "success") {
                return Result.failure(Exception(res.message ?: "Lookup failed for this IP"))
            }

            var risk = RiskLevel.UNKNOWN
            var reason = "No reputation data available"
            var source = "Heuristic (proxy/hosting flags)"

            if (res.proxy == true || res.hosting == true) {
                risk = RiskLevel.SUSPICIOUS
                reason = "IP is associated with a proxy, VPN, or hosting provider"
            } else {
                risk = RiskLevel.SAFE
                reason = "No known proxy/hosting/malicious flags detected"
            }

            if (BuildConfig.VIRUSTOTAL_API_KEY.isNotBlank()) {
                try {
                    val vt = virusTotalApiService.getIpReport(ip, BuildConfig.VIRUSTOTAL_API_KEY)
                    val stats = vt.data?.attributes?.last_analysis_stats
                    if (stats != null) {
                        source = "VirusTotal community reports"
                        risk = when {
                            stats.malicious > 0 -> RiskLevel.MALICIOUS
                            stats.suspicious > 0 -> RiskLevel.SUSPICIOUS
                            else -> RiskLevel.SAFE
                        }
                        reason = "${stats.malicious} malicious, ${stats.suspicious} suspicious reports out of ${stats.harmless + stats.malicious + stats.suspicious + stats.undetected} engines"
                    }
                } catch (e: Exception) {
                    // Keep heuristic result if VirusTotal call fails
                }
            }

            Result.success(
                IpIntelResult(
                    ip = res.query ?: ip,
                    country = res.country ?: "Unknown",
                    region = res.regionName ?: "Unknown",
                    city = res.city ?: "Unknown",
                    isp = res.isp ?: "Unknown",
                    org = res.org ?: "Unknown",
                    asn = res.`as` ?: "Unknown",
                    timezone = res.timezone ?: "Unknown",
                    lat = res.lat,
                    lon = res.lon,
                    isProxy = res.proxy == true,
                    riskLevel = risk,
                    riskReason = reason,
                    threatSource = source
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
