package kz.edu.kbtu.rateradar.di

import kz.edu.kbtu.rateradar.presentation.MainViewModel
import kz.edu.kbtu.rateradar.presentation.auth.AuthViewModel
import kz.edu.kbtu.rateradar.presentation.details.OfficeDetailsViewModel
import kz.edu.kbtu.rateradar.presentation.favorites.FavoritesViewModel
import kz.edu.kbtu.rateradar.presentation.offices.OfficesViewModel
import kz.edu.kbtu.rateradar.presentation.profile.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { MainViewModel(get(), get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { OfficesViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { (officeId: String) -> OfficeDetailsViewModel(officeId, get(), get(), get(), get()) }
    viewModel { FavoritesViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get()) }
}
