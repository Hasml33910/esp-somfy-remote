package com.christophe.espsomfyrts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.christophe.espsomfyrts.ui.SettingsScreen
import com.christophe.espsomfyrts.ui.ShadesScreen
import com.christophe.espsomfyrts.viewmodel.ConnectionState
import com.christophe.espsomfyrts.viewmodel.ShadesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ESPSomfyRemoteApp()
        }
    }
}

private val AppColors = lightColorScheme(
    primary = Color(0xFFB5652E),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF5C5347)
)

@Composable
fun ESPSomfyRemoteApp() {
    MaterialTheme(colorScheme = AppColors) {
        Surface(modifier = Modifier.fillMaxSize()) {
            val viewModel: ShadesViewModel = viewModel()

            val host by viewModel.host.collectAsState()
            val port by viewModel.port.collectAsState()
            val shades by viewModel.shades.collectAsState()
            val groups by viewModel.groups.collectAsState()
            val connectionState by viewModel.connectionState.collectAsState()

            var showSettings by remember { mutableStateOf(true) }
            var hasAutoNavigated by remember { mutableStateOf(false) }

            // La première fois qu'une connexion réussit au lancement de l'appli
            // (adresse déjà enregistrée), on bascule automatiquement sur l'écran
            // des volets. Ensuite, la navigation redevient manuelle.
            LaunchedEffect(connectionState) {
                if (!hasAutoNavigated && connectionState is ConnectionState.Connected) {
                    showSettings = false
                    hasAutoNavigated = true
                }
            }

            if (showSettings) {
                SettingsScreen(
                    initialHost = host,
                    initialPort = port,
                    connectionState = connectionState,
                    onConnect = { h, p -> viewModel.connect(h, p) },
                    onDone = {
                        showSettings = false
                        hasAutoNavigated = true
                    }
                )
            } else {
                ShadesScreen(
                    shades = shades,
                    groups = groups,
                    connectionState = connectionState,
                    onShadeCommand = viewModel::sendShadeCommand,
                    onShadeTarget = viewModel::setShadeTarget,
                    onGroupCommand = viewModel::sendGroupCommand,
                    onOpenSettings = { showSettings = true }
                )
            }
        }
    }
}
