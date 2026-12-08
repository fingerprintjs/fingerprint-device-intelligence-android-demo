package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.stableCode
import com.github.michaelbull.result.onFailure
import com.github.michaelbull.result.onSuccess
import javax.inject.Inject

@AppScope
class BreadcrumbRecorderImpl @Inject constructor(
    private val crashReporter: CrashReporter,
) : BreadcrumbRecorder {

    override fun screenOpened(screenName: String) {
        crashReporter.log("Screen: $screenName")
    }

    override fun identificationStarted() {
        crashReporter.log("Identification: started")
    }

    override fun identificationFinished(result: FingerprintJSProResult) {
        result
            .onSuccess { crashReporter.log("Identification: succeeded") }
            .onFailure { crashReporter.log("Identification: failed (${it.stableCode()})") }
    }

    override fun httpStarted() {
        crashReporter.log("HTTP: started")
    }

    override fun httpFinished(statusCode: Int) {
        crashReporter.log("HTTP: finished ($statusCode)")
    }

    override fun httpFailed(throwable: Throwable) {
        crashReporter.log("HTTP: failed (${throwable.typeName()})")
    }

    override fun permissionsResult(results: Map<String, Boolean>) {
        results.forEach { (permission, granted) ->
            val outcome = if (granted) "granted" else "denied"
            crashReporter.log("Permission: ${permission.substringAfterLast('.')} $outcome")
        }
    }

    override fun userAction(action: BreadcrumbRecorder.UserAction) {
        crashReporter.log("Action: ${action.name}")
    }

    override fun intentUnavailable(target: ErrorRecorder.IntentTarget) {
        crashReporter.log("Intent: no app to open ${target.name.lowercase()}")
    }

    override fun uncaughtCoroutineException(throwable: Throwable) {
        crashReporter.log("Coroutine: uncaught ${throwable.typeName()}")
    }
}
