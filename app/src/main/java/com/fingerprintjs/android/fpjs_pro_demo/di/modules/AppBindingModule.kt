package com.fingerprintjs.android.fpjs_pro_demo.di.modules

import android.app.Application
import android.content.Context
import com.fingerprintjs.android.fpjs_pro_demo.App
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorderImpl
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.FirebaseAnalyticsReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashContextRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashContextRecorderImpl
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.FirebaseCrashReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.permissions.PermissionChecker
import com.fingerprintjs.android.fpjs_pro_demo.domain.permissions.PermissionCheckerImpl
import com.fingerprintjs.android.fpjs_pro_demo.storage.BackingStorage
import com.fingerprintjs.android.fpjs_pro_demo.storage.Serializer
import com.fingerprintjs.android.fpjs_pro_demo.storage.impl.JsonSerializer
import com.fingerprintjs.android.fpjs_pro_demo.storage.impl.SharedPreferencesStorage
import dagger.Binds
import dagger.Module

@Module
interface AppBindingModule {

    @Binds
    fun bindAppToApplication(application: App): Application

    @Binds
    fun bindAppToContext(application: App): Context

    @Binds
    fun bindPermissionChecker(impl: PermissionCheckerImpl): PermissionChecker

    @Binds
    fun bindSerializer(serializer: JsonSerializer): Serializer

    @Binds
    fun bindBackingStorage(backingStorage: SharedPreferencesStorage): BackingStorage

    @Binds
    fun bindCrashReporter(crashReporter: FirebaseCrashReporter): CrashReporter

    @Binds
    fun bindCrashContextRecorder(impl: CrashContextRecorderImpl): CrashContextRecorder

    @Binds
    fun bindAnalyticsReporter(analyticsReporter: FirebaseAnalyticsReporter): AnalyticsReporter

    @Binds
    fun bindAnalyticsRecorder(impl: AnalyticsRecorderImpl): AnalyticsRecorder
}
