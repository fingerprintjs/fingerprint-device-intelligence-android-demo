package com.fingerprintjs.android.fpjs_pro_demo.network

import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import junit.framework.TestCase
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class HttpClientUnitTests {

    @Test
    fun givenServerError_whenRequest_thenResponseWithCodeAndBodyReturned() {
        val httpClient = httpClientWith(MockResponseInterceptor(code = 500, body = "<html>Bad Gateway</html>"))

        val result = runBlocking { httpClient.request(url = URL, headers = emptyMap()) }

        TestCase.assertEquals(HttpClient.Response(body = "<html>Bad Gateway</html>", code = 500), result.get())
    }

    @Test
    fun givenTimeout_whenRequest_thenIoErrorReturned() {
        val httpClient = httpClientWith(MockResponseInterceptor(failure = SocketTimeoutException("timeout")))

        val result = runBlocking { httpClient.request(url = URL, headers = emptyMap()) }

        val error = result.getError()
        TestCase.assertTrue(error is HttpClient.Error.IO)
        TestCase.assertTrue(error?.cause is SocketTimeoutException)
    }

    @Test
    fun givenInvalidHeaderValue_whenRequest_thenUnknownErrorReturnedInsteadOfThrowing() {
        val httpClient = httpClientWith(MockResponseInterceptor(code = 200, body = "{}"))

        listOf("Bearer ke\ny", "Bearer kéy").forEach { value ->
            val result = runBlocking {
                httpClient.request(url = URL, headers = mapOf("Authorization" to value))
            }

            TestCase.assertTrue(result.getError() is HttpClient.Error.Unknown)
        }
    }

    private fun httpClientWith(interceptor: Interceptor) =
        HttpClient(client = OkHttpClient.Builder().addInterceptor(interceptor).build())

    private class MockResponseInterceptor(
        private val code: Int = 200,
        private val body: String = "",
        private val failure: IOException? = null,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            failure?.let { throw it }
            return Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .body(body.toResponseBody())
                .build()
        }
    }

    companion object {
        private const val URL = "https://api.example.com/v4/events/req"
    }
}
