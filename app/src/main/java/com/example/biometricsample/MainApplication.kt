package com.example.biometricsample

import android.app.Application
import com.example.biometricsample.data.api.ApiService
import com.example.biometricsample.data.api.SimulationApiService
import com.example.biometricsample.data.local.SecureCache
import com.example.biometricsample.data.repository.LoginRepository
import com.example.biometricsample.data.repository.PaymentRepository
import com.example.biometricsample.data.repository.SettingsRepository
import com.example.biometricsample.data.repository.TokenRepository
import com.example.biometricsample.screen.home.HomeViewModel
import com.example.biometricsample.screen.login.LoginViewModel
import com.example.biometricsample.shared.ActivityRetriever
import com.example.biometricsample.shared.AppCrypto
import com.example.biometricsample.shared.ScreenNavigator
import com.example.biometricsample.shared.BiometricAuthenticator
import com.example.biometricsample.shared.DialogNavigator
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single { SecureCache(get()) }
    single<ApiService> { SimulationApiService(get(), get()) }

    factory { LoginRepository(get()) }
    factory { PaymentRepository(get()) }
    factory { SettingsRepository(get()) }
    factory { TokenRepository(get()) }
}

val screenModule = module {
    viewModel {
        LoginViewModel(
            get(),
            get(), get(),
            get(), get(), get(),
            get(),
        )
    }
    viewModel {
        HomeViewModel(
            get(),
            get(), get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
}

val utilsModule = module {
    single { AppCrypto() }
    single { BiometricAuthenticator(get(), get()) }
    single { ScreenNavigator(get()) }
    single { DialogNavigator(get()) }
    single { ActivityRetriever(get()) }
}

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            modules(dataModule, screenModule, utilsModule)
            koin.get<ActivityRetriever>()
            koin.get<AppCrypto>()
        }
    }
}