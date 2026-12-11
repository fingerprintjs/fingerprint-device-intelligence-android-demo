package com.fingerprintjs.android.fpjs_pro_demo.di

import com.fingerprintjs.android.fpjs_pro_demo.App
import com.fingerprintjs.android.fpjs_pro_demo.di.components.common.CommonComponent
import com.fingerprintjs.android.fpjs_pro_demo.di.modules.AnalyticsBindingModule
import com.fingerprintjs.android.fpjs_pro_demo.di.modules.AppBindingModule
import com.fingerprintjs.android.fpjs_pro_demo.di.modules.AppModule
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsCoordinator
import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashReporter
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashReportingCoordinator
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder
import dagger.BindsInstance
import dagger.Component

@AppScope
@Component(
    modules = [
        AnalyticsBindingModule::class,
        AppBindingModule::class,
        AppModule::class,
    ],
    dependencies = [
        CommonComponent::class
    ]
)
interface AppComponent : ViewModelProvidingComponent {

    val crashReporter: CrashReporter
    val crashReportingCoordinator: CrashReportingCoordinator
    val errorRecorder: ErrorRecorder
    val breadcrumbRecorder: BreadcrumbRecorder
    val analyticsRecorder: AnalyticsRecorder
    val analyticsCoordinator: AnalyticsCoordinator

    @Component.Builder
    interface Builder {
        fun build(): AppComponent

        fun commonComponent(component: CommonComponent): Builder

        @BindsInstance
        fun app(application: App): Builder
    }
}
