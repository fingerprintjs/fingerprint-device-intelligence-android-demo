package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import android.content.Context
import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject

@AppScope
class FirebaseCrashReporter @Inject constructor(
    private val context: Context,
) : CrashReporter {

    private val crashlytics: FirebaseCrashlytics? by lazy {
        if (FirebaseApp.getApps(context).isEmpty()) null else FirebaseCrashlytics.getInstance()
    }

    override fun recordException(throwable: Throwable) {
        crashlytics?.recordException(throwable)
    }

    override fun recordException(throwable: Throwable, keys: Map<String, String>) {
        val keysAndValues = CustomKeysAndValues.Builder()
            .apply { keys.forEach { (key, value) -> putString(key, value) } }
            .build()
        crashlytics?.recordException(throwable, keysAndValues)
    }

    override fun log(message: String) {
        crashlytics?.log(message)
    }

    override fun setKey(key: String, value: String) {
        crashlytics?.setCustomKey(key, value)
    }

    override fun setKey(key: String, value: Boolean) {
        crashlytics?.setCustomKey(key, value)
    }

    override fun setUserId(userId: String) {
        crashlytics?.setUserId(userId)
    }
}
