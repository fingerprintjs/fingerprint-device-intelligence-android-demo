package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult

interface BreadcrumbRecorder {

    fun screenOpened(screenName: String)

    fun identificationStarted()

    fun identificationFinished(result: FingerprintJSProResult)

    fun httpStarted()

    fun httpFinished(statusCode: Int)

    fun httpFailed(throwable: Throwable)

    fun permissionsResult(results: Map<String, Boolean>)

    fun userAction(action: UserAction)

    fun intentUnavailable(target: ErrorRecorder.IntentTarget)

    fun uncaughtCoroutineException(throwable: Throwable)

    enum class UserAction {
        Reload,
        Copy,
        OpenLink,
        OpenPlayStore,
        ToggleMocking,
        SaveCustomKeysEnabled,
        SaveCustomKeysDisabled,
        SaveCustomKeysRejected,
    }
}
