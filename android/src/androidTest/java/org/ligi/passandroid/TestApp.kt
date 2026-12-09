package org.ligi.passandroid

import org.koin.core.module.Module
import org.koin.dsl.module
import org.ligi.passandroid.injections.FixedPassListPassStore
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.Settings
import org.ligi.passandroid.testutil.FakeSettings
import org.ligi.passandroid.model.comparator.PassSortOrder
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import org.ligi.passandroid.model.pass.PassImpl
import java.io.File
import java.util.*

class TestApp : App() {

    override fun createKoin(): Module {

        return module {
            single { passStore as PassStore }
            single<Settings> { settings }
            single { tracker }
        }
    }

    companion object {

        val tracker: Tracker by lazy { NotTracker() }
        val passStore by lazy { FixedPassListPassStore(emptyList()) }
        val settings by lazy { FakeSettings() }

        fun populatePassStoreWithSinglePass() {

            val passList = ArrayList<Pass>()
            val pass = PassImpl(UUID.randomUUID().toString())
            pass.description = "description"
            pass.barCode = BarCode(PassBarCodeFormat.AZTEC, "messageprobe")
            passList.add(pass)

            fixedPassListPassStore().setList(passList)

            passStore.classifier.moveToTopic(pass, "test")
        }

        fun emptyPassStore() {
            fixedPassListPassStore().setList(emptyList())
        }

        private fun fixedPassListPassStore() = passStore as FixedPassListPassStore
    }
}
