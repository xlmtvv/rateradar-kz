package kz.edu.kbtu.rateradar

import android.app.Application
import kz.edu.kbtu.rateradar.di.dataModule
import kz.edu.kbtu.rateradar.di.domainModule
import kz.edu.kbtu.rateradar.di.presentationModule
import kz.edu.kbtu.rateradar.presentation.notifications.createNotificationChannel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RateRadarApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RateRadarApplication)
            modules(dataModule, domainModule, presentationModule)
        }
        createNotificationChannel(this)
    }
}
