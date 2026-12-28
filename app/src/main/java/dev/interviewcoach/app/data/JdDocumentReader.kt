package dev.interviewcoach.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

data class JdDocument(val name: String, val text: String)

class JdDocumentReader(private val context: Context) {
    fun read(uri: Uri): JdDocument {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "Job description"
        val bytes = resolver.openInputStream(uri)?.use { readLimited(it, 8 * 1024 * 1024) }
            ?: error("Unable to open this document.")
        val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val text = when (extension) {
            "txt" -> bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")
            "pdf" -> {
                PDFBoxResourceLoader.init(context.applicationContext)
                PDDocument.load(ByteArrayInputStream(bytes)).use { document ->
                    val stripper = PDFTextStripper()
                    stripper.startPage = 1
                    stripper.endPage = minOf(document.numberOfPages, 40)
                    stripper.getText(document)
                }
            }
            "docx" -> readDocx(bytes)
            else -> error("Choose a PDF, DOCX or TXT file.")
        }.trim().take(60000)
        require(text.isNotBlank()) { "No readable text found. Scanned PDFs need text copied in manually." }
        return JdDocument(name, text)
    }

    private fun readDocx(bytes: ByteArray): String {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var remaining = 16 * 1024 * 1024
            while (true) {
                val entry = zip.nextEntry ?: break
                val data = readLimited(zip, remaining)
                remaining -= data.size
                if (entry.name == "word/document.xml") {
                    val parser = Xml.newPullParser()
                    parser.setInput(ByteArrayInputStream(data), "UTF-8")
                    val result = StringBuilder()
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && parser.name == "t") {
                            result.append(parser.nextText())
                        } else if (event == XmlPullParser.END_TAG && parser.name == "p") {
                            result.append('\n')
                        }
                        event = parser.next()
                    }
                    return result.toString()
                }
                zip.closeEntry()
            }
        }
        error("This DOCX has no readable document text.")
    }

    private fun readLimited(input: InputStream, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(output.size() + count <= limit) { "Document is too large." }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }
}
