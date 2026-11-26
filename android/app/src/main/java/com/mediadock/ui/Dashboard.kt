package com.mediadock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediadock.viewmodel.DashboardViewModel
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dashboard(vm: DashboardViewModel = viewModel()) {
    var tab by remember { mutableStateOf("Overview") }
    var url by remember { mutableStateOf("http://127.0.0.1:8765") }
    var token by remember { mutableStateOf("CHANGE_ME") }
    val status = vm.status
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column {
                    Text("MediaDock")
                    Text("Personal music infrastructure", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } },
                actions = { IconButton(onClick = { vm.refresh() }) { Icon(Icons.Default.Refresh, "Refresh") } }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("Overview", "Services", "Logs", "Settings").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item; if (item == "Logs") vm.loadLogs() },
                        icon = { Icon(when(item) {
                            "Overview" -> Icons.Default.Dashboard
                            "Services" -> Icons.Default.Tune
                            "Logs" -> Icons.Default.Terminal
                            else -> Icons.Default.Settings
                        }, item) },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (tab) {
                "Overview" -> {
                    Card {
                        Column(Modifier.padding(18.dp)) {
                            Text("PRIMARY SERVER", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(if (status == null) "Not connected" else "Agent reachable",
                                style = MaterialTheme.typography.headlineSmall)
                            Text(vm.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { vm.refresh() }, enabled = !vm.busy) { Text("Check server") }
                        }
                    }
                    ServiceCard("Navidrome", "Music streaming · port 4533",
                        status?.optJSONObject("services")?.optString("navidrome", "unknown") ?: "unknown")
                    ServiceCard("MEGA / rclone", "Cloud music library",
                        status?.optJSONObject("services")?.optString("mega", "unknown") ?: "unknown")
                    ServiceCard("Serveo", "Public music endpoint",
                        status?.optJSONObject("services")?.optString("serveo", "unknown") ?: "unknown")
                    Text("Use Services to control processes. Status is reported by the Termux agent.")
                }
                "Services" -> {
                    Text("Service controls", style = MaterialTheme.typography.headlineSmall)
                    ControlCard("Navidrome", "navidrome", vm)
                    ControlCard("MEGA / rclone", "mega", vm)
                    ControlCard("Serveo tunnel", "serveo", vm)
                    Text("Only allowlisted actions are accepted by the agent.")
                }
                "Logs" -> {
                    Text("Recent logs", style = MaterialTheme.typography.headlineSmall)
                    OutlinedButton(onClick = { vm.loadLogs() }) { Text("Refresh logs") }
                    Card { Text(vm.logs.ifBlank { "No logs loaded" }, Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall) }
                }
                else -> {
                    Text("Connection settings", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(url, { url = it }, label = { Text("Agent URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(token, { token = it }, label = { Text("Bearer token") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { vm.configure(url, token) }) { Text("Save / connect") }
                    Text("Local URL: http://127.0.0.1:8765\nRemote URL: your phone's Tailscale IP and port 8765.",
                        style = MaterialTheme.typography.bodySmall)
                    Text("Do not use your public Serveo music hostname for this management API.",
                        color = MaterialTheme.colorScheme.error)
                }
            }
            Text(vm.message, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable private fun ServiceCard(name: String, detail: String, state: String) {
    Card {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(name, style = MaterialTheme.typography.titleMedium); Text(detail, style = MaterialTheme.typography.bodySmall) }
            AssistChip(onClick = {}, label = { Text(state) })
        }
    }
}

@Composable private fun ControlCard(name: String, service: String, vm: DashboardViewModel) {
    Card {
        Column(Modifier.padding(14.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.action(service, "start") }) { Text("Start") }
                OutlinedButton(onClick = { vm.action(service, "stop") }) { Text("Stop") }
                OutlinedButton(onClick = { vm.action(service, "restart") }) { Text("Restart") }
            }
        }
    }
}
