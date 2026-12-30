package com.pebblify.tg.core

import android.content.Context

/** The application context, for the layers that have no activity to ask. */
object AppContext {
    lateinit var app: Context
        private set

    fun init(context: Context) {
        app = context.applicationContext
    }
}
