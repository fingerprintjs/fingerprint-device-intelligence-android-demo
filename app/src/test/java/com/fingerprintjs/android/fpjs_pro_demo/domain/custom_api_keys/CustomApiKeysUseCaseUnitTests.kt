package com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys

import com.fingerprint.android.Error
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder
import com.fingerprintjs.android.fpjs_pro_demo.storage.AppStorage
import com.fingerprintjs.android.fpjs_pro_demo.storage.BackingStorage
import com.fingerprintjs.android.fpjs_pro_demo.storage.StorageKey
import com.fingerprintjs.android.fpjs_pro_demo.storage.impl.JsonSerializer
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import junit.framework.TestCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test

class CustomApiKeysUseCaseUnitTests {

    private val backingStorage = MockBackingStorage()
    private val errorRecorder = MockErrorRecorder()

    @Test
    fun givenEmptyStorage_whenStateLoaded_thenDefaultStateAndNothingRecorded() {
        val state = loadState()

        TestCase.assertEquals(CustomApiKeysState.Default, state)
        TestCase.assertTrue(errorRecorder.calls.isEmpty())
    }

    @Test
    fun givenUnknownStoredRegion_whenStateLoaded_thenRecordsInvalidRegionOnce() {
        backingStorage.values[StorageKey.CustomPublicApiKey] = "\"public\""
        backingStorage.values[StorageKey.CustomSecretApiKey] = "\"secret\""
        backingStorage.values[StorageKey.CustomApiKeysServerRegion] = "\"XX\""
        backingStorage.values[StorageKey.CustomApiKeysEnabled] = "true"

        val state = loadState()

        TestCase.assertEquals(CustomApiKeysState.Default, state)
        TestCase.assertEquals(listOf("invalidRegion"), errorRecorder.calls)
    }

    private fun loadState(): CustomApiKeysState = runBlocking {
        CustomApiKeysUseCase(
            appStorage = AppStorage(
                backingStorage = backingStorage,
                serializer = JsonSerializer(json = Json, errorRecorder = errorRecorder),
            ),
            scope = CoroutineScope(Dispatchers.Unconfined),
            errorRecorder = errorRecorder,
        ).state.first()
    }

    private class MockBackingStorage : BackingStorage {
        val values = mutableMapOf<StorageKey, String>()

        override suspend fun writeData(bytes: ByteArray, key: StorageKey): Result<*, *> {
            values[key] = bytes.toString(Charsets.UTF_8)
            return Ok(Unit)
        }

        override suspend fun readData(key: StorageKey): Result<ByteArray, *> =
            values[key]?.let { Ok(it.toByteArray(Charsets.UTF_8)) } ?: Err(NoSuchElementException(key.representation))
    }

    private class MockErrorRecorder : ErrorRecorder {
        val calls = mutableListOf<String>()

        override fun recordIdentificationFailure(error: Error, customKeysEnabled: Boolean) {
            calls += "identification"
        }

        override fun recordNetworkFailure(throwable: Throwable) {
            calls += "network"
        }

        override fun recordHttpFailure(statusCode: Int, customKeysEnabled: Boolean) {
            calls += "http"
        }

        override fun recordSmartSignalsParseFailure() {
            calls += "parse"
        }

        override fun recordStorageFailure(
            operation: ErrorRecorder.StorageOperation,
            key: StorageKey?,
            throwable: Throwable,
        ) {
            calls += "storage"
        }

        override fun recordInvalidRegion() {
            calls += "invalidRegion"
        }

        override fun recordIntentFailure(target: ErrorRecorder.IntentTarget, throwable: Throwable) {
            calls += "intent"
        }

        override fun recordUncaughtCoroutineException(coroutineName: String?, throwable: Throwable) {
            calls += "coroutine"
        }
    }
}
