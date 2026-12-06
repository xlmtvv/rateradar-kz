package kz.edu.kbtu.rateradar

import android.app.Application
import kz.edu.kbtu.rateradar.presentation.notifications.createReminderChannel
import kz.edu.kbtu.rateradar.di.firebaseModule
import kz.edu.kbtu.rateradar.di.appModule
import kz.edu.kbtu.rateradar.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RateRadarApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        createReminderChannel(this)
        startKoin {
            androidContext(this@RateRadarApplication)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}
