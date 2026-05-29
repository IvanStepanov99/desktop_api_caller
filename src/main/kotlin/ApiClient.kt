import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*

class ApiClient {
    suspend fun get(url: String): String {
        val client = HttpClient(CIO)

        return try {
            val response: HttpResponse = client.get(url)
            val body = response.bodyAsText()

            """
            Status: ${response.status.value}
            
            $body
            """.trimIndent()
        } catch (e: Exception) {
            "Error: ${e.message}"
        } finally {
            client.close()
        }
    }
}