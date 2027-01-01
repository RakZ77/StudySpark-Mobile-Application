package kh.edu.rupp.studyspark.feature.material.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


data class PickedFile(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long
)

@Singleton
class FileReader @Inject constructor(
    @ApplicationContext private val context: Context
){

    /** Reads the name, type and size of a picked file, or null if it cannot be read. */
    fun describe(uri: Uri): PickedFile? {
        val resolver = context.contentResolver
        var name = "file"
        var size = -1L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
                }
            }

        val type = resolver.getType(uri) ?: return null
        return PickedFile(uri, name, type, size)
    }

    fun requestBody(file: PickedFile): RequestBody =
        UriRequestBody(context.contentResolver, file.uri, file.mimeType.toMediaTypeOrNull(), file.sizeBytes)
}

/** Streams the content of a picked file straight into the upload. */
private class UriRequestBody(
    private val resolver: ContentResolver,
    private val uri: Uri,
    private val mediaType: MediaType?,
    private val length: Long
): RequestBody() {

    override fun contentType(): MediaType? = mediaType

    override fun contentLength(): Long = length

    override fun writeTo(sink: BufferedSink) {
        val input = resolver.openInputStream(uri) ?: throw IOException("Cannot open the selected file")
        input.use { sink.writeAll(it.source()) }
    }
}