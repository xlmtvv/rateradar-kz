package kz.edu.kbtu.rateradar

import android.app.Application
import kz.edu.kbtu.rateradar.di.appModule
import kz.edu.kbtu.rateradar.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RateRadarApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@RateRadarApplication)
            modules(networkModule, appModule)
        }
    }
}
