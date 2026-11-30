package kz.edu.kbtu.rateradar.di

import kz.edu.kbtu.rateradar.BuildConfig
import kz.edu.kbtu.rateradar.data.repository.ExchangeOfficeRepositoryImpl
import kz.edu.kbtu.rateradar.data.repository.ExchangeRateRepositoryImpl
import kz.edu.kbtu.rateradar.domain.repository.ExchangeOfficeRepository
import kz.edu.kbtu.rateradar.domain.repository.ExchangeRateRepository
import kz.edu.kbtu.rateradar.presentation.RateRadarViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    factory<ExchangeOfficeRepository> {
        ExchangeOfficeRepositoryImpl(shouldFail = BuildConfig.SIMULATE_LOAD_ERROR)
    }
    single<ExchangeRateRepository> { ExchangeRateRepositoryImpl(get()) }
    viewModel { RateRadarViewModel(get(), get()) }
}
