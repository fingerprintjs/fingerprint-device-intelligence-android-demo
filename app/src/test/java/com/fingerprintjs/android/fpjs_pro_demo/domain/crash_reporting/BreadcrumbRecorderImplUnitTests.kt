package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.FingerprintResponse
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder.UserAction
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import junit.framework.TestCase
import org.junit.Test
import java.io.IOException

class BreadcrumbRecorderImplUnitTests {

    private val crashReporter = MockCrashReporter()
    private val recorder = BreadcrumbRecorderImpl(crashReporter)

    @Test
    fun givenScreen_whenOpened_thenLogsScreenName() {
        recorder.screenOpened("Settings")

        TestCase.assertEquals(listOf("Screen: Settings"), crashReporter.logs)
    }

    @Test
    fun givenSuccessfulIdentification_whenFinished_thenLogsStartAndSuccessWithoutIds() {
        recorder.identificationStarted()
        recorder.identificationFinished(Ok(FingerprintResponse(eventId = "event-1", visitorId = "visitor-1")))

        TestCase.assertEquals(listOf("Identification: started", "Identification: succeeded"), crashReporter.logs)
    }

    @Test
    fun givenFailedIdentification_whenFinished_thenLogsStableCodeOnly() {
        recorder.identificationFinished(Err(NetworkUnavailableError()))

        TestCase.assertEquals(listOf("Identification: failed (network_unavailable)"), crashReporter.logs)
    }

    @Test
    fun givenHttpRequest_whenFinished_thenLogsStartAndStatusCode() {
        recorder.httpStarted()
        recorder.httpFinished(404)

        TestCase.assertEquals(listOf("HTTP: started", "HTTP: finished (404)"), crashReporter.logs)
    }

    @Test
    fun givenHttpRequest_whenFailed_thenLogsExceptionTypeOnly() {
        recorder.httpFailed(IOException("https://api.example/event/v4/request-id?secret=value"))

        TestCase.assertEquals(listOf("HTTP: failed (IOException)"), crashReporter.logs)
    }

    @Test
    fun givenPermissionResults_whenRecorded_thenLogsShortNameAndOutcome() {
        recorder.permissionsResult(
            results = mapOf(
                "android.permission.ACCESS_FINE_LOCATION" to false,
                "android.permission.ACCESS_COARSE_LOCATION" to true,
            )
        )

        TestCase.assertEquals(
            listOf("Permission: ACCESS_FINE_LOCATION denied", "Permission: ACCESS_COARSE_LOCATION granted"),
            crashReporter.logs,
        )
    }

    @Test
    fun givenUserAction_whenRecorded_thenLogsActionName() {
        recorder.userAction(UserAction.Copy)

        TestCase.assertEquals(listOf("Action: Copy"), crashReporter.logs)
    }

    @Test
    fun givenNoAppForIntent_whenRecorded_thenLogsTarget() {
        recorder.intentUnavailable(ErrorRecorder.IntentTarget.PlayStore)

        TestCase.assertEquals(listOf("Intent: no app to open playstore"), crashReporter.logs)
    }

    @Test
    fun givenUncaughtCoroutineException_whenRecorded_thenLogsExceptionTypeOnly() {
        recorder.uncaughtCoroutineException(IllegalStateException("secret-key-value"))

        TestCase.assertEquals(listOf("Coroutine: uncaught IllegalStateException"), crashReporter.logs)
    }
}
