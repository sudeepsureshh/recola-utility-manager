package com.example.recolautilitymanager

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.MainScope

fun lifecycleScopeOrNull(context: Context): CoroutineScope? {

    return try {
        MainScope()
    } catch (e: Exception) {
        GlobalScope
    }
}