package kz.edu.kbtu.rateradar.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.messaging
import kz.edu.kbtu.rateradar.data.repository.AnalyticsRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.AuthRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.FavoritesRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.PushTokenRepositoryImpl
import kz.edu.kbtu.rateradar.domain.repository.AnalyticsRepository
import kz.edu.kbtu.rateradar.domain.repository.AuthRepository
import kz.edu.kbtu.rateradar.domain.repository.FavoritesRepository
import kz.edu.kbtu.rateradar.domain.repository.PushTokenRepository
import kz.edu.kbtu.rateradar.presentation.LoginViewModel
import kz.edu.kbtu.rateradar.presentation.FavoritesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }
    single { Firebase.analytics }
    single { Firebase.messaging }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<FavoritesRepository> { FavoritesRepositoryImpl(get()) }
    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { (uid: String) -> FavoritesViewModel(uid, get(), get()) }
}
