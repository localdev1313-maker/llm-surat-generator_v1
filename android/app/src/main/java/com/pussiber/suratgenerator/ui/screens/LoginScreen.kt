package com.pussiber.suratgenerator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.R
import com.pussiber.suratgenerator.ui.components.DraftingDeskBackground
import com.pussiber.suratgenerator.ui.components.ServerTelemetryPill
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    serverUrl: String,
    connectionStatus: String?,
    onSaveServerUrl: (rawUrl: String, silent: Boolean) -> Boolean,
    onTestConnection: (String) -> Unit,
    onContinue: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val studio = StudioTheme.colors

    var tunnelLink by remember(serverUrl) { mutableStateOf(serverUrl) }

    val isOnline = connectionStatus?.contains("Terhubung", ignoreCase = true) == true
    val isChecking = connectionStatus?.contains("Menguji", ignoreCase = true) == true

    fun saveAndEnterStudio() {
        keyboardController?.hide()
        if (onSaveServerUrl(tunnelLink, true)) {
            onContinue()
        }
    }

    DraftingDeskBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(24.dp))

            // Brand Emblem & Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.5.dp, studio.accentBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_utama),
                        contentDescription = "Logo AI Pembuat Dokumen Offline",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "AI PEMBUAT DOKUMEN OFFLINE",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Seluruh Dokumen dan Informasi Dikerjakan Secara Offline",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )
            }

            // AI-Tunnel-Link Connection Card (Tanpa Login Username/Password)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, studio.border),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Koneksi AI-Tunnel-Link",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ServerTelemetryPill(
                            connectionStatus = connectionStatus,
                            onClick = {
                                keyboardController?.hide()
                                onTestConnection(tunnelLink)
                            }
                        )
                    }

                    HorizontalDivider(color = studio.border)

                    OutlinedTextField(
                        value = tunnelLink,
                        onValueChange = { tunnelLink = it },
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
                            if (tunnelLink.isNotEmpty()) {
                                IconButton(onClick = { tunnelLink = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Bersihkan tautan")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                onTestConnection(tunnelLink)
                            }
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            onTestConnection(tunnelLink)
                        },
                        enabled = !isChecking && tunnelLink.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, studio.borderStrong),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Menguji Koneksi...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Icon(
                                Icons.Default.NetworkCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("AI-Tunnel-Link Test Connection", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    AnimatedVisibility(visible = connectionStatus != null) {
                        connectionStatus?.let { statusMsg ->
                            val bg = when {
                                isOnline -> studio.successSoft
                                isChecking -> studio.brassSoft
                                else -> studio.dangerSoft
                            }
                            val bdr = when {
                                isOnline -> studio.successBorder
                                isChecking -> studio.brassBorder
                                else -> studio.dangerBorder
                            }
                            val fg = when {
                                isOnline -> studio.success
                                isChecking -> studio.brass
                                else -> studio.danger
                            }
                            val icon = when {
                                isOnline -> Icons.Default.CheckCircle
                                isChecking -> Icons.Default.Sync
                                else -> Icons.Default.ErrorOutline
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, bdr),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        tint = fg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = statusMsg,
                                        color = fg,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { saveAndEnterStudio() },
                        enabled = tunnelLink.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Simpan & Masuk Studio", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
