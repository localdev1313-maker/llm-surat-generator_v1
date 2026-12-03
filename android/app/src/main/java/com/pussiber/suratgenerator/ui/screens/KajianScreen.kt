package com.pussiber.suratgenerator.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KajianScreen(
    modifier: Modifier = Modifier,
    onSnapshotChange: (LivePaperSnapshot) -> Unit = {},
    onGenerateKajian: (KajianGenerateRequest) -> Unit,
    onDraftKajian: (KajianGenerateRequest) -> Unit,
    onRenderKajianPdf: (KajianRenderPDFRequest) -> Unit,
    draftState: DraftUiState? = null,
    onDraftDismiss: () -> Unit = {},
    onDraftTextChange: (String) -> Unit = {},
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    val studio = StudioTheme.colors

    var selectedCategory by remember { mutableStateOf(KajianCategory.TELAAHAN_STAF) }
    var selectedKkaModel by remember { mutableStateOf(KKAModelType.STUDI_KASUS) }

    var kopUtama by remember { mutableStateOf("PUSAT KOMANDO OPERASI") }
    var kopSub by remember { mutableStateOf("SATUAN PELAKSANA OPERASI") }
    var judulAtauTopik by remember { mutableStateOf("PENGUATAN SISTEM KESIAPSIAGAAN OPERASIONAL SATUAN") }
    var nomorNaskah by remember { mutableStateOf("") }
    var tempat by remember { mutableStateOf("Jakarta") }
    var namaPejabatAtauPasis by remember { mutableStateOf("Budi Santoso, S.E., M.M.") }
    var jabatan by remember { mutableStateOf("Komandan Satuan Penindak") }
    var pangkatKorpsNrp by remember { mutableStateOf("Kolonel Laut (E) NRP 12345/P") }

    var nomorPasis by remember { mutableStateOf("No. Pasis 59-012") }
    var kelompokPasis by remember { mutableStateOf("Kelompok III / Sindikat Bravo") }
    var jenisDanTahunPendidikan by remember { mutableStateOf("PASIS DIKREG SESKO ANGKATAN KE-64 TA 2026") }

    var inputPersoalan by remember { mutableStateOf("") }
    var inputPraanggapan by remember { mutableStateOf("") }
    var inputFakta by remember { mutableStateOf("") }
    var inputAnalisis by remember { mutableStateOf("") }
    var inputKesimpulan by remember { mutableStateOf("") }
    var inputSaran by remember { mutableStateOf("") }
    val lampiranList = remember { mutableStateListOf("Tabel Perbandingan Analisis Solusi Teknis") }

    var inputKronologisPra by remember { mutableStateOf("Deteksi awal anomali pergerakan kapal asing tanpa AIS aktif di ZEEI.") }
    var inputKronologisKejadian by remember { mutableStateOf("Pengerahan KRI patroli dan manuver intercept penghentian kapal target.") }
    var inputKronologisPasca by remember { mutableStateOf("Pengawalan menuju pangkalan utama dan serah terima penyidikan hukum laut.") }
    var inputSaranStudiKasus by remember { mutableStateOf("Penguatan integrasi sensor radar pantai terpadu dan interoperabilitas satgas laut.") }

    var inputOpsi1 by remember { mutableStateOf("Kapal Patroli Cepat (KPC-60)") }
    var inputOpsi2 by remember { mutableStateOf("Pesawat Patroli Maritim (CN-235 MPA)") }
    var inputFaktaMoE by remember { mutableStateOf("Kebutuhan surveilans maritim intensif di wilayah ALKI I dan II.") }
    var inputSaranMoE by remember { mutableStateOf("Disarankan memprioritaskan opsi alutsista dengan perolehan skor MoE tertinggi.") }

    var inputPokokMasalah by remember { mutableStateOf("Belum optimalnya integrasi pusat komando dan koordinasi operasi maritim antarsatker operasi.") }
    var inputPersoalan1 by remember { mutableStateOf("Keterbatasan kuantitas dan kompetensi SDM personel operasional.") }
    var inputPersoalan2 by remember { mutableStateOf("Infrastruktur server dan sensor pemantau belum merata.") }
    var inputPersoalan3 by remember { mutableStateOf("SOP koordinasi tanggap insiden lintas pangkalan masih manual.") }
    var inputSaranSOM by remember { mutableStateOf("Pemberlakuan doktrin operasional terpadu dan pembentukan satgas operasi pangkalan.") }

    // Sinkronkan pratinjau Kertas A4 real-time
    LaunchedEffect(
        selectedCategory, selectedKkaModel, kopUtama, kopSub, judulAtauTopik, nomorNaskah,
        namaPejabatAtauPasis, jabatan, pangkatKorpsNrp, nomorPasis, kelompokPasis,
        inputPersoalan, inputPraanggapan, inputFakta, inputAnalisis, inputKesimpulan, inputSaran,
        inputKronologisPra, inputKronologisKejadian, inputKronologisPasca, inputSaranStudiKasus,
        inputOpsi1, inputOpsi2, inputFaktaMoE, inputSaranMoE,
        inputPokokMasalah, inputPersoalan1, inputPersoalan2, inputPersoalan3, inputSaranSOM
    ) {
        val isKka = selectedCategory == KajianCategory.KKA_SESKOAL
        val body = if (!isKka) {
            listOf(
                "1. PERSOALAN. ${inputPersoalan.ifBlank { "(Akan disusun AI dari judul kajian)" }}",
                "2. PRAANGGAPAN. ${inputPraanggapan.ifBlank { "(Otomatis oleh AI)" }}",
                "3. FAKTA/DATA. ${inputFakta.ifBlank { "(Akan disusun AI)" }}",
                "4. ANALISIS. ${inputAnalisis.ifBlank { "(Otomatis oleh AI)" }}",
                "5. KESIMPULAN. ${inputKesimpulan.ifBlank { "(Otomatis oleh AI)" }}",
                "6. SARAN. ${inputSaran.ifBlank { "(Akan disusun AI)" }}"
            )
        } else {
            when (selectedKkaModel) {
                KKAModelType.STUDI_KASUS -> listOf(
                    "1. Topik: $judulAtauTopik",
                    "2. Kronologis:\n   1) Pra: $inputKronologisPra\n   2) Saat: $inputKronologisKejadian\n   3) Pasca: $inputKronologisPasca",
                    "6. Saran: $inputSaranStudiKasus"
                )
                KKAModelType.ANALISIS_MOE -> listOf(
                    "1. Topik: $judulAtauTopik",
                    "2. Fakta Operasi: $inputFaktaMoE",
                    "3. Opsi Pembanding:\n   a. $inputOpsi1\n   b. $inputOpsi2",
                    "5. Saran MoE: $inputSaranMoE"
                )
                KKAModelType.PEMECAHAN_MASALAH -> listOf(
                    "1. Pokok Masalah: $inputPokokMasalah",
                    "2. Permasalahan (SOM):\n   a. $inputPersoalan1\n   b. $inputPersoalan2\n   c. $inputPersoalan3",
                    "4. Saran Kebijakan: $inputSaranSOM"
                )
            }
        }

        onSnapshotChange(
            LivePaperSnapshot(
                docTab = StudioDocTab.KAJIAN,
                kopUtama = kopUtama,
                kopSub = kopSub,
                docTitle = if (isKka) "KERTAS KARYA ACUAN\n$judulAtauTopik" else "TELAAHAN STAF TENTANG\n$judulAtauTopik",
                nomor = if (isKka) "$nomorPasis · $kelompokPasis" else nomorNaskah.ifBlank { "Nomor TS/01/XI/2026" },
                metaPairs = emptyList(),
                bodyBlocks = body,
                signerJabatan = if (isKka) "Perwira Siswa," else if (jabatan.endsWith(",")) jabatan else "$jabatan,",
                signerNama = namaPejabatAtauPasis,
                signerPangkat = pangkatKorpsNrp,
                tembusan = if (isKka) emptyList() else lampiranList.toList(),
                formatTag = if (isKka) "A4 Perdan '20" else "A4 Contoh 26"
            )
        )
    }

    val ds = draftState?.takeIf { it.type == DraftType.KAJIAN }
    val isDraftLoading = ds?.isLoading == true
    val previewDraftText = ds?.text.orEmpty()
    val currentSections: Map<String, Any> = ds?.sections ?: emptyMap()
    val showPreviewDialog = ds != null && !ds.dismissed

    val stt = rememberSttController(
        onUnsupported = { Toast.makeText(context, "Speech-to-Text tidak didukung pada perangkat ini", Toast.LENGTH_SHORT).show() }
    )

    fun generateAutoNomorTS() {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val romanMonths = arrayOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
        val monthRoman = romanMonths[cal.get(Calendar.MONTH)]
        val satkerCode = kopUtama.split(" ")
            .filter { it.isNotBlank() }
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .ifEmpty { "SAT" }
        nomorNaskah = "Nomor TS/01/$monthRoman/$year/$satkerCode"
    }

    fun buildGenerateRequest(): KajianGenerateRequest {
        val isKka = (selectedCategory == KajianCategory.KKA_SESKOAL)
        return KajianGenerateRequest(
            kategori = selectedCategory,
            kkaModel = if (isKka) selectedKkaModel else null,
            kopUtama = kopUtama,
            kopSatuanBawah = kopSub,
            judulAtauTopik = judulAtauTopik,
            nomorNaskah = if (isKka) null else nomorNaskah.ifBlank { null },
            tempat = tempat,
            namaPejabatAtauPasis = namaPejabatAtauPasis,
            pangkatKorpsNrp = pangkatKorpsNrp,
            jabatan = if (isKka) null else jabatan,
            nomorPasis = if (isKka) nomorPasis else null,
            kelompokPasis = if (isKka) kelompokPasis else null,
            jenisDanTahunPendidikan = if (isKka) jenisDanTahunPendidikan else null,
            lampiranList = if (isKka) null else lampiranList.toList(),
            inputPersoalan = if (!isKka) inputPersoalan else null,
            inputPraanggapan = if (!isKka) inputPraanggapan.ifBlank { null } else null,
            inputFakta = if (!isKka) inputFakta else if (selectedKkaModel == KKAModelType.ANALISIS_MOE) inputFaktaMoE else null,
            inputAnalisis = if (!isKka) inputAnalisis.ifBlank { null } else null,
            inputKesimpulan = if (!isKka) inputKesimpulan.ifBlank { null } else null,
            inputSaran = when {
                !isKka -> inputSaran
                selectedKkaModel == KKAModelType.STUDI_KASUS -> inputSaranStudiKasus
                selectedKkaModel == KKAModelType.ANALISIS_MOE -> inputSaranMoE
                else -> inputSaranSOM
            },
            inputKronologisPra = if (isKka && selectedKkaModel == KKAModelType.STUDI_KASUS) inputKronologisPra.ifBlank { null } else null,
            inputKronologisKejadian = if (isKka && selectedKkaModel == KKAModelType.STUDI_KASUS) inputKronologisKejadian else null,
            inputKronologisPasca = if (isKka && selectedKkaModel == KKAModelType.STUDI_KASUS) inputKronologisPasca.ifBlank { null } else null,
            inputAlutsistaOpsi1 = if (isKka && selectedKkaModel == KKAModelType.ANALISIS_MOE) inputOpsi1 else null,
            inputAlutsistaOpsi2 = if (isKka && selectedKkaModel == KKAModelType.ANALISIS_MOE) inputOpsi2 else null,
            inputPokokMasalah = if (isKka && selectedKkaModel == KKAModelType.PEMECAHAN_MASALAH) inputPokokMasalah else null,
            inputPermasalahanList = if (isKka && selectedKkaModel == KKAModelType.PEMECAHAN_MASALAH) listOf(inputPersoalan1, inputPersoalan2, inputPersoalan3) else null
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── Mode Kajian ──
        StudioSectionCard(
            title = "Format Kajian Militer",
            icon = Icons.Default.MenuBook,
            trailing = {
                StudioPillBadge(
                    text = if (selectedCategory == KajianCategory.TELAAHAN_STAF) "Contoh 26" else "Perdan '20",
                    tone = StudioBadgeTone.BRASS,
                    mono = true
                )
            }
        ) {
            StudioSegmentedSelector(
                options = listOf(
                    KajianCategory.TELAAHAN_STAF to "Telaahan Staf",
                    KajianCategory.KKA_SESKOAL to "KKA Sesko"
                ),
                selected = selectedCategory,
                onSelect = { selectedCategory = it }
            )

            if (selectedCategory == KajianCategory.KKA_SESKOAL) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Model Penulisan KKA",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StudioSegmentedSelector(
                        options = listOf(
                            KKAModelType.STUDI_KASUS to "Studi Kasus",
                            KKAModelType.ANALISIS_MOE to "Analisis MoE",
                            KKAModelType.PEMECAHAN_MASALAH to "SOM"
                        ),
                        selected = selectedKkaModel,
                        onSelect = { selectedKkaModel = it }
                    )
                }
            }
        }

        // ── Identitas Dokumen ──
        StudioSectionCard(
            title = "Identitas Dokumen",
            icon = Icons.Default.Badge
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
                label = { Text("Kop Sub / Satuan Bawah") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = judulAtauTopik,
                onValueChange = { judulAtauTopik = it },
                label = { Text(if (selectedCategory == KajianCategory.KKA_SESKOAL) "Topik / Judul KKA *" else "Judul Telaahan Staf *") },
                shape = RoundedCornerShape(10.dp),
                trailingIcon = {
                    IconButton(onClick = { stt.launch { spoken -> judulAtauTopik = if (judulAtauTopik.isBlank()) spoken else "$judulAtauTopik $spoken" } }) {
                        Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedCategory == KajianCategory.TELAAHAN_STAF) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = nomorNaskah,
                        onValueChange = { nomorNaskah = it },
                        label = { Text("Nomor Naskah TS") },
                        placeholder = { Text("Kosongkan untuk nomor otomatis") },
                        textStyle = StudioMonoStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = { generateAutoNomorTS() },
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
                OutlinedTextField(
                    value = tempat,
                    onValueChange = { tempat = it },
                    label = { Text("Tempat Pembuatan") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nomorPasis,
                        onValueChange = { nomorPasis = it },
                        label = { Text("No. Pasis") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kelompokPasis,
                        onValueChange = { kelompokPasis = it },
                        label = { Text("Kelompok") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = jenisDanTahunPendidikan,
                    onValueChange = { jenisDanTahunPendidikan = it },
                    label = { Text("Pendidikan & Angkatan") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Identitas Penandatangan / Pasis ──
        StudioSectionCard(
            title = "Penandatangan / Pasis",
            icon = Icons.Default.Draw
        ) {
            OutlinedTextField(
                value = namaPejabatAtauPasis,
                onValueChange = { namaPejabatAtauPasis = it },
                label = { Text("Nama Lengkap & Gelar") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = pangkatKorpsNrp,
                onValueChange = { pangkatKorpsNrp = it },
                label = { Text("Pangkat / Korps / NRP") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (selectedCategory == KajianCategory.TELAAHAN_STAF) {
                OutlinedTextField(
                    value = jabatan,
                    onValueChange = { jabatan = it },
                    label = { Text("Jabatan Pejabat") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Substansi ──
        if (selectedCategory == KajianCategory.TELAAHAN_STAF) {
            StudioSectionCard(
                title = "Struktur 6 Pasal Baku",
                icon = Icons.Default.FormatListNumbered
            ) {
                OutlinedTextField(
                    value = inputPersoalan,
                    onValueChange = { inputPersoalan = it },
                    label = { Text("1. Persoalan *") },
                    placeholder = { Text("Inti persoalan yang dipecahkan") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputPersoalan = if (inputPersoalan.isBlank()) spoken else "$inputPersoalan $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inputPraanggapan,
                    onValueChange = { inputPraanggapan = it },
                    label = { Text("2. Praanggapan") },
                    placeholder = { Text("Kosongkan agar AI menyusun dari persoalan & fakta") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputPraanggapan = if (inputPraanggapan.isBlank()) spoken else "$inputPraanggapan $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inputFakta,
                    onValueChange = { inputFakta = it },
                    label = { Text("3. Fakta/Data yang Memengaruhi *") },
                    placeholder = { Text("Data/fakta konkret pendukung") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputFakta = if (inputFakta.isBlank()) spoken else "$inputFakta $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inputAnalisis,
                    onValueChange = { inputAnalisis = it },
                    label = { Text("4. Analisis Solusi") },
                    placeholder = { Text("Kosongkan agar AI menganalisis dari fakta & praanggapan") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputAnalisis = if (inputAnalisis.isBlank()) spoken else "$inputAnalisis $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inputKesimpulan,
                    onValueChange = { inputKesimpulan = it },
                    label = { Text("5. Kesimpulan") },
                    placeholder = { Text("Kosongkan agar AI menetapkan cara bertindak terbaik") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputKesimpulan = if (inputKesimpulan.isBlank()) spoken else "$inputKesimpulan $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inputSaran,
                    onValueChange = { inputSaran = it },
                    label = { Text("6. Saran Pimpinan *") },
                    placeholder = { Text("Usulan tindakan konkret untuk pimpinan") },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { stt.launch { spoken -> inputSaran = if (inputSaran.isBlank()) spoken else "$inputSaran $spoken" } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dikte suara", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            StudioSectionCard(
                title = "Substansi KKA (${selectedKkaModel.name.replace('_', ' ')})",
                icon = Icons.Default.Subject
            ) {
                when (selectedKkaModel) {
                    KKAModelType.STUDI_KASUS -> {
                        OutlinedTextField(value = inputKronologisPra, onValueChange = { inputKronologisPra = it }, label = { Text("a. Pra-Kejadian (Latar)") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputKronologisKejadian, onValueChange = { inputKronologisKejadian = it }, label = { Text("b. Saat Kejadian (Kronologis)") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputKronologisPasca, onValueChange = { inputKronologisPasca = it }, label = { Text("c. Pasca-Kejadian (Dampak)") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputSaranStudiKasus, onValueChange = { inputSaranStudiKasus = it }, label = { Text("Saran / Rekomendasi Pasis") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                    }
                    KKAModelType.ANALISIS_MOE -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = inputOpsi1, onValueChange = { inputOpsi1 = it }, label = { Text("Alutsista Opsi 1") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = inputOpsi2, onValueChange = { inputOpsi2 = it }, label = { Text("Alutsista Opsi 2") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = inputFaktaMoE, onValueChange = { inputFaktaMoE = it }, label = { Text("Fakta & Kebutuhan Operasi") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputSaranMoE, onValueChange = { inputSaranMoE = it }, label = { Text("Saran Keputusan MoE") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                    }
                    KKAModelType.PEMECAHAN_MASALAH -> {
                        OutlinedTextField(value = inputPokokMasalah, onValueChange = { inputPokokMasalah = it }, label = { Text("Pokok Masalah Utama (Gap)") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputPersoalan1, onValueChange = { inputPersoalan1 = it }, label = { Text("Persoalan 1 (Subyek - SDM)") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputPersoalan2, onValueChange = { inputPersoalan2 = it }, label = { Text("Persoalan 2 (Obyek - Sarpras)") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputPersoalan3, onValueChange = { inputPersoalan3 = it }, label = { Text("Persoalan 3 (Metoda - Doktrin)") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputSaranSOM, onValueChange = { inputSaranSOM = it }, label = { Text("Saran Kebijakan Strategis") }, shape = RoundedCornerShape(10.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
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
                onClick = { onDraftKajian(buildGenerateRequest()) },
                enabled = !isLoading && !isDraftLoading && judulAtauTopik.isNotBlank(),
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
                onClick = { onGenerateKajian(buildGenerateRequest()) },
                enabled = !isLoading && judulAtauTopik.isNotBlank(),
                modifier = Modifier
                    .weight(1.25f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Memproses...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate PDF", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showPreviewDialog) {
        Dialog(
            onDismissRequest = onDraftDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.86f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.borderStrong),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Editor Redaksi Kajian",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onDraftDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                        }
                    }

                    HorizontalDivider(color = studio.border, modifier = Modifier.padding(vertical = 8.dp))

                    if (isDraftLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(12.dp))
                                Text("AI sedang menyusun draf naskah...")
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = previewDraftText,
                            onValueChange = onDraftTextChange,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            placeholder = { Text("Teks redaksi kajian...") }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                val isKka = (selectedCategory == KajianCategory.KKA_SESKOAL)
                                val renderReq = KajianRenderPDFRequest(
                                    kategori = selectedCategory,
                                    kkaModel = if (isKka) selectedKkaModel else null,
                                    kopUtama = kopUtama,
                                    kopSatuanBawah = kopSub,
                                    judulAtauTopik = judulAtauTopik,
                                    nomorNaskah = if (isKka) null else nomorNaskah.ifBlank { null },
                                    tempat = tempat,
                                    namaPejabatAtauPasis = namaPejabatAtauPasis,
                                    pangkatKorpsNrp = pangkatKorpsNrp,
                                    jabatan = if (isKka) null else jabatan,
                                    nomorPasis = if (isKka) nomorPasis else null,
                                    kelompokPasis = if (isKka) kelompokPasis else null,
                                    jenisDanTahunPendidikan = if (isKka) jenisDanTahunPendidikan else null,
                                    sections = currentSections,
                                    lampiranList = if (isKka) null else lampiranList.toList(),
                                    kontenCustom = previewDraftText
                                )
                                onDraftDismiss()
                                onRenderKajianPdf(renderReq)
                            },
                            enabled = !isDraftLoading && (
                                currentSections.isNotEmpty() ||
                                    (previewDraftText.isNotBlank() && !previewDraftText.startsWith("⚠️"))
                                ),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cetak PDF", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
