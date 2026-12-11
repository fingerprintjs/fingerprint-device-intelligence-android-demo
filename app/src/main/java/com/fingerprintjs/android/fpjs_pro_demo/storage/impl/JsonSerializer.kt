package com.fingerprintjs.android.fpjs_pro_demo.storage.impl

import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder.StorageOperation
import com.fingerprintjs.android.fpjs_pro_demo.storage.Serializer
import com.fingerprintjs.android.fpjs_pro_demo.utils.toJsonElement
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.onFailure
import com.github.michaelbull.result.runCatching
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import javax.inject.Inject
import kotlin.reflect.KClass

class JsonSerializer @Inject constructor(
    private val json: Json,
    private val errorRecorder: ErrorRecorder,
) : Serializer {

    override suspend fun serialize(data: Any): Result<ByteArray, *> {
        return withContext(Dispatchers.IO) {
            runCatching {
                json.encodeToString(data.toJsonElement()).toByteArray(Charsets.UTF_8)
            }
                .onFailure { errorRecorder.recordStorageFailure(StorageOperation.Serialize, null, it) }
        }
    }

    @OptIn(InternalSerializationApi::class)
    override suspend fun <T : Any> deserialize(data: ByteArray, classOfT: KClass<T>): Result<T, *> {
        return withContext(Dispatchers.IO) {
            runCatching {
                Json.decodeFromString(
                    classOfT.serializer(),
                    data.toString(Charsets.UTF_8)
                )
            }
                .onFailure { errorRecorder.recordStorageFailure(StorageOperation.Deserialize, null, it) }
        }
    }
}
