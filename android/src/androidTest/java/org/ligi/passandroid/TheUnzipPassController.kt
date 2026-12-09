package org.ligi.passandroid

import androidx.test.platform.app.InstrumentationRegistry
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.ligi.passandroid.model.InputStreamWithSource
import org.ligi.passandroid.ui.UnzipPassController
import org.ligi.passandroid.ui.UnzipPassController.InputStreamUnzipControllerSpec

class TheUnzipPassController {

    @Test
    fun testShouldFailForBrokenPass() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val inputStream = instrumentation.context.resources.assets.open("passes/broken/fail.pkpass")
        val successes = mutableListOf<String>()
        val failures = mutableListOf<String>()

        val spec = InputStreamUnzipControllerSpec(
            InputStreamWithSource("none", inputStream, null),
            instrumentation.targetContext,
            TestApp.passStore,
            object : UnzipPassController.SuccessCallback {
                override fun call(uuid: String) {
                    successes.add(uuid)
                }
            },
            object : UnzipPassController.FailCallback {
                override fun fail(reason: String) {
                    failures.add(reason)
                }
            }
        )
        UnzipPassController.processInputStream(spec)

        assertThat(successes).isEmpty()
        assertThat(failures).hasSize(1)
    }
}
