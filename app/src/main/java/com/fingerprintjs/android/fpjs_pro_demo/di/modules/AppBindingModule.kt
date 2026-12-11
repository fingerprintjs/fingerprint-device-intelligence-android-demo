package com.fingerprintjs.android.fpjs_pro_demo.di.modules

import android.app.Application
import android.content.Context
import com.fingerprintjs.android.fpjs_pro_demo.App
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorderImpl
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashContextRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashContextRecorderImpl
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorderImpl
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
    fun bindErrorRecorder(impl: ErrorRecorderImpl): ErrorRecorder

    @Binds
    fun bindBreadcrumbRecorder(impl: BreadcrumbRecorderImpl): BreadcrumbRecorder
}
