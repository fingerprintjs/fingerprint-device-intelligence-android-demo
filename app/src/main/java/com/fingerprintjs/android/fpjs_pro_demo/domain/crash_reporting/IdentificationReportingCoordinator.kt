package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprintjs.android.fpjs_pro_demo.domain.analytics.AnalyticsRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.github.michaelbull.result.onFailure
import javax.inject.Inject

class IdentificationReportingCoordinator @Inject constructor(
    private val crashContextRecorder: CrashContextRecorder,
    private val errorRecorder: ErrorRecorder,
    private val breadcrumbRecorder: BreadcrumbRecorder,
    private val analyticsRecorder: AnalyticsRecorder,
) {

    fun onStarted() {
        breadcrumbRecorder.identificationStarted()
        analyticsRecorder.recordIdentificationRequested()
    }

    fun onFinished(result: FingerprintJSProResult, customKeysEnabled: Boolean) {
        breadcrumbRecorder.identificationFinished(result)
        crashContextRecorder.recordIdentification(result)
        result.onFailure { errorRecorder.recordIdentificationFailure(it, customKeysEnabled) }
        analyticsRecorder.recordIdentification(result)
    }
}
