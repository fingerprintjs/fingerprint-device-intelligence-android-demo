package com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys

import com.fingerprint.android.Configuration
import junit.framework.TestCase
import org.junit.Test

class CustomApiKeysStateUnitTests {

    @Test
    fun givenKeysDisabled_whenEffectiveRegionName_thenReturnsRegionOfDefaultEndpoint() {
        val state = CustomApiKeysState.Default.copy(region = Configuration.Region.AP)

        TestCase.assertEquals(
            Configuration.Region.US.name,
            state.effectiveRegionName(Configuration.Region.US.endpointUrl),
        )
    }

    @Test
    fun givenKeysEnabledInEu_whenEffectiveRegionName_thenReturnsEu() {
        val state = CustomApiKeysState.Default.copy(region = Configuration.Region.EU, enabled = true)

        TestCase.assertEquals(
            Configuration.Region.EU.name,
            state.effectiveRegionName(Configuration.Region.US.endpointUrl),
        )
    }

    @Test
    fun givenDefaultEndpointOutsideRegions_whenEffectiveRegionName_thenReturnsUnknown() {
        TestCase.assertEquals(
            CustomApiKeysState.UNKNOWN_REGION,
            CustomApiKeysState.Default.effectiveRegionName("https://endpoint.example"),
        )
    }
}
