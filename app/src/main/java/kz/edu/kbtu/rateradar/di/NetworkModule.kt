package kz.edu.kbtu.rateradar.di

import kz.edu.kbtu.rateradar.data.remote.ApiService
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    single { OkHttpClient() }

    single {
        Retrofit.Builder()
            .baseUrl("https://api.frankfurter.dev/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single { get<Retrofit>().create(ApiService::class.java) }
}
