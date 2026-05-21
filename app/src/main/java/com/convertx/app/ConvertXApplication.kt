package com.convertx.app

import android.app.Application
import com.convertx.app.presentation.AdManager
import com.convertx.app.widget.CurrencyAlertWorker
import com.convertx.app.widget.DailyFactWorker
import com.convertx.app.widget.WidgetUpdateWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ConvertXApplication : Application() {

    @Inject
    lateinit var adManager: AdManager

    override fun onCreate() {
        super.onCreate()
        adManager.initialize()
        WidgetUpdateWorker.schedule(this)
        CurrencyAlertWorker.schedule(this)
        DailyFactWorker.schedule(this)
    }
}