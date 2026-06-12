import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

    @Composable
    fun ApiCallerScreen() {
        var inputText by remember { mutableStateOf("") }
        var outputText by remember { mutableStateOf("Output") }
        var statusText by remember { mutableStateOf("Status: Ready") }
        var isLoading by remember { mutableStateOf(false) }

        val apiClient = ApiClient()
        val outputScrollState = rememberScrollState()
        val scope = rememberCoroutineScope()
        val saveResponse = SaveResponse()
        val fileDownloader = FileDownloader()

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
                            statusText = "Status: Empty input"
                        } else {
                            scope.launch {
                                isLoading = true
                                statusText = "Status: Downloading file..."

                                try {
                                    outputText = fileDownloader.downloadFile(inputText)
                                    statusText = "Status: File downloaded"
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Download")
                }


                Button(
                    onClick = {
                        if (outputText.equals("Enter an address")) {
                            outputText = "Enter an address"
                        } else {
                            statusText = saveResponse.saveResponseOutputToFile(outputText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Response")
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
