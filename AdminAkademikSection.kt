package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GuruIzin
import com.example.data.model.IzinSantri
import com.example.data.model.Jadwal
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusAlfa
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusIzin
import java.util.UUID

enum class AkademikTab(val title: String) {
    JADWAL("Jadwal Guru"),
    ROMBEL("Rombel & Siswa"),
    PERIZINAN("Perizinan")
}

@Composable
fun AdminAkademikSection(
    viewModel: AlAqshaViewModel,
    initialTab: AkademikTab = AkademikTab.JADWAL
) {
    var selectedTab by remember { mutableStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxWidth()) {
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = Color.Transparent,
            contentColor = AlAqshaGreenPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                    color = AlAqshaGreenPrimary,
                    height = 3.dp
                )
            }
        ) {
            AkademikTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = tab.title,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            AkademikTab.JADWAL -> AdminJadwalView(viewModel)
            AkademikTab.ROMBEL -> AdminRombelView(viewModel)
            AkademikTab.PERIZINAN -> AdminPerizinanView(viewModel)
        }
    }
}

// -----------------------------------------------------------------------------------------
// 3.g: JADWAL GURU
// Hari, Jam Ke, Waktu KBM, Mata Pelajaran, Kelas, Guru Pengampu, Status Aktif
// -----------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminJadwalView(viewModel: AlAqshaViewModel) {
    val jadwalList by viewModel.allJadwal.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()
    val mapelList by viewModel.allMapel.collectAsState()
    val kelasList by viewModel.allKelas.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedJadwal by remember { mutableStateOf<Jadwal?>(null) }
    var jadwalToDelete by remember { mutableStateOf<Jadwal?>(null) }
    var selectedHari by remember { mutableStateOf("SEMUA") }

    val hariOptions = listOf("SEMUA", "SABTU", "AHAD", "SENIN", "SELASA", "RABU", "KAMIS")

    val filteredList = remember(jadwalList, selectedHari) {
        if (selectedHari == "SEMUA") jadwalList
        else jadwalList.filter { it.hari.equals(selectedHari, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("JADWAL MENGAJAR GURU", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AlAqshaGreenPrimary)
                Text("Distribusi Jam KBM & Pengampu", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    selectedJadwal = null
                    showDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ Jadwal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hari Selector Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            hariOptions.take(4).forEach { h ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedHari == h) AlAqshaGreenPrimary else Color(0xFFEEEEEE),
                    border = BorderStroke(1.dp, if (selectedHari == h) AlAqshaGreenPrimary else Color.LightGray),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 2.dp)
                ) {
                    TextButton(
                        onClick = { selectedHari = h },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = h,
                            fontSize = 10.sp,
                            fontWeight = if (selectedHari == h) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedHari == h) Color.White else Color.DarkGray
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            hariOptions.drop(4).forEach { h ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedHari == h) AlAqshaGreenPrimary else Color(0xFFEEEEEE),
                    border = BorderStroke(1.dp, if (selectedHari == h) AlAqshaGreenPrimary else Color.LightGray),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 2.dp)
                ) {
                    TextButton(
                        onClick = { selectedHari = h },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = h,
                            fontSize = 10.sp,
                            fontWeight = if (selectedHari == h) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedHari == h) Color.White else Color.DarkGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Total: ${filteredList.size} Jadwal KBM Terdata", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(6.dp))

        filteredList.forEach { jdw ->
            val guru = guruList.find { it.id == jdw.guruId }
            val mapel = mapelList.find { it.id == jdw.mapelId }
            val waktuKbm = when (jdw.jamKode) {
                "T" -> "07.00 - 07.30 (Tadarus & Setoran Pagi)"
                "1" -> "07.30 - 08.15"
                "2" -> "08.15 - 09.00"
                "3" -> "09.15 - 10.00"
                "4" -> "10.00 - 10.45"
                "5" -> "10.45 - 11.30"
                "6" -> "13.00 - 13.45"
                "7" -> "13.45 - 14.30"
                "8" -> "14.30 - 15.15"
                else -> "Jam Ke-${jdw.jamKode}"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = AlAqshaGreenPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = jdw.jamKode,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AlAqshaGreenPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = mapel?.nama ?: "Mata Pelajaran KMI",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFEDE7F6)
                                ) {
                                    Text(
                                        text = jdw.kelasId,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4527A0),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Pengampu: ${guru?.nama ?: "Ustadz Pengampu"}",
                                fontSize = 11.5.sp,
                                color = AlAqshaGreenDark,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${jdw.hari} • Jam Ke-${jdw.jamKode} ($waktuKbm)",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (jdw.active) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ) {
                            Text(
                                text = if (jdw.active) "Aktif" else "Nonaktif",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (jdw.active) AlAqshaGreenDark else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        IconButton(onClick = {
                            selectedJadwal = jdw
                            showDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AlAqshaGreenPrimary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { jadwalToDelete = jdw }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    // Add/Edit Dialog
    if (showDialog) {
        JadwalFormDialog(
            jadwal = selectedJadwal,
            guruList = guruList,
            mapelList = mapelList,
            kelasList = kelasList.map { it.id },
            onDismiss = { showDialog = false },
            onSave = { updated ->
                viewModel.saveJadwal(updated)
                showDialog = false
            }
        )
    }

    if (jadwalToDelete != null) {
        AlertDialog(
            onDismissRequest = { jadwalToDelete = null },
            title = { Text("Konfirmasi Hapus Jadwal") },
            text = { Text("Apakah Anda yakin ingin menghapus jadwal ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        jadwalToDelete?.let { viewModel.deleteJadwal(it) }
                        jadwalToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { jadwalToDelete = null }) { Text("Batal") }
            }
        )
    }
}

// -----------------------------------------------------------------------------------------
// 3.h: JUMLAH ROMBEL DAN SISWA
// Statistik Rombel/Kelas, Wali Kelas, Kapasitas, Jumlah Siswa Aktif L/P, Total Santri
// -----------------------------------------------------------------------------------------
@Composable
fun AdminRombelView(viewModel: AlAqshaViewModel) {
    val santriList by viewModel.allSantri.collectAsState()
    val kelasList by viewModel.allKelas.collectAsState()

    val totalSantri = santriList.size
    val totalLaki = santriList.count { it.jenisKelamin.uppercase() == "L" }
    val totalPerempuan = santriList.count { it.jenisKelamin.uppercase() == "P" }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("STATISTIK ROMBEL & KESISWAAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AlAqshaGreenPrimary)
        Text("Rekapitulasi Rombongan Belajar & Rasio Santri", fontSize = 15.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        // Summary Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Total Santri",
                value = "$totalSantri",
                subtitle = "Aktif di Sistem",
                accentColor = AlAqshaGreenPrimary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Santri Putra (L)",
                value = "$totalLaki",
                subtitle = "Rayon Putra",
                accentColor = Color(0xFF1976D2),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Santri Putri (P)",
                value = "$totalPerempuan",
                subtitle = "Rayon Putri",
                accentColor = Color(0xFFC2185B),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Rincian per Rombongan Belajar (Rombel):", fontWeight = FontWeight.Bold, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(8.dp))

        kelasList.forEach { kelas ->
            val santriInClass = santriList.filter { it.kelasId == kelas.id || it.kelasId == kelas.nama }
            val countL = santriInClass.count { it.jenisKelamin.uppercase() == "L" }
            val countP = santriInClass.count { it.jenisKelamin.uppercase() == "P" }
            val countTotal = santriInClass.size
            val kapasitas = kelas.kapasitas

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AlAqshaGreenPrimary.copy(alpha = 0.12f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Class, contentDescription = null, tint = AlAqshaGreenPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(kelas.nama, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Tingkat: ${kelas.tingkat} • Wali: ${kelas.waliKelasNama}", fontSize = 11.5.sp, color = Color.Gray)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (countTotal <= kapasitas) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ) {
                            Text(
                                text = "$countTotal / $kapasitas Kursi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (countTotal <= kapasitas) AlAqshaGreenDark else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Text("Siswa L: $countL", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1976D2))
                            Text("•", color = Color.Gray)
                            Text("Siswa P: $countP", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFC2185B))
                            Text("•", color = Color.Gray)
                            Text("Sisa Kapasitas: ${maxOf(0, kapasitas - countTotal)}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 3.i: PERIZINAN
// Daftar Izin Santri & Izin Guru, Status Approved/Pending/Rejected, Detail Alasan & Riwayat
// -----------------------------------------------------------------------------------------
@Composable
fun AdminPerizinanView(viewModel: AlAqshaViewModel) {
    val izinSantriList by viewModel.allIzinSantri.collectAsState()
    val guruIzinList by viewModel.allGuruIzin.collectAsState()
    val santriList by viewModel.allSantri.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()

    var subTab by remember { mutableStateOf("SANTRI") } // SANTRI, GURU

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("PUSAT PERIZINAN TERPADU", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AlAqshaGreenPrimary)
                Text("Dispensasi, Sakit & Izin Keluar Kampus", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Row {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (subTab == "SANTRI") AlAqshaGreenPrimary else Color(0xFFEEEEEE),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    TextButton(onClick = { subTab = "SANTRI" }, modifier = Modifier.height(34.dp)) {
                        Text("Izin Santri", fontSize = 11.sp, color = if (subTab == "SANTRI") Color.White else Color.DarkGray)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (subTab == "GURU") AlAqshaGreenPrimary else Color(0xFFEEEEEE)
                ) {
                    TextButton(onClick = { subTab = "GURU" }, modifier = Modifier.height(34.dp)) {
                        Text("Izin Guru", fontSize = 11.sp, color = if (subTab == "GURU") Color.White else Color.DarkGray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (subTab == "SANTRI") {
            Text("Daftar Pengajuan Izin Santri (${izinSantriList.size}):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))

            if (izinSantriList.isEmpty()) {
                Text("Tidak ada data izin santri aktif.", fontSize = 12.sp, color = Color.Gray)
            } else {
                izinSantriList.forEach { izin ->
                    val santri = santriList.find { it.id == izin.santriId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(santri?.namaLengkap ?: "Santri Al Aqsha", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Jenis: ${izin.jenis} • Sumber: ${izin.sumber}", fontSize = 11.5.sp, color = Color.Gray)
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (izin.status.uppercase()) {
                                        "APPROVED" -> Color(0xFFE8F5E9)
                                        "PENDING" -> Color(0xFFFFF8E1)
                                        else -> Color(0xFFFFEBEE)
                                    }
                                ) {
                                    Text(
                                        text = izin.status,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = when (izin.status.uppercase()) {
                                            "APPROVED" -> AlAqshaGreenDark
                                            "PENDING" -> Color(0xFFF57F17)
                                            else -> Color(0xFFC62828)
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Periode: ${izin.mulai} s.d ${izin.selesai}", fontSize = 11.sp, color = Color.DarkGray)
                            Text("Alasan: ${izin.alasan}", fontSize = 11.sp, color = Color.DarkGray)
                            Text("Disetujui Oleh: ${izin.approvedBy}", fontSize = 10.5.sp, color = AlAqshaGreenDark)
                        }
                    }
                }
            }
        } else {
            Text("Daftar Izin & Dispensasi Guru (${guruIzinList.size}):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))

            if (guruIzinList.isEmpty()) {
                Text("Tidak ada data izin guru aktif.", fontSize = 12.sp, color = Color.Gray)
            } else {
                guruIzinList.forEach { gIzin ->
                    val guru = guruList.find { it.id == gIzin.guruId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(guru?.nama ?: "Ustadz Guru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Tanggal: ${gIzin.tanggal}", fontSize = 11.5.sp, color = Color.Gray)
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (gIzin.status.uppercase()) {
                                        "APPROVED" -> Color(0xFFE8F5E9)
                                        "PENDING" -> Color(0xFFFFF8E1)
                                        else -> Color(0xFFFFEBEE)
                                    }
                                ) {
                                    Text(
                                        text = gIzin.status,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = when (gIzin.status.uppercase()) {
                                            "APPROVED" -> AlAqshaGreenDark
                                            "PENDING" -> Color(0xFFF57F17)
                                            else -> Color(0xFFC62828)
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Jam: ${gIzin.jamMulai} - ${gIzin.jamSelesai}", fontSize = 11.sp, color = Color.DarkGray)
                            Text("Alasan: ${gIzin.alasan}", fontSize = 11.sp, color = Color.DarkGray)
                            gIzin.guruInfalId?.let { infalId ->
                                val infal = guruList.find { it.id == infalId }
                                Text("Guru Pengganti (Infal): ${infal?.nama ?: infalId}", fontSize = 11.sp, color = AlAqshaGreenPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JadwalFormDialog(
    jadwal: Jadwal?,
    guruList: List<com.example.data.model.Guru>,
    mapelList: List<com.example.data.model.MataPelajaran>,
    kelasList: List<String>,
    onDismiss: () -> Unit,
    onSave: (Jadwal) -> Unit
) {
    val hariOptions = listOf("SABTU", "AHAD", "SENIN", "SELASA", "RABU", "KAMIS")
    val jamOptions = listOf("T", "1", "2", "3", "4", "5", "6", "7", "8")

    var selectedHari by remember { mutableStateOf(jadwal?.hari ?: "SABTU") }
    var selectedJam by remember { mutableStateOf(jadwal?.jamKode ?: "1") }
    var selectedKelas by remember { mutableStateOf(jadwal?.kelasId ?: kelasList.firstOrNull() ?: "X-A") }
    var selectedMapelId by remember { mutableStateOf(jadwal?.mapelId ?: mapelList.firstOrNull()?.id ?: "") }
    var selectedGuruId by remember { mutableStateOf(jadwal?.guruId ?: guruList.firstOrNull()?.id ?: "") }
    var isActive by remember { mutableStateOf(jadwal?.active ?: true) }

    var hariExpanded by remember { mutableStateOf(false) }
    var jamExpanded by remember { mutableStateOf(false) }
    var kelasExpanded by remember { mutableStateOf(false) }
    var mapelExpanded by remember { mutableStateOf(false) }
    var guruExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (jadwal == null) "Tambah Jadwal KBM" else "Edit Jadwal KBM", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Hari
                ExposedDropdownMenuBox(expanded = hariExpanded, onExpandedChange = { hariExpanded = !hariExpanded }) {
                    OutlinedTextField(
                        value = selectedHari,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hari") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hariExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = hariExpanded, onDismissRequest = { hariExpanded = false }) {
                        hariOptions.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt) }, onClick = { selectedHari = opt; hariExpanded = false })
                        }
                    }
                }

                // Jam Ke
                ExposedDropdownMenuBox(expanded = jamExpanded, onExpandedChange = { jamExpanded = !jamExpanded }) {
                    OutlinedTextField(
                        value = "Jam Ke-$selectedJam",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jam Pelajaran") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jamExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = jamExpanded, onDismissRequest = { jamExpanded = false }) {
                        jamOptions.forEach { opt ->
                            DropdownMenuItem(text = { Text("Jam Ke-$opt") }, onClick = { selectedJam = opt; jamExpanded = false })
                        }
                    }
                }

                // Kelas
                ExposedDropdownMenuBox(expanded = kelasExpanded, onExpandedChange = { kelasExpanded = !kelasExpanded }) {
                    OutlinedTextField(
                        value = selectedKelas,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kelas") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kelasExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = kelasExpanded, onDismissRequest = { kelasExpanded = false }) {
                        kelasList.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt) }, onClick = { selectedKelas = opt; kelasExpanded = false })
                        }
                    }
                }

                // Mapel
                val currentMapel = mapelList.find { it.id == selectedMapelId }
                ExposedDropdownMenuBox(expanded = mapelExpanded, onExpandedChange = { mapelExpanded = !mapelExpanded }) {
                    OutlinedTextField(
                        value = currentMapel?.nama ?: "Pilih Mapel",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mata Pelajaran") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mapelExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = mapelExpanded, onDismissRequest = { mapelExpanded = false }) {
                        mapelList.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt.nama) }, onClick = { selectedMapelId = opt.id; mapelExpanded = false })
                        }
                    }
                }

                // Guru
                val currentGuru = guruList.find { it.id == selectedGuruId }
                ExposedDropdownMenuBox(expanded = guruExpanded, onExpandedChange = { guruExpanded = !guruExpanded }) {
                    OutlinedTextField(
                        value = currentGuru?.nama ?: "Pilih Guru",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Guru Pengampu") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = guruExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = guruExpanded, onDismissRequest = { guruExpanded = false }) {
                        guruList.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt.nama) }, onClick = { selectedGuruId = opt.id; guruExpanded = false })
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Aktif", fontWeight = FontWeight.SemiBold)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = Jadwal(
                        id = jadwal?.id ?: UUID.randomUUID().toString(),
                        hari = selectedHari,
                        jamKode = selectedJam,
                        kelasId = selectedKelas,
                        mapelId = selectedMapelId,
                        guruId = selectedGuruId,
                        active = isActive
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
            ) {
                Text("Simpan Jadwal")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
