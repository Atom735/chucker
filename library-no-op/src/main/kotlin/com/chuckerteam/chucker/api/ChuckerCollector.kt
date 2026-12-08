package com.chuckerteam.chucker.api

import android.content.Context
import android.net.Uri

/**
 * No-op implementation that still supports [ChuckerSessionFactory] via logcat-only sessions.
 */
@Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
public class ChuckerCollector @JvmOverloads constructor(
    context: Context,
    public var showNotification: Boolean = true,
    retentionPeriod: RetentionManager.Period = RetentionManager.Period.ONE_WEEK
) : ChuckerSessionFactory {
    @Suppress("FunctionOnlyReturningConstant")
    public fun writeTransactions(
        context: Context,
        startTimestamp: Long?,
        exportFormat: ExportFormat = ExportFormat.LOG
    ): Uri? = null

    public fun onLog(
        priority: Int,
        tag: String?,
        message: String,
        throwable: Throwable? = null
    ) {
        // Empty method for the library-no-op artifact
    }

    override fun openSession(
        name: String,
        tag: String?,
        initialStatus: String
    ): ChuckerLogSession {
        val resolvedTag = tag?.takeIf { it.isNotBlank() } ?: name
        return NoOpChuckerLogSession(name = name, tag = resolvedTag, initialStatus = initialStatus)
    }
}
