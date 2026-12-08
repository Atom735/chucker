package com.chuckerteam.chucker.internal.support

import android.content.Context
import android.util.Log
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.chuckerteam.chucker.R

internal object LogPriorityFormat {

    fun letter(priority: Int): String = when (priority) {
        Log.VERBOSE -> "V"
        Log.DEBUG -> "D"
        Log.INFO -> "I"
        Log.WARN -> "W"
        Log.ERROR -> "E"
        Log.ASSERT -> "A"
        else -> "?"
    }

    @ColorRes
    fun colorRes(priority: Int): Int = when (priority) {
        Log.VERBOSE -> R.color.chucker_log_verbose
        Log.DEBUG -> R.color.chucker_log_debug
        Log.INFO -> R.color.chucker_log_info
        Log.WARN -> R.color.chucker_log_warn
        Log.ERROR -> R.color.chucker_log_error
        Log.ASSERT -> R.color.chucker_log_assert
        else -> R.color.chucker_status_default
    }

    fun color(context: Context, priority: Int): Int {
        return ContextCompat.getColor(context, colorRes(priority))
    }
}
