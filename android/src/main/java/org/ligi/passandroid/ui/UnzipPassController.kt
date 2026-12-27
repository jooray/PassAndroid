package org.ligi.passandroid.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import okio.buffer
import okio.source
import org.json.JSONObject
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.ligi.passandroid.R
import org.ligi.passandroid.Tracker
import org.ligi.passandroid.functions.createPassForImageImport
import org.ligi.passandroid.functions.createPassForPDFImport
import org.ligi.passandroid.functions.findCodeInPhoto
import org.ligi.passandroid.functions.readJSONSafely
import org.ligi.passandroid.functions.readPhoto
import org.ligi.passandroid.model.InputStreamWithSource
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.Settings
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.util.*

object UnzipPassController : KoinComponent {

    val tracker: Tracker by inject()
    val settings: Settings by inject()

    interface SuccessCallback {
        fun call(uuid: String)
    }

    interface FailCallback {
        fun fail(reason: String)
    }

    fun processInputStream(spec: InputStreamUnzipControllerSpec) {
        val tempFile = try {
            File.createTempFile("ins", "pass")
        } catch (e: Exception) {
            tracker.trackException("problem creating temp file", e, false)
            spec.failCallback?.fail("problem with temp file: $e")
            return
        }

        try {
            spec.inputStreamWithSource.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            processFile(FileUnzipControllerSpec(tempFile.absolutePath, spec))
        } catch (e: Exception) {
            tracker.trackException("problem processing InputStream", e, false)
            spec.failCallback?.fail("problem with temp file: $e")
        } finally {
            tempFile.delete()
        }
    }

    private fun sanitizeUuid(rawUuid: String): String {
        val sanitized = rawUuid.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return if (sanitized.isBlank() || sanitized == "." || sanitized == "..") {
            UUID.randomUUID().toString()
        } else {
            sanitized
        }
    }

    private fun processFile(spec: FileUnzipControllerSpec) {
        var uuid = UUID.randomUUID().toString()
        val path = File(spec.context.cacheDir, "temp/$uuid")

        path.mkdirs()

        if (!path.exists()) {
            spec.failCallback?.fail("Problem creating the temp dir: $path")
            return
        }

        File(path, "source.obj").bufferedWriter().use { writer ->
            writer.write(spec.source)
        }

        try {
            ZipFile(spec.zipFileString).use { zipFile ->
                zipFile.extractAll(path.absolutePath)
            }
        } catch (e: ZipException) {
            Timber.d(e, "Input is not a zip archive; will try image/PDF fallback")
        }

        val manifestFile = File(path, "manifest.json")
        val espassFile = File(path, "main.json")
        val manifestJSON: JSONObject
        val defaultTopic = spec.context.getString(R.string.topic_new)

        when {
            manifestFile.exists() -> try {
                val readToString = manifestFile.bufferedReader().use { it.readText() }
                manifestJSON = readJSONSafely(readToString)!!
                uuid = sanitizeUuid(manifestJSON.getString("pass.json"))
            } catch (e: Exception) {
                spec.failCallback?.fail("Problem with manifest.json: $e")
                return
            }
            espassFile.exists() -> try {
                val readToString = espassFile.bufferedReader().use { it.readText() }
                manifestJSON = readJSONSafely(readToString)!!
                uuid = sanitizeUuid(manifestJSON.getString("id"))
            } catch (e: Exception) {
                spec.failCallback?.fail("Problem with main.json: $e")
                return
            }
            else -> {
                // Check for .pkpasses bundle (multiple .pkpass / .espass files inside one ZIP — #503/#520)
                val nestedPasses = path.walkTopDown()
                    .filter { it.isFile && (it.name.endsWith(".pkpass", ignoreCase = true) || it.name.endsWith(".espass", ignoreCase = true)) }
                    .toList()
                if (nestedPasses.isNotEmpty()) {
                    var lastImportedUuid: String? = null
                    nestedPasses.forEach { nestedFile ->
                        val nestedSpec = FileUnzipControllerSpec(
                            nestedFile.absolutePath,
                            InputStreamUnzipControllerSpec(
                                InputStreamWithSource(spec.source, nestedFile.inputStream()),
                                spec.context,
                                spec.passStore,
                                object : SuccessCallback {
                                    override fun call(uuid: String) {
                                        lastImportedUuid = uuid
                                        spec.passStore.getPassbookForId(uuid)?.let { importedPass ->
                                            spec.passStore.classifier.moveToTopic(importedPass, defaultTopic)
                                        }
                                    }
                                },
                                null
                            )
                        )
                        processFile(nestedSpec)
                    }
                    path.deleteRecursively()
                    val firstUuid = lastImportedUuid
                    if (firstUuid != null) {
                        spec.onSuccessCallback?.call(firstUuid)
                        return
                    }
                }

                val photo = readPhoto(File(spec.zipFileString))
                val resources = spec.context.resources

                if (photo != null) {
                    val imagePass = createPassForImageImport(resources, spec.displayName)
                    val pathForID = spec.passStore.getPathForID(imagePass.id)
                    pathForID.mkdirs()

                    photo.writeTo(File(pathForID, "strip.png"), File(spec.zipFileString))
                    findCodeInPhoto(photo.bitmap)?.let {
                        imagePass.barCode = it.barCode
                        imagePass.codeCorners = it.corners
                    }

                    spec.passStore.save(imagePass)
                    spec.passStore.classifier.moveToTopic(imagePass, defaultTopic)
                    spec.onSuccessCallback?.call(imagePass.id)
                    return
                }

                if (Build.VERSION.SDK_INT >= 21) {
                    try {
                        val file = File(spec.zipFileString)
                        val header = file.source().buffer().use { buf ->
                            if (buf.request(4)) buf.readUtf8(4) else ""
                        }
                        if (header == "%PDF") {
                            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                                PdfRenderer(pfd).use { pdfRenderer ->
                                    if (pdfRenderer.pageCount > 0) {
                                        pdfRenderer.openPage(0).use { page ->
                                            val ratio = page.height.toFloat() / page.width
                                            // twice the screen width, so a QR code on an A4 page stays sharp when zoomed
                                            val widthPixels = (resources.displayMetrics.widthPixels * 2).coerceIn(1200, 2400)
                                            val createBitmap = Bitmap.createBitmap(
                                                widthPixels,
                                                (widthPixels * ratio).toInt().coerceAtLeast(1),
                                                Bitmap.Config.ARGB_8888
                                            )
                                            // Fill white background so transparent PDFs stay readable (#357)
                                            Canvas(createBitmap).drawColor(Color.WHITE)
                                            page.render(createBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                                            val imagePass = createPassForPDFImport(resources, spec.displayName)
                                            val pathForID = spec.passStore.getPathForID(imagePass.id)
                                            pathForID.mkdirs()

                                            FileOutputStream(File(pathForID, "strip.png")).use { out ->
                                                createBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                                            }
                                            createBitmap.recycle()

                                            spec.passStore.save(imagePass)
                                            spec.passStore.classifier.moveToTopic(imagePass, defaultTopic)
                                            spec.onSuccessCallback?.call(imagePass.id)
                                            return
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Timber.w(e, "Failed PDF import fallback")
                    }
                }

                spec.failCallback?.fail("Pass is not espass or pkpass format :-(")
                return
            }
        }

        spec.targetPath.mkdirs()
        val renamedFile = File(spec.targetPath, uuid)

        if (spec.overwrite && renamedFile.exists()) {
            renamedFile.deleteRecursively()
        }

        if (!renamedFile.exists()) {
            if (!path.renameTo(renamedFile)) {
                path.copyRecursively(renamedFile, overwrite = true)
                path.deleteRecursively()
            }
        } else {
            Timber.i("Pass with same ID exists")
            path.deleteRecursively()
        }

        spec.onSuccessCallback?.call(uuid)
    }

    class InputStreamUnzipControllerSpec(
        internal val inputStreamWithSource: InputStreamWithSource,
        context: Context,
        passStore: PassStore,
        onSuccessCallback: SuccessCallback?,
        failCallback: FailCallback?
    ) : UnzipControllerSpec(context, passStore, onSuccessCallback, failCallback, settings)

}
