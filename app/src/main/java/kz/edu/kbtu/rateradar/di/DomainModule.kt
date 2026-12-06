package kz.edu.kbtu.rateradar.di

import kz.edu.kbtu.rateradar.domain.usecase.GetOfficesUseCase
import kz.edu.kbtu.rateradar.domain.usecase.ToggleFavoriteUseCase
import kz.edu.kbtu.rateradar.domain.usecase.UpdateFavoriteNoteUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { GetOfficesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { UpdateFavoriteNoteUseCase(get()) }
}
