package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.ApiKeyNotFound
import com.fingerprint.android.Configuration
import com.fingerprint.android.FingerprintResponse
import com.fingerprint.android.NetworkError
import com.fingerprintjs.android.fpjs_pro_demo.BuildConfig
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import dagger.Lazy
import junit.framework.TestCase
import org.junit.Test

class CrashContextRecorderImplUnitTests {

    private val crashReporter = MockCrashReporter()
    private val recorder = CrashContextRecorderImpl(
        crashReporter = crashReporter,
        defaultEndpointUrl = Lazy { Configuration.Region.US.endpointUrl },
        androidId = "android-id-1",
    )

    @Test
    fun givenAnyBuild_whenRecordBuild_thenSetsBuildKeys() {
        recorder.recordBuild()

        TestCase.assertEquals(BuildConfig.BUILD_TYPE, crashReporter.keys[CrashContextRecorderImpl.KEY_BUILD_TYPE])
        TestCase.assertEquals(BuildConfig.ALLOW_MOCKS, crashReporter.keys[CrashContextRecorderImpl.KEY_ALLOW_MOCKS])
        TestCase.assertEquals(
            BuildConfig.SDK_VERSION_NAME,
            crashReporter.keys[CrashContextRecorderImpl.KEY_SDK_VERSION],
        )
    }

    @Test
    fun givenAndroidId_whenRecordDevice_thenSetsAndroidIdKey() {
        recorder.recordDevice()

        TestCase.assertEquals("android-id-1", crashReporter.keys[CrashContextRecorderImpl.KEY_ANDROID_ID])
    }

    @Test
    fun givenCustomKeysDisabled_whenRecordApiKeys_thenReportsDefaultEndpoint() {
        recorder.recordApiKeys(CustomApiKeysState.Default.copy(region = Configuration.Region.EU))

        TestCase.assertEquals(Configuration.Region.US.name, crashReporter.keys[CrashContextRecorderImpl.KEY_REGION])
        TestCase.assertEquals(false, crashReporter.keys[CrashContextRecorderImpl.KEY_USING_CUSTOM_API_KEY])
        TestCase.assertEquals(false, crashReporter.keys[CrashContextRecorderImpl.KEY_USING_CUSTOM_ENDPOINT])
        TestCase.assertEquals(
            Configuration.Region.US.endpointUrl,
            crashReporter.keys[CrashContextRecorderImpl.KEY_ENDPOINT_URL],
        )
    }

    @Test
    fun givenCustomKeysEnabledInEu_whenRecordApiKeys_thenReportsEuEndpoint() {
        recorder.recordApiKeys(enabledEuState)

        TestCase.assertEquals(Configuration.Region.EU.name, crashReporter.keys[CrashContextRecorderImpl.KEY_REGION])
        TestCase.assertEquals(true, crashReporter.keys[CrashContextRecorderImpl.KEY_USING_CUSTOM_API_KEY])
        TestCase.assertEquals(true, crashReporter.keys[CrashContextRecorderImpl.KEY_USING_CUSTOM_ENDPOINT])
        TestCase.assertEquals(
            Configuration.Region.EU.endpointUrl,
            crashReporter.keys[CrashContextRecorderImpl.KEY_ENDPOINT_URL],
        )
    }

    @Test
    fun givenCustomKeysEnabled_whenRecordApiKeys_thenKeyValuesAreNotReported() {
        recorder.recordApiKeys(enabledEuState)

        TestCase.assertFalse(crashReporter.keys.containsValue(enabledEuState.public))
        TestCase.assertFalse(crashReporter.keys.containsValue(enabledEuState.secret))
    }

    @Test
    fun givenSuccessfulIdentification_whenRecordIdentification_thenSetsUserIdAndRequestId() {
        recorder.recordIdentification(Ok(FingerprintResponse(eventId = "event-1", visitorId = "visitor-1")))

        TestCase.assertEquals("visitor-1", crashReporter.recordedUserId)
        TestCase.assertEquals("event-1", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_REQUEST_ID])
        TestCase.assertEquals("", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_ERROR_CODE])
    }

    @Test
    fun givenDefaultEndpointOutsideRegions_whenRecordApiKeys_thenReportsUnknownRegion() {
        val recorderWithCustomDefault = CrashContextRecorderImpl(
            crashReporter = crashReporter,
            defaultEndpointUrl = Lazy { "https://endpoint.example" },
            androidId = "android-id-1",
        )

        recorderWithCustomDefault.recordApiKeys(CustomApiKeysState.Default)

        TestCase.assertEquals("unknown", crashReporter.keys[CrashContextRecorderImpl.KEY_REGION])
        TestCase.assertEquals(false, crashReporter.keys[CrashContextRecorderImpl.KEY_USING_CUSTOM_ENDPOINT])
    }

    @Test
    fun givenNetworkErrorWithoutServerCode_whenRecordIdentification_thenReportsStableCode() {
        recorder.recordIdentification(Err(NetworkError("error description")))

        TestCase.assertNull(crashReporter.recordedUserId)
        TestCase.assertEquals("network_error", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_ERROR_CODE])
        TestCase.assertFalse(crashReporter.keys.containsValue("error description"))
    }

    @Test
    fun givenServerErrorWithoutCode_whenRecordIdentification_thenReportsUnknownErrorAndEventId() {
        recorder.recordIdentification(Err(ApiKeyNotFound("event-2", "error description")))

        TestCase.assertEquals("event-2", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_REQUEST_ID])
        TestCase.assertEquals("unknown_error", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_ERROR_CODE])
        TestCase.assertFalse(crashReporter.keys.containsValue("error description"))
    }

    @Test
    fun givenRecordedIdentification_whenClearIdentification_thenClearsUserIdAndRequestKeys() {
        recorder.recordIdentification(Ok(FingerprintResponse(eventId = "event-1", visitorId = "visitor-1")))
        recorder.recordIdentification(Err(ApiKeyNotFound("event-2", "error description")))

        recorder.clearIdentification()

        TestCase.assertEquals("", crashReporter.recordedUserId)
        TestCase.assertEquals("", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_REQUEST_ID])
        TestCase.assertEquals("", crashReporter.keys[CrashContextRecorderImpl.KEY_LAST_ERROR_CODE])
    }

    private class MockCrashReporter : CrashReporter {
        val keys = mutableMapOf<String, Any>()
        var recordedUserId: String? = null
            private set

        override fun recordException(throwable: Throwable) = Unit

        override fun log(message: String) = Unit

        override fun setKey(key: String, value: String) {
            keys[key] = value
        }

        override fun setKey(key: String, value: Boolean) {
            keys[key] = value
        }

        override fun setUserId(userId: String) {
            recordedUserId = userId
        }
    }

    private companion object {
        val enabledEuState = CustomApiKeysState(
            public = "public-key-value",
            secret = "secret-key-value",
            region = Configuration.Region.EU,
            enabled = true,
        )
    }
}
