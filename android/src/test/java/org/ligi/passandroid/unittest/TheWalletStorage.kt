package org.ligi.passandroid.unittest

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.ligi.passandroid.App
import org.ligi.passandroid.functions.WalletBackup
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.Settings
import org.ligi.passandroid.model.pass.PassImpl
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

private const val NEW = "new"

@RunWith(RobolectricTestRunner::class)
@Config(application = App::class)
class TheWalletStorage {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val koin = GlobalContext.get()
    private val settings: Settings = koin.get()
    private val store: PassStore = koin.get()

    @After
    fun tearDown() = stopKoin()

    private fun addPass(id: String, topic: String): PassImpl = PassImpl(id).also {
        it.description = "pass $id"
        store.save(it)
        store.classifier.moveToTopic(it, topic)
    }

    private fun backup(): Uri = Uri.fromFile(File(context.cacheDir, "backup.zip")).also {
        WalletBackup.exportToUri(context, it, settings)
    }

    private fun savedState() = File(settings.getStateDir(), "classifier_state.json").readText()

    @Test
    fun restoreKeepsTheTopicsOfTheBackup() {
        addPass("archived", "archive")
        addPass("binned", "trash")
        val zip = backup()
        store.deletePassWithId("archived")
        store.deletePassWithId("binned")

        assertThat(WalletBackup.importFromUri(context, zip, settings, store, NEW)).isEqualTo(2)

        assertThat(store.classifier.topicByIdMap)
                .containsEntry("archived", "archive")
                .containsEntry("binned", "trash")
        assertThat(savedState()).contains("archive").contains("trash")
    }

    @Test
    fun restoreLeavesTheTopicsOfOtherPassesAlone() {
        addPass("archived", "archive")
        val zip = backup()
        addPass("later", "holiday")

        WalletBackup.importFromUri(context, zip, settings, store, NEW)

        assertThat(store.classifier.topicByIdMap)
                .containsEntry("archived", "archive")
                .containsEntry("later", "holiday")
    }

    @Test
    fun aCutOffPassFileDoesNotStopTheWalletFromOpening() {
        addPass("good", "archive")
        for ((id, content) in mapOf("empty" to "", "cut" to "{\"id\":\"cut\",\"desc", "garbage" to "not json")) {
            File(settings.getPassesDir(), id).mkdirs()
            File(settings.getPassesDir(), "$id/main.json").writeText(content)
            store.classifier.topicByIdMap[id] = NEW
        }

        store.syncPassStoreWithClassifier(NEW)

        assertThat(store.getPassbookForId("cut")).isNull()
        assertThat(store.getPassbookForId("good")!!.description).isEqualTo("pass good")
        assertThat(store.classifier.topicByIdMap).containsEntry("good", "archive")
    }

    @Test
    fun aCutOffPassFileIsReadAgainFromTheOriginalPass() {
        val folder = File(settings.getPassesDir(), "ticket").apply { mkdirs() }
        File(folder, "main.json").writeText("{\"id\":")
        File(folder, "pass.json").writeText("""{"description":"Train to Vienna","generic":{}}""")

        assertThat(store.getPassbookForId("ticket")!!.description).isEqualTo("Train to Vienna")
        assertThat(File(folder, "main.json").readText()).contains("Train to Vienna")
    }

    @Test
    fun savingLeavesNoTemporaryFileBehind() {
        addPass("good", NEW)
        addPass("good", NEW)
        assertThat(store.getPathForID("good").list()).containsExactly("main.json")
    }
}
