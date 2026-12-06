package kz.edu.kbtu.rateradar.di

import androidx.room.Room
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kz.edu.kbtu.rateradar.data.local.RateRadarDatabase
import kz.edu.kbtu.rateradar.data.local.settingsDataStore
import kz.edu.kbtu.rateradar.data.remote.RateRadarApi
import kz.edu.kbtu.rateradar.data.repository.AuthRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.FavoriteRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.LocationRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.OfficeRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.SettingsRepositoryImpl
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository
import kz.edu.kbtu.rateradar.domain.repository.LocationRepository
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository
import kz.edu.kbtu.rateradar.domain.repository.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val dataModule = module {
    // Network
    single {
        Retrofit.Builder()
            .baseUrl(RateRadarApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RateRadarApi::class.java)
    }

    // Local storage
    single {
        Room.databaseBuilder(androidContext(), RateRadarDatabase::class.java, "rateradar.db").build()
    }
    single { get<RateRadarDatabase>().officeDao() }
    single { androidContext().settingsDataStore }

    // Firebase and location
    single { Firebase.auth }
    single { Firebase.firestore }
    single { LocationServices.getFusedLocationProviderClient(androidContext()) }

    // Repositories
    single<OfficeRepository> { OfficeRepositoryImpl(get(), get()) }
    single<FavoriteRepository> { FavoriteRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<LocationRepository> { LocationRepositoryImpl(androidContext(), get()) }
}
