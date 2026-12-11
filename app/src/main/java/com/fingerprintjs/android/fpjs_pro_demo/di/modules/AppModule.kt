package com.fingerprintjs.android.fpjs_pro_demo.di.modules

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.fingerprintjs.android.fpjs_pro_demo.constants.Credentials
import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Named

@Module
class AppModule {

    @Provides
    @AppScope
    @Named("networkTimeoutMillis")
    fun provideNetworkCallTimeoutMillis(): Int = 60_000

    @Provides
    @AppScope
    @Named("defaultEndpointUrl")
    fun provideDefaultEndpointUrl(): String = Credentials.endpointUrl

    @Provides
    @AppScope
    @Named("androidId")
    @SuppressLint("HardwareIds")
    fun provideAndroidId(context: Context): String = runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }.getOrNull().orEmpty()

    @Provides
    @AppScope
    fun provideOkHttpClient(
        @Named("networkTimeoutMillis") networkTimeoutMillis: Int,
    ): OkHttpClient {
        val timeout = networkTimeoutMillis.toLong()
        val timeUnit = TimeUnit.MILLISECONDS
        return OkHttpClient.Builder()
            .callTimeout(timeout, timeUnit)
            .connectTimeout(timeout, timeUnit)
            .writeTimeout(timeout, timeUnit)
            .readTimeout(timeout, timeUnit)
            .build()
    }

    @Provides
    @AppScope
    fun provideApplicationCoroutineScope(
        errorRecorder: ErrorRecorder,
        breadcrumbRecorder: BreadcrumbRecorder,
    ): CoroutineScope {
        val exceptionHandler = CoroutineExceptionHandler { context, throwable ->
            breadcrumbRecorder.uncaughtCoroutineException(throwable)
            errorRecorder.recordUncaughtCoroutineException(context[CoroutineName]?.name, throwable)
        }
        return CoroutineScope(
            SupervisorJob() + Dispatchers.Default + exceptionHandler
        )
    }
}
