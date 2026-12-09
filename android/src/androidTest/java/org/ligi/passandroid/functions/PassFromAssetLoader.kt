package org.ligi.passandroid.functions

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.assertj.core.api.Fail.fail
import org.ligi.passandroid.TestApp
import org.ligi.passandroid.model.InputStreamWithSource
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.reader.AppleStylePassReader
import org.ligi.passandroid.ui.UnzipPassController
import org.ligi.passandroid.ui.UnzipPassController.FailCallback
import org.ligi.passandroid.ui.UnzipPassController.InputStreamUnzipControllerSpec
import java.io.File


private fun getTestTargetPath(context: Context) = File(context.cacheDir, "test_passes")


fun loadPassFromAsset(asset: String, callback: (pass: Pass?) -> Unit) {
    try {

        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val inputStream = instrumentation.context.resources.assets.open(asset)
        val inputStreamWithSource = InputStreamWithSource("none", inputStream, null)

        val failures = mutableListOf<String>()
        val failCallback = object : FailCallback {
            override fun fail(reason: String) {
                failures.add(reason)
            }
        }
        val spec = InputStreamUnzipControllerSpec(inputStreamWithSource, instrumentation.targetContext, TestApp.passStore,
                object : UnzipPassController.SuccessCallback {
                    override fun call(uuid: String) {
                        callback.invoke(AppleStylePassReader.read(File(getTestTargetPath(instrumentation.targetContext), uuid), "en",
                                instrumentation.targetContext,TestApp.tracker))
                    }
                },
                failCallback
        )

        spec.overwrite = true
        spec.targetPath = getTestTargetPath(spec.context)
        UnzipPassController.processInputStream(spec)

        if (failures.isNotEmpty()) throw AssertionError("loading $asset failed: $failures")

    } catch (e: Exception) {
        fail("should be able to load file ", e)
    }

}
