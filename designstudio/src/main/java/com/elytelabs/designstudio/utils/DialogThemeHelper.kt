package com.elytelabs.designstudio.utils

import android.content.Context
import android.util.TypedValue
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.graphics.toColorInt

object DialogThemeHelper {

    fun getThemedContext(context: Context): Context {
        val typedValue = TypedValue()
        val isMaterial = context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorSurface,
            typedValue,
            true
        )

        return if (isMaterial) {
            context
        } else {
            ContextThemeWrapper(
                context,
                com.google.android.material.R.style.Theme_MaterialComponents_DayNight_NoActionBar
            )
        }
    }

    fun resolveThemeAccentColor(context: Context): Int {
        val typedValue = TypedValue()
        val theme = context.theme

        if (theme.resolveAttribute(androidx.appcompat.R.attr.colorAccent, typedValue, true)) {
            if (typedValue.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data
            }
        }

        if (theme.resolveAttribute(androidx.appcompat.R.attr.colorPrimary, typedValue, true)) {
            if (typedValue.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data
            }
        }

        if (theme.resolveAttribute(android.R.attr.colorPrimary, typedValue, true)) {
            if (typedValue.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data
            }
        }

        return "#10B981".toColorInt()
    }
}
