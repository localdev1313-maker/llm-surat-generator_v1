package com.pussiber.suratgenerator.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pussiber.suratgenerator.DraftType
import com.pussiber.suratgenerator.DraftUiState
import com.pussiber.suratgenerator.data.model.*
import com.pussiber.suratgenerator.ui.common.rememberSttController
import com.pussiber.suratgenerator.ui.components.*
import com.pussiber.suratgenerator.ui.theme.StudioMonoStyle
import com.pussiber.suratgenerator.ui.theme.StudioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LapjuScreen(
    modifier: Modifier = Modifier,
    onSnapshotChange: (LivePaperSnapshot) -> Unit = {},
    onGenerateLapju: (LapjuGenerateRequest) -> Unit,
    onDraftLapju: (LapjuGenerateRequest) -> Unit,
    draftState: DraftUiState? = null,
    onDraftDismiss: () -> Unit = {},
    onDraftTextChange: (String) -> Unit = {},
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    val studio = StudioTheme.colors

    var kopUtama by remember { mutableStateOf("PUSAT KOMANDO OPERASI") }
    var kopSatker by remember { mutableStateOf("SATUAN PELAKSANA OPERASI") }
    var nomorSurat by remember { mutableStateOf("B/014/XI/2026") }
    var tempat by remember { mutableStateOf("Jakarta") }
    var bulan by remember { mutableStateOf("November") }
    var tahun by remember { mutableStateOf("2026") }
    var klasifikasi by remember { mutableStateOf("Biasa") }
    var lampiranKet by remember { mutableStateOf("Satu berkas") }
    var perihal by remember { mutableStateOf("Laporan Kemajuan Belanja Modal Pengadaan Barang/Jasa") }
    var kepadaYth by remember { mutableStateOf("Asisten Logistik / Direktur Keuangan") }
    var kotaTujuan by remember { mutableStateOf("Jakarta") }
    var dasarRujukan by remember { mutableStateOf("Surat Perintah Nomor Sprin/12/I/2026 tanggal 10 Januari 2026") }

    var jenisTtd by remember { mutableStateOf(JenisTandaTangan.MEWAKILI) }
    var jabatanPenandatangan by remember { mutableStateOf("Komandan Satuan Pelaksana") }
    var namaPenandatangan by remember { mutableStateOf("Budi Santoso, S.E., M.M.") }
    var pangkatKorpsNrp by remember { mutableStateOf("Kolonel Laut (E) NRP 12345/P") }

    val stt = rememberSttController(
        onUnsupported = { Toast.makeText(context, "Speech-to-Text tidak didukung pada perangkat ini", Toast.LENGTH_SHORT).show() }
    )

    val numericDrafts = remember { mutableStateMapOf<String, String>() }

    fun numericText(key: String, value: Double): String =
        numericDrafts[key] ?: if (value == 0.0) "" else value.toLong().toString()

    fun onNumericChange(key: String, raw: String, commit: (Double) -> Unit) {
        val digits = raw.filter { it.isDigit() }.take(15)
        numericDrafts[key] = digits
        commit(digits.toDoubleOrNull() ?: 0.0)
    }

    fun resetNumericDrafts() = numericDrafts.clear()

    var itemsList by remember {
        mutableStateOf(
            listOf(
                ItemKegiatanLapju(
                    noUrut = 1,
                    nomorDipa = "SP DIPA-012.01.1.678901/2026",
                    tanggalDipa = "28 November 2025",
                    namaKegiatan = "Pengadaan Multi-Role Tactical Server Unit Satker",
                    paguAnggaran = 2500000000.0,
                    nilaiKontrak = 2450000000.0,
                    nomorKontrak = "KTR/01/II/2026",
                    tanggalKontrak = "15 Februari 2026",
                    tds = "30 Juni 2026",
                    penyedia = "PT Teknologi Nusantara",
                    anggaranTerserap = 735000000.0,
                    persentaseFisik = 40,
                    persentaseAdmin = 30,
                    keteranganAdmin = listOf("BAP Uang Muka 30% Terbit"),
                    keteranganFisik = listOf("Pengiriman komponen tahap 1 ke gudang satker")
                ),
                ItemKegiatanLapju(
                    noUrut = 2,
                    nomorDipa = "SP DIPA-012.01.1.678901/2026",
                    tanggalDipa = "28 November 2025",
                    namaKegiatan = "Modernisasi Infrastruktur Jaringan & Keamanan Data",
                    paguAnggaran = 3800000000.0,
                    nilaiKontrak = 3750000000.0,
                    nomorKontrak = "KTR/02/II/2026",
                    tanggalKontrak = "20 Februari 2026",
                    tds = "31 Agustus 2026",
                    penyedia = "PT Solusi Integrasi Mandiri",
                    anggaranTerserap = 1125000000.0,
                    persentaseFisik = 35,
                    persentaseAdmin = 30,
                    keteranganAdmin = listOf("BAP Tahap 1 Selesai"),
                    keteranganFisik = listOf("Pabrikasi modul sensor 35%")
                )
            )
        )
    }

    var tembusanText by remember {
        mutableStateOf(
            "Kepala Pusat Komando Operasi\n" +
                "Wakil Kepala Pusat Komando Operasi\n" +
                "Inspektur Pengawasan Internal"
        )
    }

    val ds = draftState?.takeIf { it.type == DraftType.LAPJU }
    val isDraftLoading = ds?.isLoading == true
    val previewDraftText = ds?.text.orEmpty()
    val showPreviewDialog = ds != null && !ds.dismissed

    fun buildRequest(customContent: String? = null): LapjuGenerateRequest {
        val tembusanList = tembusanText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return LapjuGenerateRequest(
            kopUtama = kopUtama,
            kopSatker = kopSatker,
            nomorSurat = nomorSurat.ifBlank { null },
            tempat = tempat,
            bulan = bulan,
            tahun = tahun.toIntOrNull() ?: 2026,
            klasifikasi = klasifikasi,
            lampiranKeterangan = lampiranKet,
            perihal = perihal,
            kepadaYth = kepadaYth,
            kotaTujuan = kotaTujuan,
            dasarRujukan = dasarRujukan,
            jabatanPenandatangan = jabatanPenandatangan,
            jenisTtd = jenisTtd,
            namaPenandatangan = namaPenandatangan,
            pangkatKorpsNrp = pangkatKorpsNrp,
            tembusan = tembusanList,
            items = itemsList,
            kontenCustom = customContent
        )
    }

    // Kalkulasi Rekapitulasi Real-time (sisa negatif TIDAK di-clamp agar pembengkakan terlihat)
    val totalPagu = itemsList.sumOf { it.paguAnggaran }
    val totalSerap = itemsList.sumOf { it.anggaranTerserap }
    val totalSisa = itemsList.sumOf { it.paguAnggaran - it.anggaranTerserap }
    val count = if (itemsList.isNotEmpty()) itemsList.size else 1
    val avgFisik = itemsList.sumOf { it.persentaseFisik } / count
    val avgAdmin = itemsList.sumOf { it.persentaseAdmin } / count
    val serapRatio = if (totalPagu > 0.0) (totalSerap / totalPagu).toFloat() else 0f

    fun formatRupiahShort(num: Double): String {
        val absVal = kotlin.math.abs(num)
        val sign = if (num < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000 -> "${sign}${String.format("%.2f M", absVal / 1_000_000_000)}"
            absVal >= 1_000_000 -> "${sign}${String.format("%.1f Jt", absVal / 1_000_000)}"
            else -> "${sign}${String.format("%,.0f", absVal)}"
        }
    }

    // Sinkronkan pratinjau Kertas A4
    LaunchedEffect(
        kopUtama, kopSatker, nomorSurat, bulan, tahun, kepadaYth, dasarRujukan,
        jenisTtd, jabatanPenandatangan, namaPenandatangan, pangkatKorpsNrp, itemsList, tembusanText
    ) {
        val ttdJab = if (jenisTtd == JenisTandaTangan.MEWAKILI) {
            "a.n. $jabatanPenandatangan\nmewakili,"
        } else {
            if (jabatanPenandatangan.endsWith(",")) jabatanPenandatangan else "$jabatanPenandatangan,"
        }
        onSnapshotChange(
            LivePaperSnapshot(
                docTab = StudioDocTab.LAPJU,
                kopUtama = kopUtama,
                kopSub = kopSatker,
                docTitle = "LAPORAN KEMAJUAN BELANJA MODAL\nPERIODE ${bulan.uppercase()} $tahun",
                nomor = "Nomor $nomorSurat",
                metaPairs = listOf(
                    "Kepada Yth" to "$kepadaYth di $kotaTujuan",
                    "Lampiran" to lampiranKet,
                    "Perihal" to perihal
                ),
                bodyBlocks = listOf(
                    "1. Dasar: $dasarRujukan.",
                    "2. Rekapitulasi ${itemsList.size} kegiatan belanja modal: Total Pagu Rp ${formatRupiahShort(totalPagu)}, Terserap Rp ${formatRupiahShort(totalSerap)} (${(serapRatio * 100).toInt()}%), Sisa Rp ${formatRupiahShort(totalSisa)}.",
                    "3. Rata-rata progres fisik ${avgFisik}% dan administrasi ${avgAdmin}% (matriks 13 kolom terlampir pada halaman landscape)."
                ),
                signerJabatan = ttdJab,
                signerNama = namaPenandatangan,
                signerPangkat = pangkatKorpsNrp,
                tembusan = tembusanText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                formatTag = StudioDocTab.LAPJU.formatTag
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Rekapitulasi Anggaran & Progres Animasi Real-Time ──
        StudioSectionCard(
            title = "Rekapitulasi Anggaran & Progres",
            icon = Icons.Default.Assessment,
            trailing = {
                StudioPillBadge(
                    text = if (totalSisa < 0) "Overbudget" else "Data Riil",
                    tone = if (totalSisa < 0) StudioBadgeTone.DANGER else StudioBadgeTone.SUCCESS,
                    mono = true
                )
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioSubContainer(modifier = Modifier.weight(1f), padding = 10.dp) {
                    Text("Total Pagu", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Rp ${formatRupiahShort(totalPagu)}",
                        style = StudioMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                StudioSubContainer(modifier = Modifier.weight(1f), padding = 10.dp) {
                    Text("Terserap", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Rp ${formatRupiahShort(totalSerap)}",
                        style = StudioMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = studio.success
                    )
                }
                StudioSubContainer(modifier = Modifier.weight(1f), padding = 10.dp) {
                    Text("Sisa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Rp ${formatRupiahShort(totalSisa)}",
                        style = StudioMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = if (totalSisa < 0) studio.danger else studio.brass
                    )
                }
            }

            AnimatedStudioMeter(
                label = "Serapan Anggaran",
                valueText = "${(serapRatio * 100).toInt()}%",
                fraction = serapRatio,
                barColor = if (totalSisa < 0) studio.danger else MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedStudioMeter(
                    label = "Progres Fisik",
                    valueText = "$avgFisik%",
                    fraction = avgFisik / 100f,
                    barColor = studio.success,
                    modifier = Modifier.weight(1f)
                )
                AnimatedStudioMeter(
                    label = "Progres Admin",
                    valueText = "$avgAdmin%",
                    fraction = avgAdmin / 100f,
                    barColor = studio.brass,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── Kop & Metadata Surat Pengantar ──
        StudioSectionCard(
            title = "Kop & Metadata Surat Pengantar",
            icon = Icons.Default.Description
        ) {
            OutlinedTextField(value = kopUtama, onValueChange = { kopUtama = it }, label = { Text("Kop Utama Satuan") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = kopSatker, onValueChange = { kopSatker = it }, label = { Text("Kop Satker Pelaksana") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bulan, onValueChange = { bulan = it }, label = { Text("Bulan Periode") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = tahun,
                    onValueChange = { tahun = it },
                    label = { Text("Tahun") },
                    textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = nomorSurat,
                onValueChange = { nomorSurat = it },
                label = { Text("Nomor Surat Pengantar") },
                textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dasarRujukan,
                onValueChange = { dasarRujukan = it },
                label = { Text("Dasar Rujukan Surat") },
                shape = RoundedCornerShape(10.dp),
                trailingIcon = {
                    IconButton(onClick = { stt.launch { spoken -> dasarRujukan = if (dasarRujukan.isBlank()) spoken else "$dasarRujukan $spoken" } }) {
                        Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = kepadaYth, onValueChange = { kepadaYth = it }, label = { Text("Kepada Yth.") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f))
                OutlinedTextField(value = kotaTujuan, onValueChange = { kotaTujuan = it }, label = { Text("Kota Tujuan") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f))
            }
        }

        // ── Format Tanda Tangan ──
        StudioSectionCard(
            title = "Pengesahan & Penandatangan",
            icon = Icons.Default.Draw
        ) {
            StudioSegmentedSelector(
                options = listOf(
                    JenisTandaTangan.MEWAKILI to "a.n. Mewakili",
                    JenisTandaTangan.LANGSUNG to "Langsung (Definitif)"
                ),
                selected = jenisTtd,
                onSelect = { jenisTtd = it }
            )
            OutlinedTextField(value = jabatanPenandatangan, onValueChange = { jabatanPenandatangan = it }, label = { Text("Tajuk Jabatan Penandatangan") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = namaPenandatangan, onValueChange = { namaPenandatangan = it }, label = { Text("Nama Lengkap & Gelar") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pangkatKorpsNrp, onValueChange = { pangkatKorpsNrp = it }, label = { Text("Pangkat, Korps, dan NRP") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
        }

        // ── Matriks Kegiatan Belanja Modal ──
        StudioSectionCard(
            title = "Matriks Belanja Modal",
            icon = Icons.Default.TableChart,
            trailing = {
                FilledTonalButton(
                    onClick = {
                        resetNumericDrafts()
                        val nextNo = itemsList.size + 1
                        itemsList = itemsList + ItemKegiatanLapju(
                            noUrut = nextNo,
                            nomorDipa = "SP DIPA-012.01.1.678901/2026",
                            tanggalDipa = "28 November 2025",
                            namaKegiatan = "Pengadaan Sarpras Paket #$nextNo",
                            paguAnggaran = 1000000000.0,
                            nilaiKontrak = 950000000.0,
                            nomorKontrak = "KTR/0$nextNo/II/2026",
                            tanggalKontrak = "15 Februari 2026",
                            tds = "30 Juni 2026",
                            penyedia = "PT Teknologi Nusantara",
                            anggaranTerserap = 285000000.0,
                            persentaseFisik = 30,
                            persentaseAdmin = 30
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = studio.accentSoft,
                        contentColor = studio.accentInk
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah", style = MaterialTheme.typography.labelMedium)
                }
            }
        ) {
            itemsList.forEachIndexed { index, item ->
                StudioSubContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kegiatan #${item.noUrut}",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (itemsList.size > 1) {
                            IconButton(
                                onClick = {
                                    resetNumericDrafts()
                                    itemsList = itemsList.filterIndexed { i, _ -> i != index }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = item.namaKegiatan,
                        onValueChange = { newVal ->
                            itemsList = itemsList.toMutableList().also { it[index] = item.copy(namaKegiatan = newVal) }
                        },
                        label = { Text("Uraian Kegiatan / Akun") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = numericText("$index:pagu", item.paguAnggaran),
                            onValueChange = { raw ->
                                onNumericChange("$index:pagu", raw) { v ->
                                    itemsList = itemsList.toMutableList().also { it[index] = item.copy(paguAnggaran = v) }
                                }
                            },
                            label = { Text("Pagu (Rp)") },
                            textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = numericText("$index:serap", item.anggaranTerserap),
                            onValueChange = { raw ->
                                onNumericChange("$index:serap", raw) { v ->
                                    itemsList = itemsList.toMutableList().also { it[index] = item.copy(anggaranTerserap = v) }
                                }
                            },
                            label = { Text("Terserap (Rp)") },
                            textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = numericText("$index:fisik", item.persentaseFisik.toDouble()),
                            onValueChange = { raw ->
                                onNumericChange("$index:fisik", raw) { v ->
                                    itemsList = itemsList.toMutableList().also { it[index] = item.copy(persentaseFisik = v.toInt()) }
                                }
                            },
                            label = { Text("% Fisik") },
                            textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = numericText("$index:admin", item.persentaseAdmin.toDouble()),
                            onValueChange = { raw ->
                                onNumericChange("$index:admin", raw) { v ->
                                    itemsList = itemsList.toMutableList().also { it[index] = item.copy(persentaseAdmin = v.toInt()) }
                                }
                            },
                            label = { Text("% Admin") },
                            textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ── Action Dock ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onDraftLapju(buildRequest()) },
                enabled = !isDraftLoading && !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, studio.borderStrong),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                if (isDraftLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pratinjau Draf", fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = { onGenerateLapju(buildRequest()) },
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1.25f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate PDF", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showPreviewDialog) {
        AlertDialog(
            onDismissRequest = onDraftDismiss,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Editor Redaksi Lapju", fontWeight = FontWeight.Bold) },
            text = {
                if (isDraftLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp))
                            Text("Menyiapkan draf naskah resmi...")
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = previewDraftText,
                        onValueChange = onDraftTextChange,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        label = { Text("Redaksi Naskah Lapju") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDraftDismiss()
                        onGenerateLapju(buildRequest(previewDraftText))
                    },
                    enabled = !isDraftLoading && !isLoading &&
                        previewDraftText.isNotBlank() && !previewDraftText.startsWith("⚠️"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cetak PDF dari Editan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDraftDismiss) { Text("Tutup") }
            }
        )
    }
}
