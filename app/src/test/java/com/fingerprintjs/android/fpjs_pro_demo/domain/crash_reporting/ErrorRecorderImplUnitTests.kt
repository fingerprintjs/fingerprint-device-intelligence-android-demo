package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.ApiKeyNotFound
import com.fingerprint.android.ClientTimeout
import com.fingerprint.android.NetworkError
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprint.android.RequestTimeout
import com.fingerprint.android.ResponseCannotBeParsed
import com.fingerprint.android.TooManyRequest
import com.fingerprint.android.WrongRegion
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder.IntentTarget
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder.StorageOperation
import com.fingerprintjs.android.fpjs_pro_demo.storage.StorageKey
import junit.framework.TestCase
import kotlinx.serialization.SerializationException
import org.junit.Test
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class ErrorRecorderImplUnitTests {

    private val crashReporter = MockCrashReporter()
    private val recorder = ErrorRecorderImpl(crashReporter, BreadcrumbRecorderImpl(crashReporter))

    @Test
    fun givenUnexpectedIdentificationError_whenRecorded_thenReportsIdentificationNonFatalWithStableCode() {
        recorder.recordIdentificationFailure(
            error = ResponseCannotBeParsed(REQUEST_ID, SENSITIVE_TEXT),
            customKeysEnabled = false,
        )

        val exception = crashReporter.exceptions.single()
        TestCase.assertTrue(exception is NonFatalError.Identification)
        TestCase.assertEquals("Identification failed: response_cannot_be_parsed", exception.message)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenOfflineTimeoutOrRateLimitError_whenRecorded_thenNoNonFatal() {
        listOf(
            NetworkUnavailableError(),
            ClientTimeout(),
            RequestTimeout(REQUEST_ID, SENSITIVE_TEXT),
            TooManyRequest(REQUEST_ID, SENSITIVE_TEXT),
        ).forEach {
            recorder.recordIdentificationFailure(error = it, customKeysEnabled = false)
        }

        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenCustomKeysMistake_whenCustomKeysEnabled_thenNoNonFatal() {
        recorder.recordIdentificationFailure(
            error = ApiKeyNotFound(REQUEST_ID, SENSITIVE_TEXT),
            customKeysEnabled = true,
        )
        recorder.recordIdentificationFailure(
            error = WrongRegion(REQUEST_ID, SENSITIVE_TEXT),
            customKeysEnabled = true,
        )

        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenCustomKeysMistake_whenBuiltInKeysUsed_thenReportsNonFatal() {
        recorder.recordIdentificationFailure(
            error = ApiKeyNotFound(REQUEST_ID, SENSITIVE_TEXT),
            customKeysEnabled = false,
        )

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.Identification)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenSdkNetworkError_whenRecorded_thenReportsIdentificationNonFatal() {
        recorder.recordIdentificationFailure(error = NetworkError(), customKeysEnabled = false)

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.Identification)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenOfflineOrTimeoutException_whenNetworkFailureRecorded_thenNoNonFatal() {
        listOf(
            UnknownHostException(SENSITIVE_TEXT),
            ConnectException(SENSITIVE_TEXT),
            NoRouteToHostException(SENSITIVE_TEXT),
            SocketTimeoutException(SENSITIVE_TEXT),
            InterruptedIOException("timeout"),
        ).forEach { recorder.recordNetworkFailure(it) }

        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenOtherIoException_whenNetworkFailureRecorded_thenReportsNetworkNonFatalWithTypeOnly() {
        recorder.recordNetworkFailure(SSLHandshakeException(SENSITIVE_TEXT))

        val exception = crashReporter.exceptions.single()
        TestCase.assertTrue(exception is NonFatalError.Network)
        TestCase.assertEquals("Smart Signals request failed: SSLHandshakeException", exception.message)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenLibraryException_whenNetworkFailureRecorded_thenReportsNearestPlatformType() {
        recorder.recordNetworkFailure(SerializationException(SENSITIVE_TEXT))

        TestCase.assertEquals(
            "Smart Signals request failed: IllegalArgumentException",
            crashReporter.exceptions.single().message,
        )
    }

    @Test
    fun givenUnknownException_whenNetworkFailureRecorded_thenReportsNetworkNonFatalWithTypeOnly() {
        recorder.recordNetworkFailure(IllegalStateException(SENSITIVE_TEXT))

        val exception = crashReporter.exceptions.single()
        TestCase.assertTrue(exception is NonFatalError.Network)
        TestCase.assertEquals("Smart Signals request failed: IllegalStateException", exception.message)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenServerError_whenHttpFailureRecorded_thenReportsNetworkNonFatal() {
        recorder.recordHttpFailure(statusCode = 503, customKeysEnabled = true)

        TestCase.assertEquals("Smart Signals request failed: http_503", crashReporter.exceptions.single().message)
    }

    @Test
    fun givenClientError_whenCustomKeysEnabled_thenNoNonFatal() {
        recorder.recordHttpFailure(statusCode = 403, customKeysEnabled = true)

        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenClientError_whenBuiltInKeysUsed_thenReportsNetworkNonFatal() {
        recorder.recordHttpFailure(statusCode = 403, customKeysEnabled = false)

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.Network)
    }

    @Test
    fun givenRateLimitResponse_whenBuiltInKeysUsed_thenNoNonFatal() {
        recorder.recordHttpFailure(statusCode = 429, customKeysEnabled = false)

        TestCase.assertTrue(crashReporter.exceptions.isEmpty())
    }

    @Test
    fun givenParseFailure_whenRecorded_thenReportsSmartSignalsParseNonFatal() {
        recorder.recordSmartSignalsParseFailure()

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.SmartSignalsParse)
    }

    @Test
    fun givenStorageFailure_whenRecorded_thenReportsOperationKeyNameAndTypeOnly() {
        recorder.recordStorageFailure(
            operation = StorageOperation.Read,
            key = StorageKey.CustomSecretApiKey,
            throwable = IllegalArgumentException(SENSITIVE_TEXT),
        )

        val exception = crashReporter.exceptions.single()
        TestCase.assertTrue(exception is NonFatalError.Storage)
        TestCase.assertEquals(
            "Storage read failed for CustomSecretApiKey: IllegalArgumentException",
            exception.message,
        )
        assertNothingSensitiveReported()
    }

    @Test
    fun givenSameStorageFailureTwice_whenRecorded_thenReportsOnce() {
        repeat(2) {
            recorder.recordStorageFailure(
                operation = StorageOperation.Write,
                key = StorageKey.FingerprintSuccessCount,
                throwable = IllegalStateException(),
            )
        }
        recorder.recordStorageFailure(
            operation = StorageOperation.Read,
            key = StorageKey.FingerprintSuccessCount,
            throwable = IllegalStateException(),
        )

        TestCase.assertEquals(2, crashReporter.exceptions.size)
    }

    @Test
    fun givenUncaughtCoroutineException_whenRecorded_thenAttachesCoroutineKeyToThatEventOnly() {
        val throwable = IllegalStateException()

        recorder.recordUncaughtCoroutineException(coroutineName = null, throwable = throwable)

        TestCase.assertSame(throwable, crashReporter.exceptions.single())
        TestCase.assertEquals(
            mapOf(ErrorRecorderImpl.KEY_COROUTINE to "app_scope"),
            crashReporter.exceptionKeys[throwable],
        )
        TestCase.assertFalse(crashReporter.keys.containsKey(ErrorRecorderImpl.KEY_COROUTINE))
    }

    @Test
    fun givenNamedCoroutine_whenUncaughtExceptionRecorded_thenUsesCoroutineName() {
        val throwable = IllegalStateException()

        recorder.recordUncaughtCoroutineException(coroutineName = "loader", throwable = throwable)

        TestCase.assertEquals(
            mapOf(ErrorRecorderImpl.KEY_COROUTINE to "loader"),
            crashReporter.exceptionKeys[throwable],
        )
    }

    @Test
    fun givenSerializerFailureWithoutKey_whenRecorded_thenReportsNoKey() {
        recorder.recordStorageFailure(
            operation = StorageOperation.Deserialize,
            key = null,
            throwable = IllegalArgumentException(SENSITIVE_TEXT),
        )

        TestCase.assertEquals(
            "Storage deserialize failed for no key: IllegalArgumentException",
            crashReporter.exceptions.single().message,
        )
    }

    @Test
    fun givenInvalidRegion_whenRecorded_thenReportsInvalidRegionNonFatal() {
        recorder.recordInvalidRegion()

        TestCase.assertTrue(crashReporter.exceptions.single() is NonFatalError.InvalidRegion)
    }

    @Test
    fun givenUnexpectedIntentFailure_whenRecorded_thenReportsIntentNonFatalWithTypeOnly() {
        recorder.recordIntentFailure(IntentTarget.PlayStore, SecurityException(SENSITIVE_TEXT))

        val exception = crashReporter.exceptions.single()
        TestCase.assertTrue(exception is NonFatalError.Intent)
        TestCase.assertEquals("Opening playstore failed: SecurityException", exception.message)
        assertNothingSensitiveReported()
    }

    @Test
    fun givenDifferentCategories_whenRecorded_thenEachHasItsOwnType() {
        recorder.recordIdentificationFailure(ResponseCannotBeParsed(REQUEST_ID, SENSITIVE_TEXT), false)
        recorder.recordNetworkFailure(IllegalStateException())
        recorder.recordSmartSignalsParseFailure()

        val types = crashReporter.exceptions.map { it::class }.toSet()
        TestCase.assertEquals(3, types.size)
    }

    private fun assertNothingSensitiveReported() {
        crashReporter.exceptions.forEach {
            TestCase.assertNull(it.cause)
            TestCase.assertFalse(it.message.orEmpty().contains(SENSITIVE_TEXT))
            TestCase.assertFalse(it.message.orEmpty().contains(REQUEST_ID))
        }
        crashReporter.logs.forEach {
            TestCase.assertFalse(it.contains(SENSITIVE_TEXT))
            TestCase.assertFalse(it.contains(REQUEST_ID))
        }
    }

    private companion object {
        const val REQUEST_ID = "request-id-value"
        const val SENSITIVE_TEXT = "https://api.example/secret-key-value"
    }
}
