package com.pussiber.suratgenerator.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pussiber.suratgenerator.DraftType
import com.pussiber.suratgenerator.DraftUiState
import com.pussiber.suratgenerator.data.model.*
import com.pussiber.suratgenerator.ui.common.rememberSttController
import com.pussiber.suratgenerator.ui.components.*
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme
import java.util.Calendar

class PoinItemState(
    initialText: String = "",
    val subPoinList: SnapshotStateList<String> = mutableStateListOf()
) {
    var text by mutableStateOf(initialText)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateScreen(
    selectedDocTab: StudioDocTab = StudioDocTab.NOTA_DINAS,
    onSelectDocTab: (StudioDocTab) -> Unit = {},
    showCompactDocSwitcher: Boolean = true,
    onSnapshotChange: (LivePaperSnapshot) -> Unit = {},
    onGenerateNotaDinas: (GenerateNotaDinasRequest) -> Unit,
    onGenerateSuratUmum: (GenerateSuratUmumRequest) -> Unit,
    onDraftNotaDinas: (GenerateNotaDinasRequest) -> Unit = {},
    onDraftSuratUmum: (GenerateSuratUmumRequest) -> Unit = {},
    onGenerateKajian: (KajianGenerateRequest) -> Unit = {},
    onDraftKajian: (KajianGenerateRequest) -> Unit = {},
    onRenderKajianPdf: (KajianRenderPDFRequest) -> Unit = {},
    onGenerateLapju: (LapjuGenerateRequest) -> Unit = {},
    onDraftLapju: (LapjuGenerateRequest) -> Unit = {},
    draftState: DraftUiState? = null,
    onDraftDismiss: () -> Unit = {},
    onDraftTextChange: (String) -> Unit = {},
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    val studio = StudioTheme.colors

    // Form State Nota Dinas
    var kopUtama by remember { mutableStateOf("PUSAT KOMANDO OPERASI") }
    var kopSub by remember { mutableStateOf("SATUAN PELAKSANA OPERASI") }
    var nomorSurat by remember { mutableStateOf("") }
    var kepada by remember { mutableStateOf("Kepala Pusat Komando Operasi") }
    var dari by remember { mutableStateOf("Kadiv Operasional") }
    var perihal by remember { mutableStateOf("Laporan Kesiapsiagaan Tim Tanggap Insiden Operasional") }
    var dasar by remember {
        mutableStateOf(
            "Keputusan Panglima TNI Nomor KEP/868/IX/2022 tentang Petunjuk Tata Tulis Militer\n" +
                "Surat Perintah Kasal Nomor Sprin/100/I/2025 tanggal 10 Januari 2025"
        )
    }
    var namaPejabat by remember { mutableStateOf("Budi Santoso, S.E., M.M.") }
    var jabatanPejabat by remember { mutableStateOf("Komandan Satuan Penindak") }
    var pangkatPejabat by remember { mutableStateOf("Kolonel Laut (E) NRP 12345/P") }
    var jenisPenutup by remember { mutableStateOf("perhatian") }

    val isiPoinList = remember {
        mutableStateListOf<PoinItemState>().apply {
            add(PoinItemState("Sehubungan dasar tersebut di atas, dilaporkan bahwa kesiapsiagaan operasional pemantauan sistem wilayah pertahanan berada dalam status siaga penuh selama 24/7."))
        }
    }

    val tembusanList = remember {
        mutableStateListOf("Kepala Pusat Komando Operasi", "Wakil Kepala Pusat Komando Operasi")
    }

    // Form State Surat Umum
    var jenisSurat by remember { mutableStateOf("resmi") }
    var namaPengirim by remember { mutableStateOf("") }
    var alamatPengirim by remember { mutableStateOf("") }
    var namaPenerima by remember { mutableStateOf("") }
    var alamatPenerima by remember { mutableStateOf("") }
    var perihalSurat by remember { mutableStateOf("") }
    var isiRingkasSurat by remember { mutableStateOf("") }

    // Sinkronkan pratinjau Kertas A4 untuk Nota Dinas & Surat Umum
    val ndPointsSnapshot = isiPoinList.map { it.text to it.subPoinList.toList() }
    val tembusanSnapshot = tembusanList.toList()
    LaunchedEffect(
        selectedDocTab, kopUtama, kopSub, nomorSurat, kepada, dari, perihal, dasar,
        namaPejabat, jabatanPejabat, pangkatPejabat, jenisPenutup, ndPointsSnapshot, tembusanSnapshot,
        namaPengirim, alamatPengirim, namaPenerima, alamatPenerima, perihalSurat, isiRingkasSurat
    ) {
        if (selectedDocTab == StudioDocTab.NOTA_DINAS) {
            val dasarLines = dasar.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val body = mutableListOf<String>()
            if (dasarLines.isNotEmpty()) {
                val dText = dasarLines.mapIndexed { i, d -> "${'a' + i}. $d" }.joinToString("\n")
                body.add("1. Dasar:\n$dText")
            }
            ndPointsSnapshot.forEachIndexed { idx, (teks, subs) ->
                val clean = teks.trim()
                if (clean.isNotEmpty()) {
                    val subBlock = if (subs.any { it.isNotBlank() }) {
                        "\n" + subs.filter { it.isNotBlank() }.mapIndexed { j, s -> "   ${'a' + j}. $s" }.joinToString("\n")
                    } else ""
                    body.add("${idx + 2}. $clean$subBlock")
                }
            }
            val penutupNo = ndPointsSnapshot.size + 2
            val penutupText = if (jenisPenutup == "periksa") {
                "Demikian mohon menjadi periksa."
            } else {
                "Demikian disampaikan mohon menjadi perhatian."
            }
            body.add("$penutupNo. $penutupText")

            onSnapshotChange(
                LivePaperSnapshot(
                    docTab = StudioDocTab.NOTA_DINAS,
                    kopUtama = kopUtama,
                    kopSub = kopSub,
                    docTitle = "NOTA DINAS",
                    nomor = "Nomor ${nomorSurat.ifBlank { "B/ND-01/XI/2026/Unit" }}",
                    metaPairs = listOf(
                        "Kepada Yth" to kepada,
                        "Dari" to dari,
                        "Perihal" to perihal
                    ),
                    bodyBlocks = body,
                    signerJabatan = if (jabatanPejabat.endsWith(",")) jabatanPejabat else "$jabatanPejabat,",
                    signerNama = namaPejabat,
                    signerPangkat = pangkatPejabat,
                    tembusan = tembusanSnapshot.filter { it.isNotBlank() },
                    formatTag = StudioDocTab.NOTA_DINAS.formatTag
                )
            )
        } else if (selectedDocTab == StudioDocTab.SURAT_UMUM) {
            onSnapshotChange(
                LivePaperSnapshot(
                    docTab = StudioDocTab.SURAT_UMUM,
                    kopUtama = namaPengirim.ifBlank { "SURAT DINAS UMUM" },
                    kopSub = alamatPengirim,
                    docTitle = "SURAT RESMI",
                    nomor = "",
                    metaPairs = listOf(
                        "Kepada" to namaPenerima.ifBlank { "-" },
                        "Alamat" to alamatPenerima.ifBlank { "-" },
                        "Perihal" to perihalSurat.ifBlank { "-" }
                    ),
                    bodyBlocks = listOfNotNull(isiRingkasSurat.takeIf { it.isNotBlank() }),
                    signerJabatan = "Hormat kami,",
                    signerNama = namaPengirim.ifBlank { "-" },
                    signerPangkat = "",
                    tembusan = emptyList(),
                    formatTag = StudioDocTab.SURAT_UMUM.formatTag
                )
            )
        }
    }

    val ds = draftState
    val isDraftLoading = ds?.isLoading == true
    val isNotaDinasDraft = ds?.type == DraftType.NOTA_DINAS
    val previewDraftText = ds?.text.orEmpty()
    val showEditPreviewDialog = ds != null && !ds.dismissed &&
        (ds.type == DraftType.NOTA_DINAS || ds.type == DraftType.SURAT_UMUM)

    val stt = rememberSttController(
        onUnsupported = { Toast.makeText(context, "Speech-to-Text tidak didukung pada perangkat ini", Toast.LENGTH_SHORT).show() }
    )

    fun generateAutoNomorND() {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val monthRoman = arrayOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")[cal.get(Calendar.MONTH)]
        nomorSurat = "B/ND-01/$monthRoman/$year/Unit"
    }

    val subPoinPrefixRegex = remember { Regex("""^([a-zA-Z][.)]|[-*•])\s+""") }
    val mainNumPrefixRegex = remember { Regex("""^\d+[.)]\s*""") }

    fun parseSinglePoinBlock(rawBlock: String, extraSubs: List<String> = emptyList()): PoinNotaDinasModel? {
        val lines = rawBlock.replace("\r", "").lines().map { it.trim() }.filter { it.isNotEmpty() }
        val mainLines = mutableListOf<String>()
        val parsedSubs = mutableListOf<String>()
        var inSubs = false
        for (line in lines) {
            if (subPoinPrefixRegex.containsMatchIn(line)) {
                inSubs = true
                val cleaned = line.replaceFirst(subPoinPrefixRegex, "").trim()
                if (cleaned.isNotEmpty()) parsedSubs.add(cleaned)
            } else if (!inSubs) {
                mainLines.add(line)
            } else {
                // Baris lanjutan sub-poin sebelumnya
                if (parsedSubs.isNotEmpty()) {
                    parsedSubs[parsedSubs.lastIndex] = "${parsedSubs.last()} $line"
                } else {
                    mainLines.add(line)
                }
            }
        }
        extraSubs.map { it.trim() }.filter { it.isNotEmpty() }.forEach { s ->
            val cleaned = s.replaceFirst(subPoinPrefixRegex, "").trim()
            if (cleaned.isNotEmpty()) parsedSubs.add(cleaned)
        }
        val mainText = mainLines.joinToString(" ").replaceFirst(mainNumPrefixRegex, "").trim()
        if (mainText.isEmpty() && parsedSubs.isEmpty()) return null
        return PoinNotaDinasModel(
            teks = mainText.ifBlank { "Rincian sebagai berikut:" },
            subPoin = parsedSubs.ifEmpty { null }
        )
    }

    fun parseDraftTextToPoinList(draftText: String): List<PoinNotaDinasModel> {
        return draftText
            .replace("\r", "")
            .split(Regex("""\n\s*\n+"""))
            .mapNotNull { block -> parseSinglePoinBlock(block) }
    }

    fun buildNotaDinasRequest(
        customText: String? = null,
        isiCustom: List<PoinNotaDinasModel>? = null,
        useFormAsCustom: Boolean = false
    ): GenerateNotaDinasRequest {
        val formattedPoints = isiPoinList.mapNotNull { item ->
            parseSinglePoinBlock(item.text, item.subPoinList.toList())
        }
        val cleanTembusan = tembusanList.filter { it.isNotBlank() }.ifEmpty { null }
        val resolvedIsiCustom = isiCustom ?: if (useFormAsCustom) formattedPoints.ifEmpty { null } else null

        return GenerateNotaDinasRequest(
            kopUtama = kopUtama,
            kopSub = kopSub,
            nomorSurat = nomorSurat.ifBlank { "B/ND-01/XI/2026/Unit" },
            kepada = kepada,
            dari = dari,
            perihal = perihal,
            dasar = dasar,
            namaPejabat = namaPejabat,
            jabatanPejabat = jabatanPejabat,
            pangkatPejabat = pangkatPejabat.ifBlank { null },
            tembusan = cleanTembusan,
            jenisPenutup = jenisPenutup,
            isiRingkas = formattedPoints,
            isiCustomList = resolvedIsiCustom,
            kontenCustom = if (resolvedIsiCustom != null) null else customText
        )
    }

    fun buildSuratUmumRequest(customText: String? = null): GenerateSuratUmumRequest {
        return GenerateSuratUmumRequest(
            jenisSurat = jenisSurat,
            namaPengirim = namaPengirim,
            alamatPengirim = alamatPengirim,
            namaPenerima = namaPenerima,
            alamatPenerima = alamatPenerima,
            perihal = perihalSurat,
            isiRingkas = isiRingkasSurat,
            kontenCustom = customText
        )
    }

    // ── DIALOG PRATINJAU & EDIT REDAKSI ──
    if (showEditPreviewDialog) {
        Dialog(
            onDismissRequest = onDraftDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.borderStrong),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.84f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Editor Redaksi Naskah",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Koreksi redaksi sebelum dicetak ke PDF resmi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDraftDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                        }
                    }

                    HorizontalDivider(color = studio.border, modifier = Modifier.padding(vertical = 10.dp))

                    if (isDraftLoading) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(12.dp))
                                Text("AI sedang menyusun draf naskah...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = previewDraftText,
                            onValueChange = onDraftTextChange,
                            label = { Text("Teks Naskah Dinas") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDraftDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, studio.borderStrong)
                        ) {
                            Text("Batal")
                        }

                        Button(
                            onClick = {
                                onDraftDismiss()
                                if (isNotaDinasDraft) {
                                    val isiCustom = parseDraftTextToPoinList(previewDraftText)
                                    onGenerateNotaDinas(
                                        buildNotaDinasRequest(isiCustom = isiCustom.ifEmpty { null })
                                    )
                                } else {
                                    onGenerateSuratUmum(buildSuratUmumRequest(customText = previewDraftText))
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !isDraftLoading && !isLoading &&
                                previewDraftText.isNotBlank() && !previewDraftText.startsWith("⚠️")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan & Cetak PDF", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // ── MAIN VIEWPORT ──
    Column(modifier = Modifier.fillMaxSize()) {
        if (showCompactDocSwitcher) {
            Surface(
                color = studio.railBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        StudioSegmentedSelector(
                            options = StudioDocTab.entries.map { it to it.shortLabel },
                            selected = selectedDocTab,
                            onSelect = onSelectDocTab
                        )
                    }
                    HorizontalDivider(color = studio.border, thickness = 1.dp)
                }
            }
        }

        AnimatedContent(
            targetState = selectedDocTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
            label = "docTabContent",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { tab ->
            when (tab) {
                StudioDocTab.NOTA_DINAS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StudioSectionCard(
                            title = "Kop & Penomoran Naskah",
                            icon = Icons.Default.Tag,
                            trailing = {
                                StudioPillBadge(text = "KEP/868", tone = StudioBadgeTone.ACCENT, mono = true)
                            }
                        ) {
                            OutlinedTextField(
                                value = kopUtama,
                                onValueChange = { kopUtama = it },
                                label = { Text("Kop Utama Satuan") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = kopSub,
                                onValueChange = { kopSub = it },
                                label = { Text("Kop Sub Satuan / Divisi") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = nomorSurat,
                                    onValueChange = { nomorSurat = it },
                                    label = { Text("Nomor Nota Dinas") },
                                    placeholder = { Text("B/ND-01/XI/2026/Unit") },
                                    textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalButton(
                                    onClick = { generateAutoNomorND() },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = studio.accentSoft,
                                        contentColor = studio.accentInk
                                    )
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Auto", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        StudioSectionCard(
                            title = "Pejabat & Perihal",
                            icon = Icons.Default.PersonOutline
                        ) {
                            OutlinedTextField(
                                value = kepada,
                                onValueChange = { kepada = it },
                                label = { Text("Kepada (Yth.)") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = dari,
                                onValueChange = { dari = it },
                                label = { Text("Dari") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = perihal,
                                onValueChange = { perihal = it },
                                label = { Text("Perihal Nota Dinas") },
                                shape = RoundedCornerShape(10.dp),
                                trailingIcon = {
                                    IconButton(onClick = { stt.launch { spoken -> perihal = if (perihal.isBlank()) spoken else "$perihal $spoken" } }) {
                                        Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        StudioSectionCard(
                            title = "Dasar Hukum / Rujukan",
                            icon = Icons.Default.Gavel
                        ) {
                            OutlinedTextField(
                                value = dasar,
                                onValueChange = { dasar = it },
                                label = { Text("Satu baris per butir dasar (a., b., ...)") },
                                shape = RoundedCornerShape(10.dp),
                                trailingIcon = {
                                    IconButton(onClick = { stt.launch { spoken -> dasar = if (dasar.isBlank()) spoken else "$dasar\n$spoken" } }) {
                                        Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        StudioSectionCard(
                            title = "Poin-Poin Isi Naskah",
                            icon = Icons.Default.FormatListNumbered,
                            trailing = {
                                StudioPillBadge(text = "${isiPoinList.size} Paragraf", tone = StudioBadgeTone.NEUTRAL, mono = true)
                            }
                        ) {
                            isiPoinList.forEachIndexed { index, poinItem ->
                                val poinNumber = index + 2
                                StudioSubContainer {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Poin $poinNumber",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (isiPoinList.size > 1) {
                                            IconButton(
                                                onClick = { isiPoinList.removeAt(index) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Hapus Poin",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = poinItem.text,
                                        onValueChange = { poinItem.text = it },
                                        label = { Text("Uraian Poin $poinNumber") },
                                        shape = RoundedCornerShape(10.dp),
                                        trailingIcon = {
                                            IconButton(onClick = { stt.launch { spoken -> poinItem.text = if (poinItem.text.isBlank()) spoken else "${poinItem.text} $spoken" } }) {
                                                Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    poinItem.subPoinList.forEachIndexed { subIndex, subPoinText ->
                                        val subLetter = ('a' + subIndex)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = subPoinText,
                                                onValueChange = { poinItem.subPoinList[subIndex] = it },
                                                label = { Text("Sub-poin $subLetter)") },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { poinItem.subPoinList.removeAt(subIndex) },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Hapus Sub-poin",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    TextButton(
                                        onClick = { poinItem.subPoinList.add("") },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.SubdirectoryArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tambah Sub-poin (a, b, c)", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }

                            if (isiPoinList.size < 5) {
                                OutlinedButton(
                                    onClick = { isiPoinList.add(PoinItemState("")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, studio.borderStrong)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tambah Paragraf Poin ${isiPoinList.size + 2}")
                                }
                            }
                        }

                        StudioSectionCard(
                            title = "Pengesahan & Kalimat Penutup",
                            icon = Icons.Default.Draw
                        ) {
                            OutlinedTextField(
                                value = namaPejabat,
                                onValueChange = { namaPejabat = it },
                                label = { Text("Nama Pejabat Penandatangan") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = jabatanPejabat,
                                onValueChange = { jabatanPejabat = it },
                                label = { Text("Jabatan") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = pangkatPejabat,
                                onValueChange = { pangkatPejabat = it },
                                label = { Text("Pangkat / Korps / NRP") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Hierarki Kalimat Penutup",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                StudioSegmentedSelector(
                                    options = listOf(
                                        "perhatian" to "Sejajar (Perhatian)",
                                        "periksa" to "Atasan (Periksa)"
                                    ),
                                    selected = jenisPenutup,
                                    onSelect = { jenisPenutup = it }
                                )
                            }
                        }

                        // Command Action Dock
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onGenerateNotaDinas(buildNotaDinasRequest(useFormAsCustom = true)) },
                                enabled = !isLoading && perihal.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, studio.borderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Memproses...")
                                } else {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cetak PDF", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Button(
                                onClick = { onDraftNotaDinas(buildNotaDinasRequest()) },
                                enabled = !isLoading && !isDraftLoading && perihal.isNotBlank(),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isDraftLoading) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Menyusun AI...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Susun AI", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                StudioDocTab.KAJIAN -> {
                    KajianScreen(
                        onSnapshotChange = onSnapshotChange,
                        onGenerateKajian = onGenerateKajian,
                        onDraftKajian = onDraftKajian,
                        onRenderKajianPdf = onRenderKajianPdf,
                        draftState = draftState,
                        onDraftDismiss = onDraftDismiss,
                        onDraftTextChange = onDraftTextChange,
                        isLoading = isLoading
                    )
                }

                StudioDocTab.LAPJU -> {
                    LapjuScreen(
                        onSnapshotChange = onSnapshotChange,
                        onGenerateLapju = onGenerateLapju,
                        onDraftLapju = onDraftLapju,
                        draftState = draftState,
                        onDraftDismiss = onDraftDismiss,
                        onDraftTextChange = onDraftTextChange,
                        isLoading = isLoading
                    )
                }

                StudioDocTab.SURAT_UMUM -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StudioSectionCard(
                            title = "Identitas & Isi Surat Umum",
                            icon = Icons.Default.MailOutline
                        ) {
                            OutlinedTextField(
                                value = namaPengirim,
                                onValueChange = { namaPengirim = it },
                                label = { Text("Nama / Instansi Pengirim") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = alamatPengirim,
                                onValueChange = { alamatPengirim = it },
                                label = { Text("Alamat Pengirim") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = namaPenerima,
                                onValueChange = { namaPenerima = it },
                                label = { Text("Nama / Instansi Penerima") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = alamatPenerima,
                                onValueChange = { alamatPenerima = it },
                                label = { Text("Alamat Penerima") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = perihalSurat,
                                onValueChange = { perihalSurat = it },
                                label = { Text("Perihal Surat") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = isiRingkasSurat,
                                onValueChange = { isiRingkasSurat = it },
                                label = { Text("Poin-Poin Ringkas Isi Surat") },
                                shape = RoundedCornerShape(10.dp),
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onGenerateSuratUmum(buildSuratUmumRequest()) },
                                enabled = !isLoading && perihalSurat.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, studio.borderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Memproses...")
                                } else {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cetak PDF", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Button(
                                onClick = { onDraftSuratUmum(buildSuratUmumRequest()) },
                                enabled = !isLoading && !isDraftLoading && perihalSurat.isNotBlank(),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isDraftLoading) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Menyusun AI...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Susun AI", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
