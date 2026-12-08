package com.chuckerteam.chucker.internal.support

import android.content.Context
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.api.ChuckerSessionStatus

internal object SessionStatusFormat {

    fun shortLabel(status: String): String = when (status) {
        ChuckerSessionStatus.OPEN -> "OPEN"
        ChuckerSessionStatus.PENDING -> "PEND"
        ChuckerSessionStatus.RUNNING -> "RUN"
        ChuckerSessionStatus.SUCCESS -> "OK"
        ChuckerSessionStatus.ERROR -> "ERR"
        ChuckerSessionStatus.CLOSED -> "DONE"
        else -> status.take(4).uppercase()
    }

    @ColorRes
    fun colorRes(status: String): Int = when (status) {
        ChuckerSessionStatus.OPEN -> R.color.chucker_session_open
        ChuckerSessionStatus.PENDING -> R.color.chucker_session_pending
        ChuckerSessionStatus.RUNNING -> R.color.chucker_session_running
        ChuckerSessionStatus.SUCCESS -> R.color.chucker_session_success
        ChuckerSessionStatus.ERROR -> R.color.chucker_session_error
        ChuckerSessionStatus.CLOSED -> R.color.chucker_session_closed
        else -> R.color.chucker_status_default
    }

    fun color(context: Context, status: String): Int {
        return ContextCompat.getColor(context, colorRes(status))
    }
}
