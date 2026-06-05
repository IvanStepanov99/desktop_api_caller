import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SaveResponse {
    fun saveResponseOutputToFile(outputText: String): String {
        return try {
            val timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"))

            val fileName = "$timestamp.txt"

            val file = File(fileName)
            file.writeText(outputText)

            "Downloaded to: ${file.absolutePath}"
        } catch (e: Exception) {
            "Error saving file: ${e.message}"
        }
    }
}