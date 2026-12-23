package org.ligi.passandroid.functions

import android.content.Context
import android.net.Uri
import org.json.JSONException
import org.json.JSONObject
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.Settings
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object WalletBackup {

    private const val PREFIX_PASSES = "passes/"
    private const val CLASSIFIER_FILE = "classifier_state.json"

    fun exportToUri(context: Context, uri: Uri, settings: Settings): Int {
        val passesDir = settings.getPassesDir()
        val stateFile = File(settings.getStateDir(), CLASSIFIER_FILE)
        var passCount = 0

        context.contentResolver.openOutputStream(uri)?.use { rawOut ->
            ZipOutputStream(BufferedOutputStream(rawOut)).use { zos ->
                if (stateFile.exists() && stateFile.isFile) {
                    writeFileToZip(zos, stateFile, CLASSIFIER_FILE)
                }
                if (passesDir.exists() && passesDir.isDirectory) {
                    val passFolders = passesDir.listFiles()?.filter { it.isDirectory }.orEmpty()
                    passCount = passFolders.size
                    for (folder in passFolders) {
                        addDirectoryToZip(zos, folder, "$PREFIX_PASSES${folder.name}")
                    }
                }
            }
        } ?: error("Cannot open output stream for backup URI")

        return passCount
    }

    fun importFromUri(context: Context, uri: Uri, settings: Settings, passStore: PassStore, defaultTopic: String): Int {
        val passesDir = settings.getPassesDir().apply { mkdirs() }
        val restoredTopics = mutableMapOf<String, String>()
        val importedIds = mutableSetOf<String>()

        val canonicalPasses = passesDir.canonicalFile

        context.contentResolver.openInputStream(uri)?.use { rawIn ->
            ZipInputStream(BufferedInputStream(rawIn)).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory && !name.contains("..")) {
                        when {
                            name == CLASSIFIER_FILE -> {
                                restoredTopics.putAll(readTopics(zis.readBytes()))
                            }
                            name.startsWith(PREFIX_PASSES) -> {
                                val rel = name.removePrefix(PREFIX_PASSES)
                                val target = File(passesDir, rel).canonicalFile
                                if (target.path.startsWith(canonicalPasses.path + File.separator)) {
                                    target.parentFile?.mkdirs()
                                    FileOutputStream(target).use { out -> zis.copyTo(out) }
                                    val passId = rel.substringBefore('/')
                                    if (passId.isNotBlank()) importedIds.add(passId)
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: error("Cannot open input stream for restore URI")

        // The classifier keeps its topics in memory and writes the file itself, so a file put on
        // disk behind its back would be overwritten, and every restored pass would land in "new".
        passStore.classifier.topicByIdMap.putAll(restoredTopics.filterKeys { it in importedIds })
        passStore.classifier.processDataChange()

        (passStore.passMap as? MutableMap<*, *>)?.clear()
        passStore.syncPassStoreWithClassifier(defaultTopic)
        importedIds.forEach { passStore.getPassbookForId(it) }
        passStore.notifyChange()
        return importedIds.size
    }

    /** Topic by pass id. A backup without readable topics still restores its passes. */
    private fun readTopics(bytes: ByteArray): Map<String, String> = try {
        val json = JSONObject(String(bytes, Charsets.UTF_8))
        json.keys().asSequence().associateWith { json.optString(it) }.filterValues { it.isNotEmpty() }
    } catch (e: JSONException) {
        emptyMap()
    }

    private fun addDirectoryToZip(zos: ZipOutputStream, dir: File, basePath: String) {
        dir.listFiles()?.forEach { file ->
            val entryName = "$basePath/${file.name}"
            if (file.isDirectory) {
                addDirectoryToZip(zos, file, entryName)
            } else {
                writeFileToZip(zos, file, entryName)
            }
        }
    }

    private fun writeFileToZip(zos: ZipOutputStream, file: File, entryName: String) {
        zos.putNextEntry(ZipEntry(entryName))
        FileInputStream(file).use { input -> input.copyTo(zos) }
        zos.closeEntry()
    }
}
