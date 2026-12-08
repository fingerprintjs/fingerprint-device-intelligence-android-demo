package com.fingerprintjs.android.fpjs_pro_demo.ui.screens.home.viewmodel

import com.fingerprintjs.android.fpjs_pro_demo.constants.StringConstants
import com.fingerprintjs.android.fpjs_pro_demo.di.components.common.CommonComponentStorage
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsError
import com.fingerprintjs.android.fpjs_pro_demo.utils.stateMocks
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import junit.framework.TestCase
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException

class HomeScreenUiStateCreatorSmartSignalsUnitTests {
    private val creator = CommonComponentStorage.commonComponent.homeScreenUiStateCreator()

    @Test
    fun givenSmartSignalsApiError_whenCreate_thenIdentificationShownAndSmartSignalRowsShowErrorLabel() {
        mapOf(
            SmartSignalsError.TokenNotFound to StringConstants.INVALID_SECRET_KEY,
            SmartSignalsError.RequestNotFound to StringConstants.SECRET_KEY_MISMATCH,
            SmartSignalsError.WrongRegion to StringConstants.WRONG_REGION,
            SmartSignalsError.SubscriptionNotActive to StringConstants.SUBSCRIPTION_INACTIVE,
            SmartSignalsError.FeatureNotEnabled to StringConstants.NOT_ENABLED,
            SmartSignalsError.TokenRequired to StringConstants.NOT_AVAILABLE,
            SmartSignalsError.UnknownApiError to StringConstants.NOT_AVAILABLE,
        ).forEach { (error, expectedValue) ->
            assertIdentificationShownWithSmartSignalsValue(error = error, expectedValue = expectedValue)
        }
    }

    @Test
    fun givenSmartSignalsTimeout_whenCreate_thenIdentificationShownAndSmartSignalRowsShowTimedOut() {
        assertIdentificationShownWithSmartSignalsValue(
            error = SmartSignalsError.Timeout,
            expectedValue = StringConstants.TIMED_OUT,
        )
    }

    @Test
    fun givenSmartSignalsConnectionFailure_whenCreate_thenIdentificationShownAndSmartSignalRowsShowNetworkError() {
        listOf(UnknownHostException(), IOException()).forEach { cause ->
            assertIdentificationShownWithSmartSignalsValue(
                error = SmartSignalsError.NetworkError(cause = cause),
                expectedValue = StringConstants.NETWORK_ERROR,
            )
        }
    }

    @Test
    fun givenSmartSignalsMalformedOrUnknownError_whenCreate_thenIdentificationShownAndRowsShowNotAvailable() {
        listOf(
            SmartSignalsError.ParseError,
            SmartSignalsError.Unknown,
            SmartSignalsError.EndpointInfoNotSetInApp,
            SmartSignalsError.BasicAuthCredentialsNotSetInApp,
        ).forEach { error ->
            assertIdentificationShownWithSmartSignalsValue(error = error, expectedValue = StringConstants.NOT_AVAILABLE)
        }
    }

    @Test
    fun givenSmartSignalsLoading_whenCreate_thenIdentificationShownAndSmartSignalsLoading() {
        val content = create(smartSignalsData = SmartSignalsData.Loading)

        TestCase.assertTrue(content is HomeScreenUiState.Content.LoadingOrSuccess)
        content as HomeScreenUiState.Content.LoadingOrSuccess
        TestCase.assertTrue(content.isSmartSignalsLoading)
        TestCase.assertEquals(stateMocks.fingerprintJSResponse.visitorId, content.visitorId)
        TestCase.assertEquals(
            content.prettifiedProps.filter { it.isSmartSignal || it.name in SMART_SIGNAL_IDENTIFICATION_ROWS },
            content.prettifiedProps.filter { it.isLoadedWithSmartSignals },
        )
    }

    @Test
    fun givenSmartSignalsSuccess_whenCreate_thenSmartSignalRowsShowSignalValues() {
        val content = create(smartSignalsData = SmartSignalsData.Data(Ok(stateMocks.smartSignals)))

        TestCase.assertTrue(content is HomeScreenUiState.Content.LoadingOrSuccess)
        val properties = (content as HomeScreenUiState.Content.LoadingOrSuccess).prettifiedProps.associateBy { it.name }
        TestCase.assertEquals(StringConstants.NOT_DETECTED, properties.getValue(StringConstants.EMULATOR).value)
        TestCase.assertFalse(properties.getValue(StringConstants.EMULATOR).isValueFaded)
        TestCase.assertEquals("13.0.0", properties.getValue(StringConstants.OS_VERSION).value)
        TestCase.assertFalse(properties.getValue(StringConstants.OS_VERSION).isValueFaded)
    }

    @Test
    fun givenSmartSignalsKeyError_whenCreate_thenApiKeysPromptShownWithDescription() {
        mapOf(
            SmartSignalsError.TokenNotFound to StringConstants.INVALID_SECRET_KEY_DESCRIPTION,
            SmartSignalsError.RequestNotFound to StringConstants.SECRET_KEY_MISMATCH_DESCRIPTION,
            SmartSignalsError.WrongRegion to StringConstants.WRONG_REGION_DESCRIPTION,
        ).forEach { (error, expectedDescription) ->
            val content = create(smartSignalsData = SmartSignalsData.Data(Err(error)))
                as HomeScreenUiState.Content.LoadingOrSuccess

            TestCase.assertEquals("$error", expectedDescription, content.apiKeysPromptDescription)
        }
    }

    @Test
    fun givenSmartSignalsKeyError_whenGoToApiKeysClicked_thenApiKeysSettingsOpened() {
        var isApiKeysSettingsOpened = false
        val content = create(
            smartSignalsData = SmartSignalsData.Data(Err(SmartSignalsError.TokenNotFound)),
            onGotoApiKeysSettings = { isApiKeysSettingsOpened = true },
        ) as HomeScreenUiState.Content.LoadingOrSuccess

        content.onGotoApiKeysSettings()

        TestCase.assertTrue(isApiKeysSettingsOpened)
    }

    @Test
    fun givenSmartSignalsNotFixableInApiKeys_whenCreate_thenApiKeysPromptHidden() {
        listOf(
            SmartSignalsData.Loading,
            SmartSignalsData.Data(Ok(stateMocks.smartSignals)),
            SmartSignalsData.Data(Err(SmartSignalsError.SubscriptionNotActive)),
            SmartSignalsData.Data(Err(SmartSignalsError.FeatureNotEnabled)),
            SmartSignalsData.Data(Err(SmartSignalsError.Timeout)),
            SmartSignalsData.Data(Err(SmartSignalsError.NetworkError(cause = IOException()))),
            SmartSignalsData.Data(Err(SmartSignalsError.TokenRequired)),
            SmartSignalsData.Data(Err(SmartSignalsError.UnknownApiError)),
            SmartSignalsData.Data(Err(SmartSignalsError.ParseError)),
            SmartSignalsData.Data(Err(SmartSignalsError.Unknown)),
            SmartSignalsData.Data(Err(SmartSignalsError.EndpointInfoNotSetInApp)),
            SmartSignalsData.Data(Err(SmartSignalsError.BasicAuthCredentialsNotSetInApp)),
        ).forEach { smartSignalsData ->
            val content = create(smartSignalsData = smartSignalsData) as HomeScreenUiState.Content.LoadingOrSuccess

            TestCase.assertNull("$smartSignalsData", content.apiKeysPromptDescription)
        }
    }

    @Test
    fun givenIdentificationError_whenCreate_thenFullScreenErrorShown() {
        val content = create(
            smartSignalsData = SmartSignalsData.Loading,
            fingerprintSdkResponse = Err(stateMocks.fingerprintJSOtherError),
        )

        TestCase.assertTrue(content is HomeScreenUiState.Content.Error.Unknown)
    }

    private fun assertIdentificationShownWithSmartSignalsValue(error: SmartSignalsError, expectedValue: String) {
        val content = create(smartSignalsData = SmartSignalsData.Data(Err(error)))

        TestCase.assertTrue("$error", content is HomeScreenUiState.Content.LoadingOrSuccess)
        content as HomeScreenUiState.Content.LoadingOrSuccess
        TestCase.assertFalse("$error", content.isSmartSignalsLoading)
        TestCase.assertEquals("$error", stateMocks.fingerprintJSResponse.visitorId, content.visitorId)

        val properties = content.prettifiedProps
        TestCase.assertEquals(
            "$error",
            stateMocks.fingerprintJSResponse.eventId,
            properties.single { it.name == StringConstants.EVENT_ID }.value,
        )
        TestCase.assertEquals(
            "$error",
            stateMocks.fingerprintJSResponse.visitorId,
            properties.single { it.name == StringConstants.VISITOR_ID }.value,
        )

        val smartSignalRows = properties.filter { it.isSmartSignal || it.name in SMART_SIGNAL_IDENTIFICATION_ROWS }
        TestCase.assertEquals(
            "$error",
            SMART_SIGNAL_IDENTIFICATION_ROWS.size,
            smartSignalRows.count { !it.isSmartSignal },
        )
        TestCase.assertTrue("$error", smartSignalRows.any { it.isSmartSignal })
        smartSignalRows.forEach {
            TestCase.assertEquals("$error / ${it.name}", expectedValue, it.value)
            TestCase.assertTrue("$error / ${it.name}", it.isValueFaded)
        }
    }

    private fun create(
        smartSignalsData: SmartSignalsData,
        fingerprintSdkResponse: FingerprintJSProResult = Ok(stateMocks.fingerprintJSResponse),
        onGotoApiKeysSettings: () -> Unit = {},
    ): HomeScreenUiState.Content = with(creator) {
        HomeScreenUiState.Content.create(
            fingerprintSdkResponse = fingerprintSdkResponse,
            smartSignalsData = smartSignalsData,
            isLoading = false,
            onGotoApiKeysSettings = onGotoApiKeysSettings,
        )
    }

    companion object {
        private val SMART_SIGNAL_IDENTIFICATION_ROWS = setOf(
            StringConstants.VISITOR_FOUND,
            StringConstants.DEVICE,
            StringConstants.OS_VERSION,
            StringConstants.CONFIDENCE,
            StringConstants.IP_ADDRESS,
            StringConstants.FIRST_SEEN_AT,
            StringConstants.LAST_SEEN_AT,
        )
    }
}
