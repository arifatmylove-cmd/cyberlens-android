package com.cyberlens.app.data.repository

import com.cyberlens.app.data.api.PlatformResult
import com.cyberlens.app.data.api.UsernameOsintService
import javax.inject.Inject

data class UsernameOsintResult(
    val username: String,
    val platforms: List<PlatformResult>,
    val foundCount: Int,
    val overallConfidence: Int
)

class UsernameRepository @Inject constructor(
    private val service: UsernameOsintService
) {
    suspend fun search(username: String): Result<UsernameOsintResult> = runCatching {
        val results = service.search(username)
        val found = results.count { it.found }
        val avgConfidence = if (results.isNotEmpty()) results.sumOf { it.confidence } / results.size else 0
        UsernameOsintResult(
            username = username,
            platforms = results,
            foundCount = found,
            overallConfidence = avgConfidence
        )
    }
}
