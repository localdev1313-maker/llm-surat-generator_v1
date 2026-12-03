package com.pussiber.suratgenerator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.data.local.SuratEntity
import com.pussiber.suratgenerator.ui.components.StudioBadgeTone
import com.pussiber.suratgenerator.ui.components.StudioPillBadge
import com.pussiber.suratgenerator.ui.components.StudioSegmentedSelector
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DraftsScreen(
    suratList: List<SuratEntity>,
    onSelectSurat: (SuratEntity) -> Unit
) {
    val studio = StudioTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") }

    val filteredList = remember(suratList, searchQuery, filterType) {
        suratList.filter { s ->
            val matchType = when (filterType) {
                "ND" -> s.jenisSurat.contains("nota", ignoreCase = true)
                "KAJIAN" -> s.jenisSurat.contains("kajian", ignoreCase = true) ||
                    s.jenisSurat.contains("telaah", ignoreCase = true) ||
                    s.jenisSurat.contains("kka", ignoreCase = true)
                "LAPJU" -> s.jenisSurat.contains("lapju", ignoreCase = true)
                else -> true
            }
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                s.perihal.contains(q, ignoreCase = true) ||
                s.kepada.contains(q, ignoreCase = true) ||
                s.dari.contains(q, ignoreCase = true)
            matchType && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Filter Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, studio.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari perihal, penerima, atau pengirim...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Bersihkan")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                StudioSegmentedSelector(
                    options = listOf(
                        "ALL" to "Semua (${suratList.size})",
                        "ND" to "Nota Dinas",
                        "KAJIAN" to "Kajian",
                        "LAPJU" to "Lapju"
                    ),
                    selected = filterType,
                    onSelect = { filterType = it }
                )
            }
        }

        if (filteredList.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, studio.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(studio.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                tint = studio.accentInk
                            )
                        }
                        Text(
                            text = if (suratList.isEmpty()) "Belum ada arsip dokumen" else "Tidak ada dokumen yang cocok",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (suratList.isEmpty()) {
                                "Dokumen yang dicetak dari Studio akan otomatis tersimpan di arsip terenkripsi."
                            } else {
                                "Coba ubah kata kunci pencarian atau pilih kategori lain."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredList, key = { it.id }) { surat ->
                    SuratItemCard(surat = surat, onClick = { onSelectSurat(surat) })
                }
            }
        }
    }
}

@Composable
fun SuratItemCard(
    surat: SuratEntity,
    onClick: () -> Unit
) {
    val studio = StudioTheme.colors
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()) }
    val dateStr = dateFormat.format(Date(surat.tanggalBuat))

    val (typeLabel, tone) = when {
        surat.jenisSurat.contains("nota", ignoreCase = true) -> "Nota Dinas" to StudioBadgeTone.ACCENT
        surat.jenisSurat.contains("lapju", ignoreCase = true) -> "LAPJU" to StudioBadgeTone.SUCCESS
        surat.jenisSurat.contains("kajian", ignoreCase = true) ||
            surat.jenisSurat.contains("telaah", ignoreCase = true) ||
            surat.jenisSurat.contains("kka", ignoreCase = true) -> "Kajian" to StudioBadgeTone.BRASS
        else -> "Surat Umum" to StudioBadgeTone.NEUTRAL
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, studio.border),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(studio.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = studio.accentInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StudioPillBadge(text = typeLabel, tone = tone)
                    Text(
                        text = dateStr,
                        style = StudioMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = surat.perihal,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Kepada: ${surat.kepada}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
