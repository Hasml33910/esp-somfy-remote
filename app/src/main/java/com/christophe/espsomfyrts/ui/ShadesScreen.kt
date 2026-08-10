package com.christophe.espsomfyrts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.christophe.espsomfyrts.model.Group
import com.christophe.espsomfyrts.model.Shade
import com.christophe.espsomfyrts.viewmodel.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShadesScreen(
    shades: List<Shade>,
    groups: List<Group>,
    connectionState: ConnectionState,
    onShadeCommand: (Int, String) -> Unit,
    onShadeTarget: (Int, Int) -> Unit,
    onGroupCommand: (Int, String) -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes volets") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Paramètres")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (connectionState is ConnectionState.Error) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Connexion perdue : ${connectionState.message}",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (groups.isNotEmpty()) {
                    item { Text("Groupes", style = MaterialTheme.typography.titleMedium) }
                    items(groups, key = { "group-${it.groupId}" }) { group ->
                        GroupCard(group = group, onCommand = { cmd -> onGroupCommand(group.groupId, cmd) })
                    }
                }

                item { Text("Volets", style = MaterialTheme.typography.titleMedium) }
                items(shades, key = { "shade-${it.shadeId}" }) { shade ->
                    ShadeCard(
                        shade = shade,
                        onCommand = { cmd -> onShadeCommand(shade.shadeId, cmd) },
                        onTarget = { pos -> onShadeTarget(shade.shadeId, pos) }
                    )
                }

                if (shades.isEmpty() && groups.isEmpty()) {
                    item {
                        Text(
                            "Aucun volet détecté pour l'instant. Vérifie la connexion dans les paramètres.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShadeCard(
    shade: Shade,
    onCommand: (String) -> Unit,
    onTarget: (Int) -> Unit
) {
    var sliderPosition by remember(shade.shadeId) { mutableStateOf(shade.position.toFloat()) }
    var isDragging by remember(shade.shadeId) { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(shade.name, style = MaterialTheme.typography.titleMedium)
                Text("${shade.position}%", style = MaterialTheme.typography.bodyMedium)
            }

            Slider(
                value = if (isDragging) sliderPosition else shade.position.toFloat(),
                onValueChange = {
                    isDragging = true
                    sliderPosition = it
                },
                onValueChangeFinished = {
                    isDragging = false
                    onTarget(sliderPosition.toInt())
                },
                valueRange = 0f..100f
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { onCommand("up") }) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Ouvrir")
                }
                IconButton(onClick = { onCommand("my") }) {
                    Icon(Icons.Filled.Star, contentDescription = "Ma position / Stop")
                }
                IconButton(onClick = { onCommand("down") }) {
                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Fermer")
                }
            }
        }
    }
}

@Composable
fun GroupCard(
    group: Group,
    onCommand: (String) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(group.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${group.linkedShades.size} volet(s)",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { onCommand("up") }) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Ouvrir tout")
                }
                IconButton(onClick = { onCommand("my") }) {
                    Icon(Icons.Filled.Star, contentDescription = "Position favorite")
                }
                IconButton(onClick = { onCommand("down") }) {
                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Fermer tout")
                }
            }
        }
    }
}
