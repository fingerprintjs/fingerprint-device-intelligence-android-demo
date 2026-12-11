package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprint.android.Configuration
import com.fingerprint.android.FingerprintResponse
import com.fingerprint.android.NetworkError
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsError
import com.fingerprintjs.android.fpjs_pro_demo.utils.stateMocks
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import dagger.Lazy
import junit.framework.TestCase
import org.junit.Before
import org.junit.Test

class AnalyticsRecorderImplUnitTests {

    private val analyticsReporter = MockAnalyticsReporter()
    private val recorder = createRecorder(analyticsReporter)

    @Before
    fun setUp() {
        recorder.recordApiKeys(CustomApiKeysState.Default)
    }

    @Test
    fun givenDefaultsNotSet_whenEventsRecorded_thenNothingIsReported() {
        val reporter = MockAnalyticsReporter()
        val freshRecorder = createRecorder(reporter)

        freshRecorder.recordScreen("Home")
        freshRecorder.recordIdentificationRequested()

        TestCase.assertTrue(reporter.events.isEmpty())
    }

    @Test
    fun givenEventsBeforeDefaults_whenRecordApiKeys_thenEventsAreReportedInOrderAfterDefaults() {
        val reporter = MockAnalyticsReporter()
        val freshRecorder = createRecorder(reporter)
        freshRecorder.recordScreen("Home")
        freshRecorder.recordIdentificationRequested()

        freshRecorder.recordApiKeys(enabledEuState)
        freshRecorder.recordScreen("Settings")
        freshRecorder.recordApiKeys(CustomApiKeysState.Default)

        TestCase.assertEquals(
            listOf(
                AnalyticsEvent.ScreenView("Home"),
                AnalyticsEvent.IdentificationRequested,
                AnalyticsEvent.ScreenView("Settings"),
            ),
            reporter.events,
        )
        val regionOnFirstEvent = reporter.defaultParamsWhenFirstEventReported?.get(AnalyticsRecorderImpl.PARAM_REGION)
        TestCase.assertEquals(Configuration.Region.EU.name, regionOnFirstEvent)
    }

    @Test
    fun givenScreenName_whenRecordScreen_thenReportsScreenView() {
        recorder.recordScreen("Settings")

        TestCase.assertEquals(listOf(AnalyticsEvent.ScreenView("Settings")), analyticsReporter.events)
    }

    @Test
    fun givenCustomKeysDisabled_whenRecordApiKeys_thenDefaultParamsUseDefaultRegion() {
        recorder.recordApiKeys(CustomApiKeysState.Default.copy(region = Configuration.Region.EU))

        TestCase.assertEquals(
            mapOf(
                AnalyticsRecorderImpl.PARAM_REGION to Configuration.Region.US.name,
                AnalyticsRecorderImpl.PARAM_USING_CUSTOM_API_KEY to "false",
            ),
            analyticsReporter.defaultParams,
        )
    }

    @Test
    fun givenCustomKeysEnabledInEu_whenRecordApiKeys_thenDefaultParamsUseEuRegion() {
        recorder.recordApiKeys(enabledEuState)

        TestCase.assertEquals(
            mapOf(
                AnalyticsRecorderImpl.PARAM_REGION to Configuration.Region.EU.name,
                AnalyticsRecorderImpl.PARAM_USING_CUSTOM_API_KEY to "true",
            ),
            analyticsReporter.defaultParams,
        )
    }

    @Test
    fun givenCustomKeysEnabled_whenRecordApiKeys_thenKeyValuesAreNotReported() {
        recorder.recordApiKeys(enabledEuState)

        TestCase.assertFalse(analyticsReporter.defaultParams.containsValue(enabledEuState.public))
        TestCase.assertFalse(analyticsReporter.defaultParams.containsValue(enabledEuState.secret))
        TestCase.assertFalse(analyticsReporter.defaultParams.containsValue(Configuration.Region.EU.endpointUrl))
    }

    @Test
    fun givenKeysEnabled_whenRecordApiKeysChanged_thenReportsCustomApiKeySet() {
        recorder.recordApiKeysChanged(enabledEuState)

        TestCase.assertEquals(listOf(AnalyticsEvent.CustomApiKeySet), analyticsReporter.events)
    }

    @Test
    fun givenKeysDisabled_whenRecordApiKeysChanged_thenReportsNothing() {
        recorder.recordApiKeysChanged(enabledEuState.copy(enabled = false))

        TestCase.assertTrue(analyticsReporter.events.isEmpty())
    }

    @Test
    fun givenAnyState_whenRecordIdentificationRequested_thenReportsRequested() {
        recorder.recordIdentificationRequested()

        TestCase.assertEquals(listOf(AnalyticsEvent.IdentificationRequested), analyticsReporter.events)
    }

    @Test
    fun givenSuccessfulIdentification_whenRecordIdentification_thenReportsSucceededWithoutIds() {
        recorder.recordIdentification(Ok(FingerprintResponse(eventId = "event-1", visitorId = "visitor-1")))

        TestCase.assertEquals(listOf(AnalyticsEvent.IdentificationSucceeded), analyticsReporter.events)
        TestCase.assertTrue(analyticsReporter.events.single().params.isEmpty())
    }

    @Test
    fun givenFailedIdentification_whenRecordIdentification_thenReportsFailedWithStableCodeOnly() {
        recorder.recordIdentification(Err(NetworkError("error description")))

        TestCase.assertEquals(listOf(AnalyticsEvent.IdentificationFailed("network_error")), analyticsReporter.events)
        TestCase.assertFalse(analyticsReporter.events.single().params.containsValue("error description"))
    }

    @Test
    fun givenSmartSignalsLoaded_whenRecordSmartSignals_thenReportsLoaded() {
        recorder.recordSmartSignals(Ok(stateMocks.smartSignals))

        TestCase.assertEquals(listOf(AnalyticsEvent.SmartSignalsLoaded), analyticsReporter.events)
    }

    @Test
    fun givenSmartSignalsFailed_whenRecordSmartSignals_thenReportsNothing() {
        recorder.recordSmartSignals(Err(SmartSignalsError.Unknown))

        TestCase.assertTrue(analyticsReporter.events.isEmpty())
    }

    private class MockAnalyticsReporter : AnalyticsReporter {
        val events = mutableListOf<AnalyticsEvent>()
        var defaultParams: Map<String, String> = emptyMap()
            private set
        var defaultParamsWhenFirstEventReported: Map<String, String>? = null
            private set

        override fun report(event: AnalyticsEvent) {
            if (events.isEmpty()) {
                defaultParamsWhenFirstEventReported = defaultParams
            }
            events += event
        }

        override fun setDefaultParams(params: Map<String, String>) {
            defaultParams = params
        }
    }

    private companion object {
        fun createRecorder(reporter: AnalyticsReporter) = AnalyticsRecorderImpl(
            analyticsReporter = reporter,
            defaultEndpointUrl = Lazy { Configuration.Region.US.endpointUrl },
        )

        val enabledEuState = CustomApiKeysState(
            public = "public-key-value",
            secret = "secret-key-value",
            region = Configuration.Region.EU,
            enabled = true,
        )
    }
}
