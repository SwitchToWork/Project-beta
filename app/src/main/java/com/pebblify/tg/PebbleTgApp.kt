package com.pebblify.tg

import android.app.Application
import com.pebblify.tg.core.AppContext

class PebbleTgApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContext.init(this)
    }
}
