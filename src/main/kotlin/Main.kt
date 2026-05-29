import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.launch



@Composable
@Preview

fun App() {
    var inputText by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("Output") }
    var statusText by remember { mutableStateOf("Status: Ready") }
    val apiClient = ApiClient()

    val outputScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()


    MaterialTheme {
        Column(
            modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

        ){
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (inputText.isBlank()) {
                        outputText = "Enter an address"
                    } else {
                        scope.launch {
                            statusText = "Status: Loading"
                            outputText = "Sending request"

                            outputText = apiClient.get(inputText)

                            statusText = "Status: Submitted"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }

            Button(
                onClick = {
                    if (inputText.isBlank()) {
                        outputText = "Enter an address"
                    } else {
                        scope.launch {
                            statusText = "Status: Loading"
                            outputText = "Sending request"

                            outputText = apiClient.get(inputText)

                            statusText = "Status: Submitted"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Download")
            }

            Button(
                onClick = {
                    inputText = ""
                    outputText = ""

                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear")
            }
            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                elevation = 4.dp,
                color = Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .verticalScroll(outputScrollState)
                ) {
                    Text(
                        text = outputText,
                        color = Color(0xFFE0E0E0),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Desktop API Caller"
    ) {
        App()
    }
}
