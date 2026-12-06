package com.pussiber.suratgenerator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.ui.components.ServerTelemetryPill
import com.pussiber.suratgenerator.ui.components.StudioSectionCard
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    serverUrl: String,
    onSaveServerUrl: (String) -> Unit,
    onTestConnection: (String) -> Unit,
    connectionStatus: String?,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit
) {
    val studio = StudioTheme.colors
    var urlInput by remember(serverUrl) { mutableStateOf(serverUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Konfigurasi AI-Tunnel-Link ──
        StudioSectionCard(
            title = "Konfigurasi AI-Tunnel-Link",
            icon = Icons.Default.Link,
            trailing = {
                ServerTelemetryPill(
                    connectionStatus = connectionStatus,
                    onClick = { onTestConnection(urlInput) }
                )
            }
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("AI-Tunnel-Link") },
                placeholder = { Text("https://nama-tunnel.trycloudflare.com") },
                textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                leadingIcon = {
                    Icon(
                        Icons.Default.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (urlInput.isNotEmpty()) {
                        IconButton(onClick = { urlInput = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Bersihkan tautan")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { onTestConnection(urlInput) },
                enabled = urlInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, studio.borderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("AI-Tunnel-Link Test Connection", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = { onSaveServerUrl(urlInput) },
                enabled = urlInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Simpan AI-Tunnel-Link", fontWeight = FontWeight.SemiBold)
            }

            if (connectionStatus != null) {
                Text(
                    text = connectionStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Kunci Biometrik Perangkat (Opsional) ──
        StudioSectionCard(
            title = "Keamanan Perangkat Lokal",
            icon = Icons.Default.Fingerprint
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kunci Biometrik Saat Dibuka",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Meminta sidik jari, wajah, atau PIN HP sebelum membuka arsip lokal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = biometricEnabled,
                    onCheckedChange = onToggleBiometric
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
