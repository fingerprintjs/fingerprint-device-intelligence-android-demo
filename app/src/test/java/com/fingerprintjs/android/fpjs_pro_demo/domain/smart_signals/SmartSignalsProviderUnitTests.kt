package com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals

import com.fingerprintjs.android.fpjs_pro_demo.di.components.common.CommonComponentStorage
import com.fingerprintjs.android.fpjs_pro_demo.network.HttpClient
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import junit.framework.TestCase
import org.junit.Test
import java.io.InterruptedIOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SmartSignalsProviderUnitTests {
    private val parser = CommonComponentStorage.commonComponent.smartSignalsBodyParser()

    @Test
    fun buildProxyRequest_appendsSecretAsQueryParameter() {
        val request = buildProxyRequest(
            baseUrl = "https://proxy.example.com",
            requestId = "1111111111111.AAAAAA",
            secret = "d1f2e879",
            username = "user",
            password = "pass",
        )

        TestCase.assertEquals(
            "https://proxy.example.com/event/v4/1111111111111.AAAAAA?secret=d1f2e879",
            request.url,
        )
    }

    @Test
    fun buildProxyRequest_setsBasicAuthorizationHeaderWithBase64EncodedCredentials() {
        val request = buildProxyRequest(
            baseUrl = "https://proxy.example.com",
            requestId = "req",
            secret = "abcdef01",
            username = "user",
            password = "pass",
        )

        TestCase.assertEquals("Basic dXNlcjpwYXNz", request.headers["Authorization"])
    }

    @Test
    fun buildProxyRequest_setsAcceptHeader() {
        val request = buildProxyRequest(
            baseUrl = "https://proxy.example.com",
            requestId = "req",
            secret = "abcdef01",
            username = "u",
            password = "p",
        )

        TestCase.assertEquals("application/json", request.headers["Accept"])
    }

    @Test
    fun buildProxyRequest_trailingSlashInBaseUrlDoesNotProduceDoubleSlash() {
        val request = buildProxyRequest(
            baseUrl = "https://proxy.example.com/",
            requestId = "req",
            secret = "00000007",
            username = "u",
            password = "p",
        )

        TestCase.assertEquals(
            "https://proxy.example.com/event/v4/req?secret=00000007",
            request.url,
        )
    }

    @Test
    fun buildProxyRequest_differentSecretsProduceDifferentUrls() {
        val r1 = buildProxyRequest(
            baseUrl = "https://proxy.example.com",
            requestId = "req",
            secret = "00000001",
            username = "u",
            password = "p",
        )
        val r2 = buildProxyRequest(
            baseUrl = "https://proxy.example.com",
            requestId = "req",
            secret = "00000002",
            username = "u",
            password = "p",
        )

        TestCase.assertFalse(r1.url == r2.url)
    }

    @Test
    fun buildCustomKeysRequest_buildsV4EventsPathAndSetsBearerAuthorizationHeader() {
        val request = buildCustomKeysRequest(
            endpointUrl = "https://api.fpjs.io",
            requestId = "1111111111111.AAAAAA",
            apiKey = "secret-api-key",
        )

        TestCase.assertEquals(
            "https://api.fpjs.io/v4/events/1111111111111.AAAAAA",
            request.url,
        )
        TestCase.assertEquals("Bearer secret-api-key", request.headers["Authorization"])
        TestCase.assertEquals("application/json", request.headers["Accept"])
    }

    @Test
    fun buildCustomKeysRequest_doesNotIncludeProxyOriginHeaderOrSecretParam() {
        val request = buildCustomKeysRequest(
            endpointUrl = "https://api.fpjs.io",
            requestId = "req",
            apiKey = "key",
        )

        TestCase.assertFalse(request.headers.containsKey("Origin"))
        TestCase.assertFalse(request.headers.containsKey("Auth-API-Key"))
        TestCase.assertFalse(request.url.contains("secret="))
    }

    @Test
    fun responseOf_apiErrorWithCustomKeys_returnsSpecificApiError() {
        mapOf(
            "secret_api_key_required" to SmartSignalsError.TokenRequired,
            "secret_api_key_not_found" to SmartSignalsError.TokenNotFound,
            "subscription_not_active" to SmartSignalsError.SubscriptionNotActive,
            "wrong_region" to SmartSignalsError.WrongRegion,
            "feature_not_enabled" to SmartSignalsError.FeatureNotEnabled,
            "event_not_found" to SmartSignalsError.RequestNotFound,
            "TokenNotFound" to SmartSignalsError.UnknownApiError,
        ).forEach { (code, expected) ->
            TestCase.assertEquals(code, expected, responseFor(errorBody(code), 403).getError())
        }
    }

    @Test
    fun responseOf_apiErrorWithDefaultKeys_returnsUnknownApiError() {
        val result = responseFor(body = errorBody("wrong_region"), code = 403, isCustomKeys = false)

        TestCase.assertEquals(SmartSignalsError.UnknownApiError, result.getError())
    }

    @Test
    fun responseOf_serverErrorWithHtmlBody_returnsParseError() {
        TestCase.assertEquals(SmartSignalsError.ParseError, responseFor("<html>Bad Gateway</html>", 502).getError())
    }

    @Test
    fun responseOf_successWithMalformedBody_returnsParseError() {
        listOf(null, "", "<html></html>", "[]", "{\"emulator\":").forEach { body ->
            TestCase.assertEquals("body: $body", SmartSignalsError.ParseError, responseFor(body, 200).getError())
        }
    }

    @Test
    fun responseOf_ioTimeout_returnsTimeout() {
        listOf(SocketTimeoutException("timeout"), InterruptedIOException("timeout")).forEach { cause ->
            TestCase.assertEquals(SmartSignalsError.Timeout, responseFor(Err(HttpClient.Error.IO(cause))).getError())
        }
    }

    @Test
    fun responseOf_ioConnectionFailure_returnsNetworkErrorWithCause() {
        val cause = UnknownHostException()

        val result = responseFor(Err(HttpClient.Error.IO(cause)))

        TestCase.assertEquals(SmartSignalsError.NetworkError(cause = cause), result.getError())
    }

    @Test
    fun responseOf_unknownError_returnsUnknown() {
        val result = responseFor(Err(HttpClient.Error.Unknown(IllegalStateException())))

        TestCase.assertEquals(SmartSignalsError.Unknown, result.getError())
    }

    @Test
    fun responseOf_invalidRequest_returnsTokenNotFoundOnlyWithCustomKeys() {
        val httpResult = Err(HttpClient.Error.Unknown(IllegalArgumentException()))

        val withCustomKeys = responseFor(httpResult = httpResult, isCustomKeys = true)
        val withDefaultKeys = responseFor(httpResult = httpResult, isCustomKeys = false)

        TestCase.assertEquals(SmartSignalsError.TokenNotFound, withCustomKeys.getError())
        TestCase.assertEquals(SmartSignalsError.UnknownApiError, withDefaultKeys.getError())
    }

    @Test
    fun responseOf_successWithValidBody_returnsSmartSignals() {
        val result = responseFor(body = """{ "emulator": true }""", code = 200, isCustomKeys = false)

        TestCase.assertTrue(result.get()?.emulator is SmartSignalInfo.Success)
    }

    private fun responseFor(body: String?, code: Int, isCustomKeys: Boolean = true) =
        responseFor(httpResult = Ok(HttpClient.Response(body = body, code = code)), isCustomKeys = isCustomKeys)

    private fun responseFor(
        httpResult: Result<HttpClient.Response, HttpClient.Error<*>>,
        isCustomKeys: Boolean = true,
    ) = SmartSignalsProvider.responseOf(
        httpResult = httpResult,
        parser = parser,
        isCustomKeys = isCustomKeys,
    )

    private fun errorBody(code: String) = """{ "error": { "code": "$code", "message": "message" } }"""
}
