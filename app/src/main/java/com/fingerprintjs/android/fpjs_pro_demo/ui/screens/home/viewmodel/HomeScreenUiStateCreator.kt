package com.fingerprintjs.android.fpjs_pro_demo.ui.screens.home.viewmodel

import androidx.annotation.VisibleForTesting
import com.fingerprint.android.ApiKeyNotFound
import com.fingerprint.android.ApiKeyRequired
import com.fingerprint.android.ClientTimeout
import com.fingerprint.android.EnvironmentRestricted
import com.fingerprint.android.Failed
import com.fingerprint.android.FeatureNotEnabled
import com.fingerprint.android.FingerprintResponse
import com.fingerprint.android.InstallationMethodRestricted
import com.fingerprint.android.InvalidProxyIntegrationHeaders
import com.fingerprint.android.InvalidProxyIntegrationSecret
import com.fingerprint.android.MissingModule
import com.fingerprint.android.NetworkError
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprint.android.PayloadTooLarge
import com.fingerprint.android.ProxyIntegrationSecretEnvironmentMismatch
import com.fingerprint.android.RequestCannotBeParsed
import com.fingerprint.android.RequestNotFound
import com.fingerprint.android.RequestTimeout
import com.fingerprint.android.ResponseCannotBeParsed
import com.fingerprint.android.RulesetNotFound
import com.fingerprint.android.SecretApiKeyNotFound
import com.fingerprint.android.SecretApiKeyRequired
import com.fingerprint.android.ServiceUnavailable
import com.fingerprint.android.StateNotReady
import com.fingerprint.android.SubscriptionNotActive
import com.fingerprint.android.SubscriptionNotFound
import com.fingerprint.android.SubscriptionRestricted
import com.fingerprint.android.TooManyRequest
import com.fingerprint.android.UnknownError
import com.fingerprint.android.VisitorNotFound
import com.fingerprint.android.WrongRegion
import com.fingerprintjs.android.fpjs_pro_demo.constants.StringConstants
import com.fingerprintjs.android.fpjs_pro_demo.constants.URLs
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignal
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalInfo
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignals
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsError
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsResponse
import com.fingerprintjs.android.fpjs_pro_demo.ui.screens.home.views.event_details_view.tabs.PrettifiedProperty
import com.fingerprintjs.android.fpjs_pro_demo.utils.detectionStatusString
import com.fingerprintjs.android.fpjs_pro_demo.utils.epochMillisToIsoString
import com.fingerprintjs.android.fpjs_pro_demo.utils.getDeviceString
import com.fingerprintjs.android.fpjs_pro_demo.utils.getProximityDetails
import com.fingerprintjs.android.fpjs_pro_demo.utils.getRelativeTimeString
import com.fingerprintjs.android.fpjs_pro_demo.utils.getVpnNoteString
import com.fingerprintjs.android.fpjs_pro_demo.utils.getVpnStatusString
import com.fingerprintjs.android.fpjs_pro_demo.utils.toJsonMap
import com.fingerprintjs.android.fpjs_pro_demo.utils.toJsonObject
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import com.github.michaelbull.result.getOrElse
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.round

@Singleton
class HomeScreenUiStateCreator @Inject constructor(
    private val json: Json,
) {
    @Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod")
    fun HomeScreenUiState.Content.Companion.create(
        fingerprintSdkResponse: FingerprintJSProResult,
        smartSignalsData: SmartSignalsData,
        isLoading: Boolean,
        isAnyLocationPermissionGranted: Boolean = false,
        onSmartSignalDocClicked: (url: String) -> Unit = {},
        onHideSignupPrompt: () -> Unit = {},
        onPutToClipboard: (String) -> Unit = {},
        onSignupPromptClicked: () -> Unit = {},
        onReload: () -> Unit = {},
        onSupportClicked: () -> Unit = {},
        onGotoApiKeysSettings: () -> Unit = {},
    ): HomeScreenUiState.Content {
        val isSmartSignalsLoading = smartSignalsData is SmartSignalsData.Loading

        val unknownError = HomeScreenUiState.Content.Error.Unknown(
            onSupportClicked = onSupportClicked,
            onReload = onReload
        )
        val networkError = HomeScreenUiState.Content.Error.Network(onReload = onReload)

        val fingerprintSuccessResult = fingerprintSdkResponse
            .getOrElse { error ->
                return when (error) {
                    is NetworkError -> networkError
                    is TooManyRequest -> HomeScreenUiState.Content.Error.TooManyRequests(onReload = onReload)
                    is ApiKeyNotFound -> HomeScreenUiState.Content.Error.PublicApiKeyInvalid(
                        onGotoApiKeysSettings = onGotoApiKeysSettings
                    )

                    is ApiKeyRequired -> unknownError
                    is ClientTimeout -> networkError
                    is EnvironmentRestricted -> unknownError
                    is Failed -> unknownError
                    is FeatureNotEnabled -> unknownError
                    is InstallationMethodRestricted -> unknownError
                    is InvalidProxyIntegrationHeaders,
                    is InvalidProxyIntegrationSecret,
                    is ProxyIntegrationSecretEnvironmentMismatch -> HomeScreenUiState.Content.Error.Generic(
                        error = error,
                        onReload = onReload,
                    )
                    is MissingModule -> unknownError
                    is NetworkUnavailableError -> networkError
                    is PayloadTooLarge -> unknownError
                    is RequestCannotBeParsed -> unknownError
                    is RequestNotFound -> unknownError
                    is RequestTimeout -> unknownError
                    is ResponseCannotBeParsed -> unknownError
                    is RulesetNotFound -> unknownError
                    is SecretApiKeyNotFound -> unknownError
                    is SecretApiKeyRequired -> unknownError
                    is ServiceUnavailable -> unknownError
                    is StateNotReady -> unknownError
                    is SubscriptionNotActive -> HomeScreenUiState.Content.Error.SubscriptionNotActive(
                        onGotoApiKeysSettings = onGotoApiKeysSettings
                    )

                    is SubscriptionNotFound -> unknownError
                    is SubscriptionRestricted -> unknownError
                    is UnknownError -> unknownError
                    is VisitorNotFound -> unknownError
                    is WrongRegion -> HomeScreenUiState.Content.Error.WrongRegion(
                        onGotoApiKeysSettings = onGotoApiKeysSettings
                    )
                }
            }

        return HomeScreenUiState.Content.LoadingOrSuccess.create(
            fingerprintJSProResponse = fingerprintSuccessResult,
            smartSignalsResponse = (smartSignalsData as? SmartSignalsData.Data)?.smartSignalsResponse,
            isLoading = isLoading,
            isSmartSignalsLoading = isSmartSignalsLoading,
            isAnyLocationPermissionGranted = isAnyLocationPermissionGranted,
            onHideSignupPrompt = onHideSignupPrompt,
            onPutToClipboard = onPutToClipboard,
            onSmartSignalDocClicked = onSmartSignalDocClicked,
            onSignupPromptClicked = onSignupPromptClicked,
            onGotoApiKeysSettings = onGotoApiKeysSettings,
        )
    }

    @Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod")
    fun HomeScreenUiState.Content.LoadingOrSuccess.Companion.create(
        fingerprintJSProResponse: FingerprintResponse,
        smartSignalsResponse: SmartSignalsResponse?, // null indicates that smart signals are not loaded yet
        isLoading: Boolean,
        isSmartSignalsLoading: Boolean,
        isAnyLocationPermissionGranted: Boolean = false,
        onSmartSignalDocClicked: (url: String) -> Unit = {},
        onHideSignupPrompt: () -> Unit = {},
        onPutToClipboard: (String) -> Unit = {},
        onSignupPromptClicked: () -> Unit = {},
        onGotoApiKeysSettings: () -> Unit = {},
    ): HomeScreenUiState.Content.LoadingOrSuccess {
        val smartSignals = smartSignalsResponse?.get()
        val smartSignalsUnavailableValue =
            smartSignalsResponse?.getError()?.toPropertyValue() ?: StringConstants.NOT_AVAILABLE

        // Checking the values from FingerprintResponse for unavailability
        // is very inconvenient now. It will be improved in the future releases of the SDK.
        fun String.dropEssentiallyEmpty(): String? = takeIf {
            it.isNotEmpty() &&
                it != StringConstants.N_A_ESCAPED &&
                !it.contentEquals(StringConstants.NULL_STRING, ignoreCase = true)
        }

        val eventId = fingerprintJSProResponse.eventId.dropEssentiallyEmpty()
        val visitorId = fingerprintJSProResponse.visitorId

        fun <T : SmartSignal> smartSignalProperty(
            from: SmartSignals.() -> SmartSignalInfo<T>,
            name: String,
            docUrl: String,
            value: T.() -> String,
            note: (T.() -> String?)? = null,
            smartSignalLinkText: String = StringConstants.SMART_SIGNAL,
        ): PrettifiedProperty {
            val smartSignalsInfo = smartSignals?.let(from)
            return PrettifiedProperty(
                name = name,
                value = when (smartSignalsInfo) {
                    null -> smartSignalsUnavailableValue
                    is SmartSignalInfo.Success -> smartSignalsInfo.typedData.value()
                    is SmartSignalInfo.Error -> StringConstants.NOT_AVAILABLE
                    is SmartSignalInfo.ParseError -> StringConstants.NOT_AVAILABLE
                    is SmartSignalInfo.Disabled -> StringConstants.SIGNAL_DISABLED
                },
                isValueFaded = smartSignalsInfo !is SmartSignalInfo.Success,
                isValueItalic = smartSignalsInfo is SmartSignalInfo.Disabled,
                isSmartSignal = true,
                onSmartSignalClick = { onSmartSignalDocClicked(docUrl) },
                note = (smartSignalsInfo as? SmartSignalInfo.Success)?.typedData?.let {
                    note?.invoke(
                        it
                    )
                },
                smartSignalLinkText = smartSignalLinkText,
            )
        }

        fun identificationProperty(
            name: String,
            value: String?,
            isLoadedWithSmartSignals: Boolean = false,
        ): PrettifiedProperty {
            val unavailableValue =
                if (isLoadedWithSmartSignals) smartSignalsUnavailableValue else StringConstants.NOT_AVAILABLE
            return PrettifiedProperty(
                name = name,
                value = value ?: unavailableValue,
                isValueFaded = value == null,
                isLoadedWithSmartSignals = isLoadedWithSmartSignals,
            )
        }

        fun <T : SmartSignal> identificationPropertyFromSignal(
            from: SmartSignals.() -> SmartSignalInfo<T>,
            name: String,
            value: T.() -> String?,
        ): PrettifiedProperty {
            val extracted = (smartSignals?.let(from) as? SmartSignalInfo.Success)?.typedData?.value()
            return identificationProperty(name = name, value = extracted, isLoadedWithSmartSignals = true)
        }

        return HomeScreenUiState.Content.LoadingOrSuccess(
            visitorId = fingerprintJSProResponse.visitorId,
            rawJson = runCatching {
                createRawJson(fingerprintJSProResponse, smartSignals)
            }.getOrNull(),
            isLoading = isLoading,
            isSmartSignalsLoading = isSmartSignalsLoading,
            isSignupPromptShown = false,
            apiKeysPromptDescription = smartSignalsResponse?.getError()?.toApiKeysPromptDescription(),
            prettifiedProps = listOfNotNull(
                identificationProperty(
                    name = StringConstants.EVENT_ID,
                    value = eventId
                ),
                identificationProperty(
                    name = StringConstants.VISITOR_ID,
                    value = visitorId
                ),
                identificationProperty(
                    name = StringConstants.SUSPECT_SCORE,
                    value = fingerprintJSProResponse.suspectScore?.toString()
                ),
                identificationPropertyFromSignal(
                    from = { identificationInfo },
                    name = StringConstants.VISITOR_FOUND,
                    value = { if (visitorFound) StringConstants.YES else StringConstants.NO },
                ),
                identificationPropertyFromSignal(
                    from = { deviceDetails },
                    name = StringConstants.DEVICE,
                    value = { getDeviceString() },
                ),
                identificationPropertyFromSignal(
                    from = { deviceDetails },
                    name = StringConstants.OS_VERSION,
                    value = { osVersion },
                ),
                identificationPropertyFromSignal(
                    from = { identificationInfo },
                    name = StringConstants.CONFIDENCE,
                    value = { "${round(confidenceScore * 100).toInt()}${StringConstants.PERCENTAGE}" },
                ),
                identificationPropertyFromSignal(
                    from = { ipInfo },
                    name = StringConstants.IP_ADDRESS,
                    value = { v4.address },
                ),
                identificationPropertyFromSignal(
                    from = { identificationInfo },
                    name = StringConstants.FIRST_SEEN_AT,
                    value = { getRelativeTimeString(epochMillisToIsoString(firstSeenAt), firstSeenAt) },
                ),
                identificationPropertyFromSignal(
                    from = { identificationInfo },
                    name = StringConstants.LAST_SEEN_AT,
                    value = { getRelativeTimeString(epochMillisToIsoString(lastSeenAt), lastSeenAt) },
                ),

                smartSignalProperty(
                    from = { activeCall },
                    name = StringConstants.ACTIVE_CALL,
                    docUrl = URLs.SmartSignalsOverview.activeCall,
                    value = { result.detectionStatusString() }
                ),
                smartSignalProperty(
                    from = { clonedApp },
                    name = StringConstants.CLONED_APP,
                    docUrl = URLs.SmartSignalsOverview.clonedApp,
                    value = {
                        result.detectionStatusString()
                    },
                ),
                smartSignalProperty(
                    from = { compromisedDeviceIntegrity },
                    name = StringConstants.COMPROMISED_DEVICE_INTEGRITY,
                    docUrl = URLs.SmartSignalsOverview.compromisedDeviceIntegrity,
                    value = { result.detectionStatusString() }
                ),
                smartSignalProperty(
                    from = { developerTools },
                    name = StringConstants.DEVELOPER_TOOLS,
                    docUrl = URLs.SmartSignalsOverview.developerTools,
                    value = { result.detectionStatusString() }
                ),
                smartSignalProperty(
                    from = { emulator },
                    name = StringConstants.EMULATOR,
                    docUrl = URLs.SmartSignalsOverview.emulator,
                    value = {
                        result.detectionStatusString()
                    },
                ),
                smartSignalProperty(
                    from = { factoryReset },
                    name = StringConstants.FACTORY_RESET,
                    docUrl = URLs.SmartSignalsOverview.factoryReset,
                    value = {
                        getRelativeTimeString(time, timestamp)
                    },
                ),
                smartSignalProperty(
                    from = { frida },
                    name = StringConstants.FRIDA,
                    docUrl = URLs.SmartSignalsOverview.frida,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { locationSpoofing },
                    name = StringConstants.GEOLOCATION_SPOOFING,
                    docUrl = URLs.SmartSignalsOverview.locationSpoofing,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { highActivity },
                    name = StringConstants.HIGH_ACTIVITY,
                    docUrl = URLs.SmartSignalsOverview.highActivity,
                    value = {
                        if (result && dailyRequests != null) {
                            "${StringConstants.DETECTED}. $dailyRequests ${StringConstants.PER_DAY}"
                        } else {
                            result.detectionStatusString()
                        }
                    }
                ),
                smartSignalProperty(
                    from = { ipBlocklist },
                    name = StringConstants.IP_BLOCKLIST_MATCH,
                    docUrl = URLs.SmartSignalsOverview.ipBlocklist,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { ipInfo },
                    name = StringConstants.IP_LOCATION,
                    docUrl = URLs.SmartSignalsOverview.ipNetworkProvider,
                    value = {
                        "${v4.geolocation.city.name}, ${v4.geolocation.country.name}"
                    }
                ),
                smartSignalProperty(
                    from = { ipInfo },
                    name = StringConstants.IP_NETWORK_PROVIDER,
                    docUrl = URLs.SmartSignalsOverview.ipNetworkProvider,
                    value = {
                        "${v4.asn.name} - ${v4.asn.asn}"
                    }
                ),
                smartSignalProperty(
                    from = { mitm },
                    name = StringConstants.MITM_ATTACK,
                    docUrl = URLs.SmartSignalsOverview.mitm,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { proximity },
                    name = StringConstants.PROXIMITY,
                    docUrl = URLs.SmartSignalsOverview.proximityDetection,
                    value = { getProximityDetails(isAnyLocationPermissionGranted) },
                    smartSignalLinkText = StringConstants.MORE_INFO,
                ),
                smartSignalProperty(
                    from = { proxy },
                    name = StringConstants.PROXY,
                    docUrl = URLs.SmartSignalsOverview.proxy,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { root },
                    name = StringConstants.ROOTED_DEVICE,
                    docUrl = URLs.SmartSignalsOverview.root,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { tampering },
                    name = StringConstants.TAMPERED_REQUEST,
                    docUrl = URLs.SmartSignalsOverview.tampering,
                    value = {
                        result.detectionStatusString()
                    }
                ),
                smartSignalProperty(
                    from = { vpn },
                    name = StringConstants.VPN,
                    docUrl = URLs.SmartSignalsOverview.vpn,
                    value = { getVpnStatusString() },
                    note = { getVpnNoteString() },
                ),
            )
                .map {
                    it.copy(
                        onLongClick = { onPutToClipboard(it.value) },
                        onLongClickEnabled = !isLoading,
                    )
                },
            onSignupPromptClicked = onSignupPromptClicked,
            onHideSignupPromptClicked = onHideSignupPrompt,
            onGotoApiKeysSettings = onGotoApiKeysSettings,
        )
    }

    @VisibleForTesting
    fun createRawJson(
        fingerprintJSProResponse: FingerprintResponse,
        smartSignals: SmartSignals?,
    ): String {
        val identificationMap = buildMap<String, Any?> {
            putAll(fingerprintJSProResponse.toJsonMap())
            if (smartSignals != null) {
                (smartSignals.identificationInfo as? SmartSignalInfo.Success)?.typedData?.let {
                    put("visitorFound", it.visitorFound)
                    put("confidenceScore", it.confidenceScore)
                    epochMillisToIsoString(it.firstSeenAt)?.let { v -> put("firstSeenAt", v) }
                    epochMillisToIsoString(it.lastSeenAt)?.let { v -> put("lastSeenAt", v) }
                }
                (smartSignals.ipInfo as? SmartSignalInfo.Success)?.typedData?.let {
                    put("ipAddress", it.v4.address)
                }
            }
        }
        val map = buildMap {
            this[StringConstants.IDENTIFICATION] = identificationMap
            if (smartSignals != null) {
                this[StringConstants.SMART_SIGNALS] = buildMap {
                    listOfNotNull(
                        smartSignals.activeCall,
                        smartSignals.clonedApp,
                        smartSignals.compromisedDeviceIntegrity,
                        smartSignals.developerTools,
                        smartSignals.deviceDetails,
                        smartSignals.emulator,
                        smartSignals.factoryReset,
                        smartSignals.frida,
                        smartSignals.locationSpoofing,
                        smartSignals.highActivity,
                        smartSignals.ipBlocklist,
                        smartSignals.ipInfo,
                        smartSignals.mitm,
                        smartSignals.proximity,
                        smartSignals.proxy,
                        smartSignals.root,
                        smartSignals.tampering,
                        smartSignals.vpn,
                    )
                        .forEach {
                            if (it is SmartSignalInfo.WithRawData) {
                                this[it.rawKey] = it.rawData
                            }
                        }
                }
            }
        }
        return json.encodeToString(map.toJsonObject()).replace("""\\""", """\""")
    }

    private fun SmartSignalsError.toPropertyValue(): String = when (this) {
        SmartSignalsError.TokenNotFound -> StringConstants.INVALID_SECRET_KEY
        SmartSignalsError.RequestNotFound -> StringConstants.SECRET_KEY_MISMATCH
        SmartSignalsError.WrongRegion -> StringConstants.WRONG_REGION
        SmartSignalsError.SubscriptionNotActive -> StringConstants.SUBSCRIPTION_INACTIVE
        SmartSignalsError.FeatureNotEnabled -> StringConstants.NOT_ENABLED
        SmartSignalsError.Timeout -> StringConstants.TIMED_OUT
        is SmartSignalsError.NetworkError -> StringConstants.NETWORK_ERROR
        SmartSignalsError.TokenRequired,
        SmartSignalsError.UnknownApiError,
        SmartSignalsError.ParseError,
        SmartSignalsError.Unknown,
        SmartSignalsError.EndpointInfoNotSetInApp,
        SmartSignalsError.BasicAuthCredentialsNotSetInApp -> StringConstants.NOT_AVAILABLE
    }

    private fun SmartSignalsError.toApiKeysPromptDescription(): String? = when (this) {
        SmartSignalsError.TokenNotFound -> StringConstants.INVALID_SECRET_KEY_DESCRIPTION
        SmartSignalsError.RequestNotFound -> StringConstants.SECRET_KEY_MISMATCH_DESCRIPTION
        SmartSignalsError.WrongRegion -> StringConstants.WRONG_REGION_DESCRIPTION
        SmartSignalsError.SubscriptionNotActive,
        SmartSignalsError.FeatureNotEnabled,
        SmartSignalsError.Timeout,
        is SmartSignalsError.NetworkError,
        SmartSignalsError.TokenRequired,
        SmartSignalsError.UnknownApiError,
        SmartSignalsError.ParseError,
        SmartSignalsError.Unknown,
        SmartSignalsError.EndpointInfoNotSetInApp,
        SmartSignalsError.BasicAuthCredentialsNotSetInApp -> null
    }
}
