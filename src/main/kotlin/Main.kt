import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.awt.Button

@Composable
@Preview

fun App() {
    var inputText by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("Output") }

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
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (inputText.isBlank()) {
                        outputText = "Enter an address"
                    } else {
                        outputText = inputText
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = outputText
            )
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
