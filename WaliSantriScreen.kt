package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BiodataRequest
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppNotificationDialog
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusAlfa
import com.example.ui.theme.StatusAlfaBg
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirBg
import com.example.ui.theme.StatusIzin
import com.example.ui.theme.StatusIzinBg
import com.example.ui.theme.StatusSakit
import com.example.ui.theme.StatusSakitBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WaliSantriScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    val activeSantriId by viewModel.activeSantriId.collectAsState()
    val santri = santriList.find { it.id == activeSantriId } ?: santriList.firstOrNull()

    val nilaiList by viewModel.getNilaiForSantri(santri?.id ?: "").collectAsState(initial = emptyList())
    val catatanList by viewModel.getCatatanForSantri(santri?.id ?: "").collectAsState(initial = emptyList())

    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Absensi", "Nilai", "Akhlak", "Prestasi", "Pelanggaran")

    var showWaDialog by remember { mutableStateOf(false) }
    var showBiodataDialog by remember { mutableStateOf(false) }

    // Constants reflecting the blueprint scenario:
    // Kehadiran 74.7% | PERLU PERHATIAN | Hadir 121 | Izin 16 | Sakit 14 | Alfa 11
    val isUnderThreshold = santri?.id == "SAN-010"
    val kehadiranPct = if (isUnderThreshold) 74.69 else 94.2
    val hadirCount = if (isUnderThreshold) 121 else 152
    val izinCount = if (isUnderThreshold) 16 else 4
    val sakitCount = if (isUnderThreshold) 14 else 3
    val alfaCount = if (isUnderThreshold) 11 else 2

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Blueprint Wireframe: Ananda Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PORTAL WALI SANTRI (ORANG TUA)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "ANANDA: ${santri?.namaLengkap?.uppercase() ?: "MUHAMMAD AHMAD"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kelas X-A • NIS: ${santri?.nis ?: "20261010"} • Rayon: ${santri?.rayon ?: "Asrama Umar No. 12"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Left & Right columns exactly like Section 13 wireframe:
                    // Kehadiran 74,7% | PERLU PERHATIAN | Hadir 121 | Izin 16 | Sakit 14 | Alfa 11
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left Stat Box
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUnderThreshold) StatusAlfaBg else StatusHadirBg
                            ),
                            border = BorderStroke(
                                1.dp,
                                (if (isUnderThreshold) StatusAlfa else StatusHadir).copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Kehadiran KBM",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnderThreshold) StatusAlfa else StatusHadir
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", kehadiranPct)}%",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isUnderThreshold) StatusAlfa else StatusHadir
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Nilai Rata-rata: 87.0",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Akhlak: Sangat Baik",
                                    fontSize = 11.sp,
                                    color = AlAqshaGreenDark
                                )
                            }
                        }

                        // Right Breakdown Box
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (isUnderThreshold) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = StatusAlfa,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "PERLU PERHATIAN",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = StatusAlfa
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }

                                Text("Rincian Presensi:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Hadir: $hadirCount sesi", fontSize = 11.sp, color = StatusHadir, fontWeight = FontWeight.SemiBold)
                                Text("Izin: $izinCount sesi", fontSize = 11.sp, color = StatusIzin)
                                Text("Sakit: $sakitCount sesi", fontSize = 11.sp, color = StatusSakit)
                                Text("Alfa: $alfaCount sesi", fontSize = 11.sp, color = StatusAlfa, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons: [Kirim/Lihat WhatsApp Resmi] & [Ajukan Perubahan Biodata]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showWaDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusHadir),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Notifikasi WA", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { showBiodataDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ubah Biodata", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Sub Tabs
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 0.dp,
                containerColor = Color.Transparent
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) AlAqshaGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
        }

        // Content depending on selected tab
        when (selectedTab) {
            0 -> { // Absensi
                item {
                    Text(
                        text = "RIWAYAT PRESENSI HARIAN TERAKHIR:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Hari Ini • Jam 1 (07.30 - 08.10)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Bahasa Arab - Ustadz Rahmat", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(status = if (isUnderThreshold) "A" else "H")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Hari Ini • Tahfidz (07.00 - 07.30)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Halaqah Juz 2 - Ustadz Luqman", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(status = "H")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Kemarin • Jam 4 (09.30 - 10.10)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Fiqih - Ustadz Ahmad Dahlan", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(status = "H")
                            }
                        }
                    }
                }
            }
            1 -> { // Nilai
                item {
                    Text(
                        text = "BUKU NILAI AKADEMIK & TAHFIDZ:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(nilaiList) { nilai ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Mapel: ${nilai.mapelId.replace("MP-", "")} • ${nilai.jenis}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = nilai.catatan ?: "Hasil belajar tuntas",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AlAqshaGreenPrimary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = "${nilai.score}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AlAqshaGreenPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
            else -> { // Akhlak, Prestasi, Pelanggaran
                val catCategory = when (selectedTab) {
                    2 -> "AKHLAK"
                    3 -> "PRESTASI"
                    else -> "PELANGGARAN"
                }
                val filtered = catatanList.filter { it.kategori == catCategory }

                item {
                    Text(
                        text = "CATATAN $catCategory SANTRI:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tidak ada catatan $catCategory tercatat untuk periode ini. Alhamdulillah.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filtered) { item ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.judul, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(item.tanggal, fontSize = 11.sp, color = AlAqshaGold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.deskripsi, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Oleh: ${item.dibuatOleh}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog for WhatsApp message preview
    if (showWaDialog && santri != null) {
        WhatsAppNotificationDialog(
            santriName = santri.namaLengkap,
            parentHp = santri.orangTuaHp,
            percentage = kehadiranPct,
            hadir = hadirCount,
            izin = izinCount,
            sakit = sakitCount,
            alfa = alfaCount,
            onDismiss = { showWaDialog = false }
        )
    }

    // Dialog for submitting Biodata change request (Rule RULE-16)
    if (showBiodataDialog && santri != null) {
        var fieldName by remember { mutableStateOf("noHp") }
        var nilaiBaru by remember { mutableStateOf("") }
        var alasan by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showBiodataDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = AlAqshaGreenPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajukan Perubahan Biodata", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sesuai RULE-16: Perubahan biodata masuk antrean verifikasi Admin & tidak langsung mengubah master data secara sepihak.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = santri.namaLengkap,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Nama Santri") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = if (fieldName == "noHp") santri.orangTuaHp else santri.alamat,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Data Lama Saat Ini") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nilaiBaru,
                        onValueChange = { nilaiBaru = it },
                        label = { Text("Data Baru yang Diajukan") },
                        placeholder = { Text("Nomor HP baru / Alamat baru") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = { Text("Alasan Perubahan") },
                        placeholder = { Text("Contoh: Ganti provider telepon / Pindah domisili") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nilaiBaru.isNotBlank()) {
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.submitBiodataRequest(
                                BiodataRequest(
                                    santriId = santri.id,
                                    pemohon = santri.orangTuaNama,
                                    fieldName = fieldName,
                                    nilaiLama = if (fieldName == "noHp") santri.orangTuaHp else santri.alamat,
                                    nilaiBaru = nilaiBaru,
                                    alasan = alasan,
                                    tanggal = today
                                )
                            )
                            showBiodataDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
                ) {
                    Text("Kirim Permohonan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBiodataDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
