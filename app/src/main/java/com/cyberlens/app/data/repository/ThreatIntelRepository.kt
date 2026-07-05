package com.cyberlens.app.data.repository

import com.cyberlens.app.BuildConfig
import com.cyberlens.app.data.api.VirusTotalApiService
import javax.inject.Inject

data class ThreatIntelResult(
    val target: String,
    val apiKeyConfigured: Boolean,
    val maliciousVotes: Int,
    val suspiciousVotes: Int,
    val harmlessVotes: Int,
    val reputation: Int?,
    val riskLevel: RiskLevel,
    val summary: String
)

class ThreatIntelRepository @Inject constructor(
    private val virusTotalApiService: VirusTotalApiService
) {
    suspend fun checkIp(ip: String): Result<ThreatIntelResult> = runCatching {
        if (BuildConfig.VIRUSTOTAL_API_KEY.isBlank()) {
            return@runCatching demoResult(ip)
        }
        val vt = virusTotalApiService.getIpReport(ip, BuildConfig.VIRUSTOTAL_API_KEY)
        toResult(ip, vt.data?.attributes)
    }

    suspend fun checkDomain(domain: String): Result<ThreatIntelResult> = runCatching {
        if (BuildConfig.VIRUSTOTAL_API_KEY.isBlank()) {
            return@runCatching demoResult(domain)
        }
        val vt = virusTotalApiService.getDomainReport(domain, BuildConfig.VIRUSTOTAL_API_KEY)
        toResult(domain, vt.data?.attributes)
    }

    private fun toResult(target: String, attrs: com.cyberlens.app.data.api.VtAttributes?): ThreatIntelResult {
        val stats = attrs?.last_analysis_stats
        val malicious = stats?.malicious ?: 0
        val suspicious = stats?.suspicious ?: 0
        val harmless = stats?.harmless ?: 0
        val risk = when {
            malicious > 0 -> RiskLevel.MALICIOUS
            suspicious > 0 -> RiskLevel.SUSPICIOUS
            harmless > 0 -> RiskLevel.SAFE
            else -> RiskLevel.UNKNOWN
        }
        return ThreatIntelResult(
            target = target,
            apiKeyConfigured = true,
            maliciousVotes = malicious,
            suspiciousVotes = suspicious,
            harmlessVotes = harmless,
            reputation = attrs?.reputation,
            riskLevel = risk,
            summary = "Based on VirusTotal community analysis engines"
        )
    }

    private fun demoResult(target: String): ThreatIntelResult = ThreatIntelResult(
        target = target,
        apiKeyConfigured = false,
        maliciousVotes = 0,
        suspiciousVotes = 0,
        harmlessVotes = 0,
        reputation = null,
        riskLevel = RiskLevel.UNKNOWN,
        summary = "Demo mode: add a VirusTotal API key (VIRUSTOTAL_API_KEY) to enable live threat intelligence lookups."
    )
}
