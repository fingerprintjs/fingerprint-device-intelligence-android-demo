package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

interface AnalyticsReporter {

    fun report(event: AnalyticsEvent)

    fun setDefaultParams(params: Map<String, String>)
}
