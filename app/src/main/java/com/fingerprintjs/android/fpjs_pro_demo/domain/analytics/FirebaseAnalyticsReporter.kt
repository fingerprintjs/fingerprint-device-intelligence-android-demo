package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import android.content.Context
import android.os.Bundle
import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject

@AppScope
class FirebaseAnalyticsReporter @Inject constructor(
    private val context: Context,
) : AnalyticsReporter {

    private val analytics: FirebaseAnalytics? by lazy {
        if (FirebaseApp.getApps(context).isEmpty()) null else FirebaseAnalytics.getInstance(context)
    }

    override fun report(event: AnalyticsEvent) {
        analytics?.logEvent(event.name, event.params.toBundle())
    }

    override fun setDefaultParams(params: Map<String, String>) {
        analytics?.setDefaultEventParameters(params.toBundle())
    }

    private fun Map<String, String>.toBundle(): Bundle = Bundle().also { bundle ->
        forEach { (key, value) -> bundle.putString(key, value) }
    }
}
