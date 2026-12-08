package com.chuckerteam.chucker.api

/**
 * Lifecycle statuses for a [ChuckerLogSession] (no-op artifact).
 */
public object ChuckerSessionStatus {
    public const val OPEN: String = "OPEN"
    public const val PENDING: String = "PENDING"
    public const val RUNNING: String = "RUNNING"
    public const val SUCCESS: String = "SUCCESS"
    public const val ERROR: String = "ERROR"
    public const val CLOSED: String = "CLOSED"

    public fun isTerminal(status: String): Boolean {
        return status == SUCCESS || status == ERROR || status == CLOSED
    }
}
