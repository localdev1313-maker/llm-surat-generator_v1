package com.pussiber.suratgenerator.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pussiber.suratgenerator.ui.theme.IbmPlexMono
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme

enum class StudioDocTab(
    val label: String,
    val shortLabel: String,
    val formatTag: String,
    val icon: ImageVector
) {
    NOTA_DINAS("Nota Dinas", "Nota Dinas", "A4 KEP/868", Icons.Default.Description),
    KAJIAN("Telaahan & KKA", "Kajian", "Contoh 26 / Sesko", Icons.Default.MenuBook),
    LAPJU("Laporan Kemajuan", "Lapju", "A4 Landscape", Icons.Default.Assessment),
    SURAT_UMUM("Surat Umum", "Umum", "A4 Dinas", Icons.Default.MailOutline)
}

enum class StudioBadgeTone { ACCENT, BRASS, SUCCESS, DANGER, NEUTRAL }

@Immutable
data class LivePaperSnapshot(
    val docTab: StudioDocTab = StudioDocTab.NOTA_DINAS,
    val kopUtama: String = "PUSAT KOMANDO OPERASI",
    val kopSub: String = "SATUAN PELAKSANA OPERASI",
    val docTitle: String = "NOTA DINAS",
    val nomor: String = "Nomor B/ND-01/XI/2026/Unit",
    val metaPairs: List<Pair<String, String>> = emptyList(),
    val bodyBlocks: List<String> = emptyList(),
    val signerJabatan: String = "Komandan Satuan Penindak,",
    val signerNama: String = "Budi Santoso, S.E., M.M.",
    val signerPangkat: String = "Kolonel Laut (E) NRP 12345/P",
    val tembusan: List<String> = emptyList(),
    val formatTag: String = "A4 KEP/868"
)

/**
 * Latar meja gambar (drafting desk) berpola titik-titik halus seperti Web Studio.
 */
@Composable
fun DraftingDeskBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val studio = StudioTheme.colors
    Box(
        modifier = modifier
            .background(studio.deskBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepPx = 22.dp.toPx()
            val radiusPx = 1.dp.toPx()
            var y = stepPx / 2f
            while (y < size.height) {
                var x = stepPx / 2f
                while (x < size.width) {
                    drawCircle(
                        color = studio.deskDot,
                        radius = radiusPx,
                        center = Offset(x, y)
                    )
                    x += stepPx
                }
                y += stepPx
            }
        }
        content()
    }
}

/**
 * Kartu bagian arsitektural berbingkai presisi 1.dp (tanpa kartu bersarang, tanpa kicker).
 */
@Composable
fun StudioSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val studio = StudioTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.border),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(studio.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = studio.accentInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trailing != null) {
                    Spacer(Modifier.width(8.dp))
                    trailing()
                }
            }
            HorizontalDivider(color = studio.border.copy(alpha = 0.7f), thickness = 1.dp)
            content()
        }
    }
}

/**
 * Label pil berbingkai presisi (Forest Green / Brass / Success / Danger / Neutral).
 */
@Composable
fun StudioPillBadge(
    text: String,
    tone: StudioBadgeTone = StudioBadgeTone.ACCENT,
    modifier: Modifier = Modifier,
    mono: Boolean = false
) {
    val studio = StudioTheme.colors
    val (bg, border, fg) = when (tone) {
        StudioBadgeTone.ACCENT -> Triple(studio.accentSoft, studio.accentBorder, studio.accentInk)
        StudioBadgeTone.BRASS -> Triple(studio.brassSoft, studio.brassBorder, studio.brass)
        StudioBadgeTone.SUCCESS -> Triple(studio.successSoft, studio.successBorder, studio.success)
        StudioBadgeTone.DANGER -> Triple(studio.dangerSoft, studio.dangerBorder, studio.danger)
        StudioBadgeTone.NEUTRAL -> Triple(studio.surfaceSubtle, studio.border, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            style = if (mono) StudioMonoStyle.copy(fontSize = 11.sp) else MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Kontrol segmen datar beranimasi pegas (setara segmented switch Web Studio).
 */
@Composable
fun <T> StudioSegmentedSelector(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = StudioTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = studio.surfaceSubtle,
        border = BorderStroke(1.dp, studio.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "segBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "segFg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(bg)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Indikator telemetri server real-time (klik untuk tes ulang koneksi).
 */
@Composable
fun ServerTelemetryPill(
    connectionStatus: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = StudioTheme.colors
    val isOnline = connectionStatus?.contains("Terhubung", ignoreCase = true) == true
    val isChecking = connectionStatus?.contains("Menguji", ignoreCase = true) == true
    val isFailed = connectionStatus != null && !isOnline && !isChecking

    val dotColor = when {
        isOnline -> studio.success
        isChecking -> studio.brass
        isFailed -> studio.danger
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = when {
        isOnline -> "Terhubung"
        isChecking -> "Menguji..."
        isFailed -> "Offline"
        else -> "Cek Server"
    }
    val bg = when {
        isOnline -> studio.successSoft
        isChecking -> studio.brassSoft
        isFailed -> studio.dangerSoft
        else -> studio.surfaceSubtle
    }
    val border = when {
        isOnline -> studio.successBorder
        isChecking -> studio.brassBorder
        isFailed -> studio.dangerBorder
        else -> studio.border
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = dotColor
            )
        }
    }
}

/**
 * Batang progres animasi pegas untuk metrik serapan anggaran & progres LAPJU.
 */
@Composable
fun AnimatedStudioMeter(
    label: String,
    valueText: String,
    fraction: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val studio = StudioTheme.colors
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "meterFrac"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = StudioMonoStyle.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(studio.surfaceSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }
    }
}

/**
 * Pratinjau Lembar Kertas A4 Hidup (Live Paper Canvas) bergaya KEP/868 Web Studio.
 * Selalu memakai kertas putih (#FFFFFF) + tinta hitam (#14191F) dengan garis bantu margin opsional.
 */
@Composable
fun LiveA4PaperCard(
    snapshot: LivePaperSnapshot,
    showMarginGuides: Boolean,
    modifier: Modifier = Modifier
) {
    val paperBg = Color(0xFFFFFFFF)
    val paperInk = Color(0xFF14191F)
    val paperMuted = Color(0xFF475569)
    val guideColor = Color(0x661B4332)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(4.dp),
                ambientColor = Color(0x2214191F),
                spotColor = Color(0x2814191F)
            )
            .clip(RoundedCornerShape(4.dp))
            .background(paperBg)
            .border(1.dp, Color(0xFFD5DCE4), RoundedCornerShape(4.dp))
    ) {
        if (showMarginGuides) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val insetL = 22.dp.toPx()
                val insetR = 14.dp.toPx()
                val insetT = 18.dp.toPx()
                val insetB = 14.dp.toPx()
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                drawRect(
                    color = guideColor,
                    topLeft = Offset(insetL, insetT),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - insetL - insetR).coerceAtLeast(0f),
                        height = (size.height - insetT - insetB).coerceAtLeast(0f)
                    ),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = dash)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 14.dp, top = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Kop Nama Badan (kiri atas, simetris rata tengah, garis 0.5pt)
            if (snapshot.kopUtama.isNotBlank() || snapshot.kopSub.isNotBlank()) {
                Column(
                    modifier = Modifier.widthIn(max = 220.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (snapshot.kopUtama.isNotBlank()) {
                        Text(
                            text = snapshot.kopUtama.uppercase(),
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = paperInk,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (snapshot.kopSub.isNotBlank()) {
                        Text(
                            text = snapshot.kopSub.uppercase(),
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = paperInk,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    HorizontalDivider(color = paperInk, thickness = 0.8.dp)
                }
            }

            // 2. Judul Dokumen & Nomor
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = snapshot.docTitle.uppercase(),
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = paperInk,
                    textAlign = TextAlign.Center
                )
                if (snapshot.nomor.isNotBlank()) {
                    Text(
                        text = snapshot.nomor,
                        fontFamily = IbmPlexMono,
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        color = paperInk,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 3. Metadata (Kepada / Dari / Perihal / dll.)
            if (snapshot.metaPairs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    snapshot.metaPairs.forEach { (k, v) ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = k,
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = paperInk,
                                modifier = Modifier.width(64.dp)
                            )
                            Text(
                                text = ": ",
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = paperInk
                            )
                            Text(
                                text = v.ifBlank { "-" },
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = paperInk,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    HorizontalDivider(color = paperInk, thickness = 0.8.dp)
                }
            }

            // 4. Badan Naskah
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                snapshot.bodyBlocks.take(8).forEach { block ->
                    Text(
                        text = block,
                        fontSize = 9.5.sp,
                        lineHeight = 13.5.sp,
                        color = paperInk,
                        textAlign = TextAlign.Justify
                    )
                }
                if (snapshot.bodyBlocks.isEmpty()) {
                    Text(
                        text = "Isi naskah akan muncul langsung saat Anda mengetik di formulir.",
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        color = paperMuted
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // 5. Bagian Bawah: Tembusan (kiri) & Tajuk TTD (kanan)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (snapshot.tembusan.isNotEmpty()) {
                        Text(
                            text = "Tembusan:",
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp,
                            color = paperInk
                        )
                        snapshot.tembusan.take(4).forEachIndexed { idx, item ->
                            Text(
                                text = "${idx + 1}. $item",
                                fontSize = 8.sp,
                                lineHeight = 11.sp,
                                color = paperInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (snapshot.signerJabatan.isNotBlank()) {
                        Text(
                            text = snapshot.signerJabatan,
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp,
                            color = paperInk,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                    if (snapshot.signerNama.isNotBlank()) {
                        Text(
                            text = if (snapshot.signerNama.endsWith(".")) snapshot.signerNama else "${snapshot.signerNama}.",
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = paperInk,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (snapshot.signerPangkat.isNotBlank()) {
                        Text(
                            text = snapshot.signerPangkat,
                            fontFamily = FontFamily.Default,
                            fontSize = 8.sp,
                            lineHeight = 10.5.sp,
                            color = paperMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Item sub-blok yang bersih di dalam kartu (tanpa kartu bersarang, memakai latar halus + border tipis).
 */
@Composable
fun StudioSubContainer(
    modifier: Modifier = Modifier,
    padding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val studio = StudioTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(studio.surfaceSubtle)
            .border(1.dp, studio.border, RoundedCornerShape(10.dp))
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}
