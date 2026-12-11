package com.fingerprintjs.android.fpjs_pro_demo.di.modules

import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorderImpl
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.FirebaseAnalyticsReporter
import dagger.Binds
import dagger.Module

@Module
interface AnalyticsBindingModule {

    @Binds
    fun bindAnalyticsReporter(analyticsReporter: FirebaseAnalyticsReporter): AnalyticsReporter

    @Binds
    fun bindAnalyticsRecorder(impl: AnalyticsRecorderImpl): AnalyticsRecorder
}
