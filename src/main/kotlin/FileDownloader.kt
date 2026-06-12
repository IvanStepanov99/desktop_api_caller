import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.utils.io.core.*
import java.io.File
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class FileDownloader {
    // downloads the content from the given url
    suspend fun downloadFile(url: String): String {
        val client = HttpClient(CIO)

        return try {
            // send GET request to url
            val response: HttpResponse = client.get(url)

            // read response body as raw bytes
            val bytes = response.bodyAsChannel()
                .readRemaining()
                .readBytes()

            // get the folder where downloaded files should be saved
            val folder = getDownloadFolder()

            //create the folder if it's not existed
            if (!folder.exists()) {
                folder.mkdirs()
            }

            val fileName = createFileName(url = url,
                contentDisposition = response.headers["Content-Disposition"],
                contentType = response.headers["Content-Type"]
            )

            // combine folder path and filename
            val file = File(folder, fileName)
            // save the downloaded bytes into the file
            file.writeBytes(bytes)

            "Downloaded file saved to: ${file.absolutePath}"


        } catch (e: Exception) {
            "Download error:${e.message}"
        } finally {
            client.close()
        }
    }

    // returns the folder where downloaded files will be saved
    private fun getDownloadFolder(): File {
        val userHome = System.getProperty("user.home")
        return File(userHome, "Desktop/DesktopApiCallerDownloads")
    }

    // create a file name for the downloaded response
    // if server provides a filename
    // filename from url
    // extension from Content-Type
    // generic .bin fallback
    private fun createFileName(
        url: String,
        contentDisposition: String?,
        contentType: String?): String {

        val timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"))

        // try to get filename from Content-Disposition header
        // Content-Disposition: attachment; filename="photo.jpg"
        val fileNameFromHeader = getFileNameFromContentDisposition(contentDisposition)

        if (!fileNameFromHeader.isNullOrBlank()) {
            return "${timestamp}_$fileNameFromHeader"
        }
        // try to get filename from URL.
        val fileNameFromUrl = getFileNameFromUrl(url)

        if (!fileNameFromUrl.isNullOrBlank()) {
            return "${timestamp}_$fileNameFromUrl"
        }

        // if there is no filename use Content-Type
        val extension = extensionFromContentType(contentType)

        // if the app cannot determine the type save as .bin
        return if (extension.isNullOrBlank()) {
            "$timestamp.bin"
        } else {
            "$timestamp.$extension"
            }
        }
    private fun getFileNameFromUrl(url: String): String? {
        return try {
            val path = URL(url).path
            val fileName = path.substringAfterLast("/")

            if (fileName.isNotBlank() && fileName.contains(".")) {
                fileName
            } else {
                null
            }
        }
        catch (e: Exception) {
        null
        }
    }
    private fun getFileNameFromContentDisposition(contentDisposition: String?): String? {
        if (contentDisposition.isNullOrBlank()) {
            return null
        }

        val parts = contentDisposition.split(";")

        for (part in parts) {
            val cleanPart = part.trim()
            if (cleanPart.startsWith("filename=")) {
                return cleanPart
                    .removePrefix("filename=")
                    .trim()
                    .removeSurrounding("\"")
            }
        }
        return null
    }

    private fun extensionFromContentType(contentType: String?): String? {
        if (contentType.isNullOrBlank()) {
            return null
        }

        val cleanType = contentType.lowercase()

        return when {
            cleanType.contains("svg") -> "svg"
            cleanType.contains("png") -> "png"
            cleanType.contains("jpeg") -> "jpg"
            cleanType.contains("jpg") -> "jpg"

            cleanType.contains("json") -> "json"
            cleanType.contains("html") -> "html"
            cleanType.contains("xml") -> "xml"
            cleanType.contains("plain") -> "txt"
            else -> null
        }
    }
}