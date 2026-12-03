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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.ui.components.ServerTelemetryPill
import com.pussiber.suratgenerator.ui.components.StudioSectionCard
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    serverUrl: String,
    authUsername: String,
    onSaveServerUrl: (String) -> Unit,
    onSaveCredentials: (String, String) -> Unit,
    onTestConnection: (String) -> Unit,
    connectionStatus: String?,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit
) {
    val studio = StudioTheme.colors
    var urlInput by remember { mutableStateOf(serverUrl) }
    var userInput by remember { mutableStateOf(authUsername) }
    var passwordInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Konfigurasi Server ──
        StudioSectionCard(
            title = "Server Backend Intranet",
            icon = Icons.Default.Dns,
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
                label = { Text("URL Server Backend") },
                placeholder = { Text("http://192.168.1.100:8001") },
                textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (!urlInput.trim().startsWith("https://", ignoreCase = true)) {
                Surface(
                    color = studio.brassSoft,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, studio.brassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = studio.brass,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = "Koneksi HTTP tanpa enkripsi: kredensial dan isi naskah dapat disadap di jaringan bersama. Gunakan HTTPS / Cloudflare Tunnel untuk keamanan penuh.",
                            style = MaterialTheme.typography.bodySmall,
                            color = studio.brass
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSaveServerUrl(urlInput) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Simpan URL")
                }
                OutlinedButton(
                    onClick = { onTestConnection(urlInput) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, studio.borderStrong),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tes Koneksi")
                }
            }

            if (connectionStatus != null) {
                Text(
                    text = connectionStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Kredensial Basic Auth ──
        StudioSectionCard(
            title = "Kredensial Server (Basic Auth)",
            icon = Icons.Default.Key
        ) {
            Text(
                text = "Dilampirkan otomatis ke setiap request. Kosongkan bila server tidak mengaktifkan autentikasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text(if (passwordInput.isBlank()) "Password (tidak berubah bila kosong)" else "Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSaveCredentials(userInput, passwordInput) },
                enabled = userInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Simpan Kredensial")
            }
        }

        // ── Kunci Biometrik ──
        StudioSectionCard(
            title = "Keamanan & Akses Biometrik",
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
                        text = "Meminta verifikasi sidik jari, wajah, atau PIN perangkat sebelum masuk arsip naskah.",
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
