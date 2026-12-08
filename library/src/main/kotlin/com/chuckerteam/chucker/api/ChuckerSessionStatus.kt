package com.chuckerteam.chucker.api

/**
 * Lifecycle statuses for a [ChuckerLogSession], analogous to HTTP pending / response / done.
 */
public object ChuckerSessionStatus {
    /** Session created and accepting logs. */
    public const val OPEN: String = "OPEN"

    /** Work in flight (like HTTP request sent, waiting). */
    public const val PENDING: String = "PENDING"

    /** Actively running / progressing. */
    public const val RUNNING: String = "RUNNING"

    /** Finished successfully. */
    public const val SUCCESS: String = "SUCCESS"

    /** Finished with failure. */
    public const val ERROR: String = "ERROR"

    /** Explicitly closed (terminal). */
    public const val CLOSED: String = "CLOSED"

    public fun isTerminal(status: String): Boolean {
        return status == SUCCESS || status == ERROR || status == CLOSED
    }
}
