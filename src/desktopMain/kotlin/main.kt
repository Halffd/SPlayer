import androidx.compose.ui.unit.dp
import com.example.splayer.App
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "SPlayer",
        state = WindowState(
            size = androidx.compose.ui.window.WindowSize(800.dp, 600.dp),
            position = WindowPosition.Aligned(Alignment.Center)
        )
    ) {
        App()
    }
}