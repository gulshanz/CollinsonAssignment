package com.gulshan.collinsonassignment.di

import androidx.room.Room
import com.gulshan.collinsonassignment.data.local.db.AppDatabase
import com.gulshan.collinsonassignment.data.remote.api.GeocodingApi
import com.gulshan.collinsonassignment.data.remote.api.WeatherApi
import com.gulshan.collinsonassignment.data.repository.CityRepositoryImpl
import com.gulshan.collinsonassignment.data.repository.WeatherRepositoryImpl
import com.gulshan.collinsonassignment.data.source.local.CityLocalDataSource
import com.gulshan.collinsonassignment.data.source.local.CityLocalDataSourceImpl
import com.gulshan.collinsonassignment.data.source.local.WeatherLocalDataSource
import com.gulshan.collinsonassignment.data.source.local.WeatherLocalDataSourceImpl
import com.gulshan.collinsonassignment.data.source.remote.CityRemoteDataSource
import com.gulshan.collinsonassignment.data.source.remote.CityRemoteDataSourceImpl
import com.gulshan.collinsonassignment.data.source.remote.WeatherRemoteDataSource
import com.gulshan.collinsonassignment.data.source.remote.WeatherRemoteDataSourceImpl
import com.gulshan.collinsonassignment.data.util.NetworkMonitor
import com.gulshan.collinsonassignment.domain.repository.CityRepository
import com.gulshan.collinsonassignment.domain.repository.WeatherRepository
import com.gulshan.collinsonassignment.domain.scorer.ActivityRankingEngine
import com.gulshan.collinsonassignment.domain.usecase.GetActivityRankingsUseCase
import com.gulshan.collinsonassignment.domain.usecase.GetRecentCitiesUseCase
import com.gulshan.collinsonassignment.domain.usecase.SearchCitiesUseCase
import com.gulshan.collinsonassignment.presentation.mvi.WeatherViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    // Utility
    single { NetworkMonitor(androidContext()) }

    // Network Client
    single {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    single<GeocodingApi> {
        Retrofit.Builder()
            .baseUrl(GeocodingApi.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeocodingApi::class.java)
    }

    single<WeatherApi> {
        Retrofit.Builder()
            .baseUrl(WeatherApi.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    // Room Database & DAOs
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "collinson_weather.db"
        ).build()
    }

    single { get<AppDatabase>().cityDao() }
    single { get<AppDatabase>().weatherCacheDao() }

    // Data Sources (SOLID - Single Responsibility & Dependency Inversion)
    single<CityLocalDataSource> { CityLocalDataSourceImpl(get()) }
    single<CityRemoteDataSource> { CityRemoteDataSourceImpl(get()) }
    single<WeatherLocalDataSource> { WeatherLocalDataSourceImpl(get()) }
    single<WeatherRemoteDataSource> { WeatherRemoteDataSourceImpl(get()) }

    // Repositories
    single<CityRepository> { CityRepositoryImpl(get(), get()) }
    single<WeatherRepository> { WeatherRepositoryImpl(get(), get()) }

    // Domain & Ranking Engine
    single { ActivityRankingEngine() }
    factory { SearchCitiesUseCase(get()) }
    factory { GetRecentCitiesUseCase(get()) }
    factory { GetActivityRankingsUseCase(get(), get(), get()) }

    // ViewModel
    viewModel { WeatherViewModel(get(), get(), get(), get()) }
}
