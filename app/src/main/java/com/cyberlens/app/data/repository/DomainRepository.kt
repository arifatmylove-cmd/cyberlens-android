package com.cyberlens.app.data.repository

import com.cyberlens.app.data.api.DnsApiService
import com.cyberlens.app.data.api.HeaderCheckService
import com.cyberlens.app.data.api.RdapApiService
import com.cyberlens.app.data.api.WebsiteScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class DnsRecordSet(
    val aRecords: List<String>,
    val mxRecords: List<String>,
    val nsRecords: List<String>
)

data class DomainAnalysisResult(
    val domain: String,
    val registrar: String?,
    val createdDate: String?,
    val expiryDate: String?,
    val status: List<String>,
    val dns: DnsRecordSet,
    val security: WebsiteScanResult?
)

class DomainRepository @Inject constructor(
    private val dnsApiService: DnsApiService,
    private val rdapApiService: RdapApiService,
    private val headerCheckService: HeaderCheckService
) {
    suspend fun analyze(domain: String): Result<DomainAnalysisResult> = withContext(Dispatchers.IO) {
        try {
            val cleanDomain = domain.removePrefix("https://").removePrefix("http://").trim('/')

            val aRecords = runCatching { dnsApiService.resolve(cleanDomain, "A").Answer?.map { it.data } ?: emptyList() }.getOrDefault(emptyList())
            val mxRecords = runCatching { dnsApiService.resolve(cleanDomain, "MX").Answer?.map { it.data } ?: emptyList() }.getOrDefault(emptyList())
            val nsRecords = runCatching { dnsApiService.resolve(cleanDomain, "NS").Answer?.map { it.data } ?: emptyList() }.getOrDefault(emptyList())

            var registrar: String? = null
            var created: String? = null
            var expiry: String? = null
            var status: List<String> = emptyList()

            try {
                val rdap = rdapApiService.lookupDomain(cleanDomain)
                status = rdap.status ?: emptyList()
                created = rdap.events?.firstOrNull { it.eventAction == "registration" }?.eventDate
                expiry = rdap.events?.firstOrNull { it.eventAction == "expiration" }?.eventDate
                registrar = rdap.entities?.firstOrNull { it.roles?.contains("registrar") == true }?.let { "Registrar on file" }
            } catch (e: Exception) {
                // RDAP may not be available for all TLDs; DNS results still show
            }

            val security = runCatching { headerCheckService.scan(cleanDomain) }.getOrNull()

            Result.success(
                DomainAnalysisResult(
                    domain = cleanDomain,
                    registrar = registrar,
                    createdDate = created,
                    expiryDate = expiry,
                    status = status,
                    dns = DnsRecordSet(aRecords, mxRecords, nsRecords),
                    security = security
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
