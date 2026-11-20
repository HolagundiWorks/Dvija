package com.hcworks.designsystem

import android.content.Context
import androidx.core.content.ContextCompat

/** A result status. Every status has an icon, a text colour, a container colour and a word, so none depends on colour alone. */
enum class Status { PASS, FAIL, PENDING }

object StatusStyle {
    /** The tick, the cross, or the grey dash. */
    fun icon(status: Status): Int = when (status) {
        Status.PASS -> R.drawable.ds_ic_tick
        Status.FAIL -> R.drawable.ds_ic_cross
        Status.PENDING -> R.drawable.ds_ic_pending
    }

    /** The status word, in Kannada, for content descriptions and labels. */
    fun word(status: Status): String = when (status) {
        Status.PASS -> "ಶುಭ"
        Status.FAIL -> "ಅಶುಭ"
        Status.PENDING -> "ಬಾಕಿ"
    }

    /** The text colour for a value with this status. */
    fun color(context: Context, status: Status): Int = ContextCompat.getColor(context, when (status) {
        Status.PASS -> R.color.ds_status_pass
        Status.FAIL -> R.color.ds_status_fail
        Status.PENDING -> R.color.ds_status_pending
    })

    /** The light panel behind a status card. */
    fun container(context: Context, status: Status): Int = ContextCompat.getColor(context, when (status) {
        Status.PASS -> R.color.ds_status_pass_container
        Status.FAIL -> R.color.ds_status_fail_container
        Status.PENDING -> R.color.ds_status_pending_container
    })
}
