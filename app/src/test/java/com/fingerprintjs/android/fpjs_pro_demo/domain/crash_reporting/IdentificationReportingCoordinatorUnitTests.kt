package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.ApiKeyNotFound
import com.fingerprint.android.Configuration
import com.github.michaelbull.result.Err
import dagger.Lazy
import junit.framework.TestCase
import org.junit.Test

class IdentificationReportingCoordinatorUnitTests {

    private val crashReporter = MockCrashReporter()
    private val coordinator = IdentificationReportingCoordinator(
        crashContextRecorder = CrashContextRecorderImpl(
            crashReporter = crashReporter,
            defaultEndpointUrl = Lazy { Configuration.Region.US.endpointUrl },
            androidId = "android-id-1",
        ),
        errorRecorder = ErrorRecorderImpl(crashReporter, BreadcrumbRecorderImpl(crashReporter)),
        breadcrumbRecorder = BreadcrumbRecorderImpl(crashReporter),
    )

    @Test
    fun givenExpectedFailure_whenFinished_thenLogsBreadcrumbAndSetsKeysWithoutNonFatal() {
        coordinator.onStarted()
        coordinator.onFinished(result = Err(ApiKeyNotFound("event-1", "error description")), customKeysEnabled = true)

        TestCase.assertEquals(
            listOf("Identification: started", "Identification: failed (unknown_error)"),
            crashReporter.logs,
        )
        TestCase.assertEquals("event-1", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_REQUEST_ID])
        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenUnexpectedFailure_whenFinished_thenAlsoReportsNonFatal() {
        coordinator.onFinished(result = Err(ApiKeyNotFound("event-1", "error description")), customKeysEnabled = false)

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.Identification)
    }
}
