package com.trian0.viary.di

import androidx.room.Room
import com.trian0.viary.BuildConfig
import com.trian0.viary.MainViewModel
import com.trian0.viary.data.database.MIGRATION_1_2
import com.trian0.viary.data.database.MIGRATION_2_3
import com.trian0.viary.data.database.ViaryDatabase
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.helpers.DirectionsClient
import com.trian0.viary.helpers.IntroStore
import com.trian0.viary.helpers.LocationHelper
import com.trian0.viary.ui.checkpoint.CheckpointViewModel
import com.trian0.viary.ui.create.CreateViewModel
import com.trian0.viary.ui.historical.HistoricalViewModel
import com.trian0.viary.ui.home.HomeViewModel
import com.trian0.viary.ui.newplan.NewPlanViewModel
import com.trian0.viary.ui.plans.PlansViewModel
import com.trian0.viary.ui.viarydetails.ViaryDetailsViewModel
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModules = module {
    single { LocationHelper(androidContext()) }
    single { OkHttpClient() }
    single { IntroStore(androidContext()) }
    single { DirectionsClient(get(), BuildConfig.MAPBOX_ACCESS_TOKEN) }
    viewModelOf(::CreateViewModel)
    viewModelOf(::CheckpointViewModel)
    viewModel { HomeViewModel(get(), get(), Dispatchers.IO) }
    viewModel { HistoricalViewModel(get(), Dispatchers.IO) }
    viewModel { PlansViewModel(get()) }
    viewModel { NewPlanViewModel(get()) }
    viewModel { ViaryDetailsViewModel(get(), get(), Dispatchers.IO) }
    viewModel { MainViewModel(get(), get(), get(), Dispatchers.IO) }
}

val storageModule = module {
    single {
        Room.databaseBuilder(
            context = androidContext(),
            klass = ViaryDatabase::class.java,
            name = "viary.db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    }
    single { get<ViaryDatabase>().viaryDao() }
    single { get<ViaryDatabase>().checkpointDao() }
    single { get<ViaryDatabase>().planDao() }
    single { PlanRepository(get()) }
    single { ViaryRepository(get(), get(), androidContext()) }
}