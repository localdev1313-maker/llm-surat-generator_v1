package com.pussiber.suratgenerator.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.DraftUiState
import com.pussiber.suratgenerator.R
import com.pussiber.suratgenerator.data.local.SuratEntity
import com.pussiber.suratgenerator.data.model.*
import com.pussiber.suratgenerator.ui.components.*
import com.pussiber.suratgenerator.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    suratList: List<SuratEntity>,
    onGenerateNotaDinas: (GenerateNotaDinasRequest) -> Unit,
    onGenerateSuratUmum: (GenerateSuratUmumRequest) -> Unit,
    onDraftNotaDinas: (GenerateNotaDinasRequest) -> Unit,
    onDraftSuratUmum: (GenerateSuratUmumRequest) -> Unit,
    onGenerateKajian: (KajianGenerateRequest) -> Unit,
    onDraftKajian: (KajianGenerateRequest) -> Unit,
    onRenderKajianPdf: (KajianRenderPDFRequest) -> Unit,
    onGenerateLapju: (LapjuGenerateRequest) -> Unit,
    onDraftLapju: (LapjuGenerateRequest) -> Unit,
    onSelectSurat: (SuratEntity) -> Unit,
    draftState: DraftUiState?,
    onDraftDismiss: () -> Unit,
    onDraftTextChange: (String) -> Unit,
    serverUrl: String,
    authUsername: String,
    onSaveServerUrl: (String) -> Unit,
    onSaveCredentials: (String, String) -> Unit,
    onTestConnection: (String) -> Unit,
    connectionStatus: String?,
    isLoading: Boolean,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val studio = StudioTheme.colors
    var selectedSection by remember { mutableIntStateOf(0) } // 0: Studio, 1: Arsip, 2: Pengaturan
    var activeDocTab by remember { mutableStateOf(StudioDocTab.NOTA_DINAS) }
    var liveSnapshot by remember { mutableStateOf(LivePaperSnapshot()) }
    var showMarginGuides by remember { mutableStateOf(false) }
    var showPhonePaperSheet by remember { mutableStateOf(false) }
    var showRightInspector by remember { mutableStateOf(true) }

    // Ping status server sekali saat masuk Home agar telemetri langsung hidup
    LaunchedEffect(Unit) {
        if (connectionStatus == null && serverUrl.isNotBlank()) {
            onTestConnection(serverUrl)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 840.dp
        val canShowThreePane = maxWidth >= 1040.dp
        val showThreePane = canShowThreePane && selectedSection == 0 && showRightInspector

        if (isWideLayout) {
            // ═══════════════════════════════════════════════════════
            // WIDE / TABLET / LANDSCAPE: 3-ZONE ARCHITECTURAL STUDIO
            // ═══════════════════════════════════════════════════════
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(studio.deskBg)
            ) {
                // ── ZONE 1: LEFT RAIL (248dp) ──
                StudioLeftRail(
                    selectedSection = selectedSection,
                    onSelectSection = { selectedSection = it },
                    activeDocTab = activeDocTab,
                    onSelectDocTab = {
                        activeDocTab = it
                        selectedSection = 0
                    },
                    archiveCount = suratList.size,
                    connectionStatus = connectionStatus,
                    onPingServer = { onTestConnection(serverUrl) },
                    onLogout = onLogout
                )

                // ── ZONE 2: CENTER WORKSPACE ──
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Top Command Bar
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = when (selectedSection) {
                                            0 -> activeDocTab.label
                                            1 -> "Arsip & Draf Dokumen"
                                            else -> "Pengaturan Sistem"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (selectedSection == 0) {
                                        StudioPillBadge(
                                            text = activeDocTab.formatTag,
                                            tone = StudioBadgeTone.ACCENT,
                                            mono = true
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (selectedSection == 0) {
                                        FilledTonalButton(
                                            onClick = {
                                                if (canShowThreePane) {
                                                    showRightInspector = !showRightInspector
                                                } else {
                                                    showPhonePaperSheet = true
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = if (showThreePane) studio.accentSoft else studio.surfaceSubtle,
                                                contentColor = if (showThreePane) studio.accentInk else MaterialTheme.colorScheme.onSurface
                                            )
                                        ) {
                                            Icon(
                                                Icons.Default.Article,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (showThreePane) "Sembunyikan Kertas" else "Pratinjau Kertas A4",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = studio.border, thickness = 1.dp)
                        }
                    }

                    // Active Content on Drafting Desk
                    DraftingDeskBackground(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        AnimatedContent(
                            targetState = selectedSection,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "wideSection"
                        ) { section ->
                            when (section) {
                                0 -> GenerateScreen(
                                    selectedDocTab = activeDocTab,
                                    onSelectDocTab = { activeDocTab = it },
                                    showCompactDocSwitcher = false,
                                    onSnapshotChange = { liveSnapshot = it },
                                    onGenerateNotaDinas = onGenerateNotaDinas,
                                    onGenerateSuratUmum = onGenerateSuratUmum,
                                    onDraftNotaDinas = onDraftNotaDinas,
                                    onDraftSuratUmum = onDraftSuratUmum,
                                    onGenerateKajian = onGenerateKajian,
                                    onDraftKajian = onDraftKajian,
                                    onRenderKajianPdf = onRenderKajianPdf,
                                    onGenerateLapju = onGenerateLapju,
                                    onDraftLapju = onDraftLapju,
                                    draftState = draftState,
                                    onDraftDismiss = onDraftDismiss,
                                    onDraftTextChange = onDraftTextChange,
                                    isLoading = isLoading
                                )
                                1 -> DraftsScreen(
                                    suratList = suratList,
                                    onSelectSurat = onSelectSurat
                                )
                                else -> SettingsScreen(
                                    serverUrl = serverUrl,
                                    authUsername = authUsername,
                                    onSaveServerUrl = onSaveServerUrl,
                                    onSaveCredentials = onSaveCredentials,
                                    onTestConnection = onTestConnection,
                                    connectionStatus = connectionStatus,
                                    biometricEnabled = biometricEnabled,
                                    onToggleBiometric = onToggleBiometric
                                )
                            }
                        }
                    }
                }

                // ── ZONE 3: RIGHT INSPECTOR RAIL (332dp) — LIVE A4 PAPER ──
                if (showThreePane) {
                    StudioRightPaperRail(
                        snapshot = liveSnapshot,
                        showMarginGuides = showMarginGuides,
                        onToggleMargins = { showMarginGuides = !showMarginGuides }
                    )
                }
            }
        } else {
            // ═══════════════════════════════════════════════════════
            // COMPACT / PHONE: TOP COMMAND HEADER + BOTTOM SHEET A4
            // ═══════════════════════════════════════════════════════
            Scaffold(
                containerColor = studio.deskBg,
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .height(58.dp)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .border(1.dp, studio.accentBorder, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.logo_utama),
                                            contentDescription = "Logo Naskah SSEB-AI",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Naskah",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when (selectedSection) {
                                                0 -> "${activeDocTab.shortLabel} · ${activeDocTab.formatTag}"
                                                1 -> "${suratList.size} dokumen tersimpan"
                                                else -> "Server & Keamanan"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ServerTelemetryPill(
                                        connectionStatus = connectionStatus,
                                        onClick = { onTestConnection(serverUrl) }
                                    )
                                    if (selectedSection == 0) {
                                        IconButton(
                                            onClick = { showPhonePaperSheet = true },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Article,
                                                contentDescription = "Pratinjau Kertas A4",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = onLogout,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = "Keluar",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = studio.border, thickness = 1.dp)
                        }
                    }
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = studio.border, thickness = 1.dp)
                        NavigationBar(
                            containerColor = studio.railBg,
                            contentColor = MaterialTheme.colorScheme.primary,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = selectedSection == 0,
                                onClick = { selectedSection = 0 },
                                icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                                label = {
                                    Text(
                                        "Studio",
                                        fontWeight = if (selectedSection == 0) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = studio.accentInk,
                                    selectedTextColor = studio.accentInk,
                                    indicatorColor = studio.accentSoft,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            NavigationBarItem(
                                selected = selectedSection == 1,
                                onClick = { selectedSection = 1 },
                                icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
                                label = {
                                    Text(
                                        "Arsip",
                                        fontWeight = if (selectedSection == 1) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = studio.accentInk,
                                    selectedTextColor = studio.accentInk,
                                    indicatorColor = studio.accentSoft,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            NavigationBarItem(
                                selected = selectedSection == 2,
                                onClick = { selectedSection = 2 },
                                icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                                label = {
                                    Text(
                                        "Pengaturan",
                                        fontWeight = if (selectedSection == 2) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = studio.accentInk,
                                    selectedTextColor = studio.accentInk,
                                    indicatorColor = studio.accentSoft,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { paddingValues ->
                DraftingDeskBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    AnimatedContent(
                        targetState = selectedSection,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "compactSection"
                    ) { section ->
                        when (section) {
                            0 -> GenerateScreen(
                                selectedDocTab = activeDocTab,
                                onSelectDocTab = { activeDocTab = it },
                                showCompactDocSwitcher = true,
                                onSnapshotChange = { liveSnapshot = it },
                                onGenerateNotaDinas = onGenerateNotaDinas,
                                onGenerateSuratUmum = onGenerateSuratUmum,
                                onDraftNotaDinas = onDraftNotaDinas,
                                onDraftSuratUmum = onDraftSuratUmum,
                                onGenerateKajian = onGenerateKajian,
                                onDraftKajian = onDraftKajian,
                                onRenderKajianPdf = onRenderKajianPdf,
                                onGenerateLapju = onGenerateLapju,
                                onDraftLapju = onDraftLapju,
                                draftState = draftState,
                                onDraftDismiss = onDraftDismiss,
                                onDraftTextChange = onDraftTextChange,
                                isLoading = isLoading
                            )
                            1 -> DraftsScreen(
                                suratList = suratList,
                                onSelectSurat = onSelectSurat
                            )
                            else -> SettingsScreen(
                                serverUrl = serverUrl,
                                authUsername = authUsername,
                                onSaveServerUrl = onSaveServerUrl,
                                onSaveCredentials = onSaveCredentials,
                                onTestConnection = onTestConnection,
                                connectionStatus = connectionStatus,
                                biometricEnabled = biometricEnabled,
                                onToggleBiometric = onToggleBiometric
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Draggable Bottom Sheet: Live A4 Paper Preview (Phone / Medium) ──
    if (showPhonePaperSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhonePaperSheet = false },
            containerColor = studio.railBg,
            dragHandle = { BottomSheetDefaults.DragHandle(color = studio.borderStrong) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pratinjau Kertas A4",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${liveSnapshot.formatTag} · Margin KEP/868 · Arial 12pt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilterChip(
                        selected = showMarginGuides,
                        onClick = { showMarginGuides = !showMarginGuides },
                        label = { Text("Margin", style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.GridOn,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(studio.deskBg)
                        .border(1.dp, studio.border, RoundedCornerShape(12.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    LiveA4PaperCard(
                        snapshot = liveSnapshot,
                        showMarginGuides = showMarginGuides
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioLeftRail(
    selectedSection: Int,
    onSelectSection: (Int) -> Unit,
    activeDocTab: StudioDocTab,
    onSelectDocTab: (StudioDocTab) -> Unit,
    archiveCount: Int,
    connectionStatus: String?,
    onPingServer: () -> Unit,
    onLogout: () -> Unit
) {
    val studio = StudioTheme.colors
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(248.dp)
                .fillMaxHeight()
                .background(studio.railBg)
                .statusBarsPadding()
        ) {
            // Brand Header (54dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_utama),
                        contentDescription = "Logo Naskah",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                Column {
                    Text(
                        text = "Naskah",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Studio SSEB-AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = studio.border, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Template Naskah",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                StudioDocTab.entries.forEach { tab ->
                    val active = selectedSection == 0 && activeDocTab == tab
                    RailItemRow(
                        icon = tab.icon,
                        title = tab.label,
                        subtitle = tab.formatTag,
                        selected = active,
                        onClick = { onSelectDocTab(tab) }
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = studio.border, thickness = 1.dp)
                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Ruang Kerja",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                RailItemRow(
                    icon = Icons.Default.FolderOpen,
                    title = "Arsip & Draf",
                    subtitle = "$archiveCount dokumen",
                    selected = selectedSection == 1,
                    onClick = { onSelectSection(1) }
                )

                RailItemRow(
                    icon = Icons.Default.Tune,
                    title = "Pengaturan",
                    subtitle = "Server & Biometrik",
                    selected = selectedSection == 2,
                    onClick = { onSelectSection(2) }
                )
            }

            HorizontalDivider(color = studio.border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ServerTelemetryPill(
                    connectionStatus = connectionStatus,
                    onClick = onPingServer
                )
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Keluar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        VerticalDivider(color = studio.border, thickness = 1.dp)
    }
}

@Composable
private fun RailItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val studio = StudioTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = if (selected) studio.accentSoft else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, studio.accentBorder) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) studio.accentInk else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) studio.accentInk else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StudioRightPaperRail(
    snapshot: LivePaperSnapshot,
    showMarginGuides: Boolean,
    onToggleMargins: () -> Unit
) {
    val studio = StudioTheme.colors
    Row(modifier = Modifier.fillMaxHeight()) {
        VerticalDivider(color = studio.border, thickness = 1.dp)
        Column(
            modifier = Modifier
                .width(332.dp)
                .fillMaxHeight()
                .background(studio.railBg)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pratinjau Kertas A4",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onToggleMargins,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Default.GridOn,
                        contentDescription = "Tampilkan garis margin",
                        tint = if (showMarginGuides) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(color = studio.border, thickness = 1.dp)

            DraftingDeskBackground(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiveA4PaperCard(
                        snapshot = snapshot,
                        showMarginGuides = showMarginGuides
                    )
                    Text(
                        text = "${snapshot.formatTag} · Margin T 20,3 / R 15,2 / B 12,7 / L 25,4 mm",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}
