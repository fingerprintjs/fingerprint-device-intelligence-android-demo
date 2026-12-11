package com.fingerprintjs.android.fpjs_pro_demo.domain.identification

import com.fingerprint.android.ClientTimeout
import com.fingerprint.android.Error
import com.fingerprint.android.NetworkError
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprint.android.ResponseCannotBeParsed

fun Error.stableCode(): String = code ?: when (this) {
    is NetworkError -> "network_error"
    is NetworkUnavailableError -> "network_unavailable"
    is ClientTimeout -> "client_timeout"
    is ResponseCannotBeParsed -> "response_cannot_be_parsed"
    else -> httpStatusCode?.let { "http_$it" } ?: "unknown_error"
}
