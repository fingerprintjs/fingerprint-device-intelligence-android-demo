package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import junit.framework.TestCase
import org.junit.Test

class AnalyticsEventUnitTests {

    @Test
    fun givenScreenView_whenCreated_thenUsesFirebaseScreenViewNameAndParam() {
        val event = AnalyticsEvent.ScreenView("Home")

        TestCase.assertEquals(FirebaseAnalytics.Event.SCREEN_VIEW, event.name)
        TestCase.assertEquals(mapOf(FirebaseAnalytics.Param.SCREEN_NAME to "Home"), event.params)
    }

    @Test
    fun givenIdentificationFailed_whenCreated_thenCarriesOnlyErrorCode() {
        val event = AnalyticsEvent.IdentificationFailed("network_error")

        TestCase.assertEquals("identification_failed", event.name)
        TestCase.assertEquals(mapOf(AnalyticsEvent.PARAM_ERROR_CODE to "network_error"), event.params)
    }

    @Test
    fun givenEventsWithoutValues_whenCreated_thenHaveExpectedNamesAndNoParams() {
        val expectedNames = mapOf(
            AnalyticsEvent.IdentificationRequested to "identification_requested",
            AnalyticsEvent.IdentificationSucceeded to "identification_succeeded",
            AnalyticsEvent.CustomApiKeySet to "custom_api_key_set",
            AnalyticsEvent.SmartSignalsLoaded to "smart_signals_loaded",
        )

        expectedNames.forEach { (event, name) ->
            TestCase.assertEquals(name, name, event.name)
            TestCase.assertTrue(name, event.params.isEmpty())
        }
    }
}
