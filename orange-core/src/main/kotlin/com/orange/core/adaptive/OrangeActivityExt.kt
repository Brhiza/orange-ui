package com.orange.core.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

internal tailrec fun Context.findOrangeActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findOrangeActivity()
    else -> null
}
