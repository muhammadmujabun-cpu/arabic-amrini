package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.model.Guru
import com.example.data.model.SesiKbm
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.screens.admin.AdminAkademikSection
import com.example.ui.screens.admin.AdminLedgerSections
import com.example.ui.screens.admin.AdminPegawaiSection
import com.example.ui.screens.admin.AdminSantriSection
import com.example.ui.screens.admin.AkademikTab
import com.example.ui.screens.admin.LedgerType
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

enum class AdminTab(val title: String, val subtitle: String) {
    PEGAWAI("Daftar Pegawai", "Biodata, Status GTY/GTT & Kredensial"),
    SANTRI("Daftar Santri", "Biodata 7-Tingkat, Asal Sekolah & Ortu"),
    LEDGER_NILAI("Ledger Nilai", "Nilai Sem 1, Sem 2 & Kelulusan"),
    LEDGER_AKHLAK("Ledger Akhlak", "Jama'ah, Disiplin & Pelanggaran"),
    LEDGER_UNIT("Ledger Unit", "Bahasa, Kitab Turats & Tahfidz"),
    LEDGER_ABSENSI("Ledger Absensi", "Rekap H/I/S/A & Peringatan SP"),
    JADWAL("Jadwal Guru", "Jadwal Mengajar KBM"),
    ROMBEL("Rombel & Siswa", "Statistik Kelas & Rasio Santri"),
    PERIZINAN("Perizinan", "Pusat Dispensasi & Izin Santri/Guru"),
    OPERASIONAL("Operasional", "Kontrol Sistem, Sesi & Log")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    var activeAdminTab by remember { mutableStateOf(AdminTab.PEGAWAI) }

    // Dialog states for operational
    var showRekap07Dialog by remember { mutableStateOf(false) }
    var assigningInfalForSesi by remember { mutableStateOf<SesiKbm?>(null) }
    var showTeacherLeaveDialog by remember { mutableStateOf(false) }

    val santriList by viewModel.allSantri.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()
    val kelasList by viewModel.allKelas.collectAsState()
    val mapelList by viewModel.allMapel.collectAsState()
    val sesiList by viewModel.sesiToday.collectAsState()
    val auditLogs by viewModel.allAuditLogs.collectAsState()
    val whatsAppLogs by viewModel.allWhatsAppLogs.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Portal Administrator Header Banner
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AlAqshaGreenPrimary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PANEL ADMINISTRATOR AL AQSHA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = activeAdminTab.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = activeAdminTab.subtitle,
                                fontSize = 11.5.sp,
                                color = Color.Gray
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AlAqshaGold.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, AlAqshaGold.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Admin Master",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Horizontal Scrolling Filter Tabs for 9 core requirements + operasional
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminTab.values().forEach { tab ->
                            val isSelected = activeAdminTab == tab
                            FilterChip(
                                selected = isSelected,
                                onClick = { activeAdminTab = tab },
                                label = {
                                    Text(
                                        text = tab.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AlAqshaGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Active Section Content
        item {
            when (activeAdminTab) {
                AdminTab.PEGAWAI -> AdminPegawaiSection(viewModel = viewModel)
                AdminTab.SANTRI -> AdminSantriSection(viewModel = viewModel)
                AdminTab.LEDGER_NILAI -> AdminLedgerSections(viewModel = viewModel, initialTab = LedgerType.NILAI)
                AdminTab.LEDGER_AKHLAK -> AdminLedgerSections(viewModel = viewModel, initialTab = LedgerType.AKHLAK)
                AdminTab.LEDGER_UNIT -> AdminLedgerSections(viewModel = viewModel, initialTab = LedgerType.UNIT)
                AdminTab.LEDGER_ABSENSI -> AdminLedgerSections(viewModel = viewModel, initialTab = LedgerType.ABSENSI)
                AdminTab.JADWAL -> AdminAkademikSection(viewModel = viewModel, initialTab = AkademikTab.JADWAL)
                AdminTab.ROMBEL -> AdminAkademikSection(viewModel = viewModel, initialTab = AkademikTab.ROMBEL)
                AdminTab.PERIZINAN -> AdminAkademikSection(viewModel = viewModel, initialTab = AkademikTab.PERIZINAN)
                AdminTab.OPERASIONAL -> {
                    // Operational Dashboard Tools
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Quick Action Buttons: [REKAP 07.00] [PENGAJUAN IZIN GURU]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showRekap07Dialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("REKAP 07.00 KBM", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { showTeacherLeaveDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.EventNote, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+ Izin Guru (6 Jam)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Background Jobs Card
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, AlAqshaGreenPrimary.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "ENGINE OTOMATISASI & BACKGROUND JOBS",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlAqshaGreenPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Jalankan worker terjadwal untuk validasi kalender, pembuatan sesi KBM, dan pemindaian kehadiran santri <75%:",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.generateDailySessions("2026-09-17", "KAMIS") },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenDark),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Generate Sesi Kamis", fontSize = 10.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.generateDailySessions("2026-09-18", "JUMAT") },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusAlfa),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Tes Libur Jumat", fontSize = 10.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.runLowAttendanceScan("September 2026") },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGold),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Jalankan Scan Kehadiran <75% & Kirim WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // WhatsApp Logs Card
                        if (whatsAppLogs.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("LOG PENGIRIMAN NOTIFIKASI WHATSAPP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AlAqshaGreenDark)
                                        Text("${whatsAppLogs.size} Terkirim", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusHadir)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    whatsAppLogs.take(3).forEach { wa ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("${wa.recipient} (${wa.phoneNumber})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Text(wa.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StatusHadir)
                                                }
                                                Text(wa.content.take(100) + "...", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("${wa.timestamp} • ${wa.providerResponse}", fontSize = 9.sp, color = Color.Gray)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Audit Log
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = AlAqshaGreenPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("AUDIT TRAIL LOG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AlAqshaGreenDark)
                                    }
                                    Text("${auditLogs.size} Event", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AlAqshaGold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                auditLogs.take(4).forEach { log ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(log.action, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Text(log.actor, fontSize = 10.sp, color = AlAqshaGreenDark)
                                            }
                                            Text(log.detail, fontSize = 10.sp, color = Color.DarkGray)
                                            Text(log.timestamp, fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Rekap 07.00
    if (showRekap07Dialog) {
        val countOpen = sesiList.count { it.status == "OPEN" }
        val countScheduled = sesiList.count { it.status == "SCHEDULED" }
        val countTeacherAbsent = sesiList.count { it.status == "TEACHER_ABSENT" }
        val countInfal = sesiList.count { it.status == "SUBSTITUTE_ASSIGNED" }

        AlertDialog(
            onDismissRequest = { showRekap07Dialog = false },
            title = { Text("REKAP 07.00 KBM HARI INI", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total Sesi KBM Terjadwal: ${sesiList.size}", fontWeight = FontWeight.SemiBold)
                    Text("• Sesi Sedang Berjalan: $countOpen", color = StatusHadir)
                    Text("• Sesi Menunggu Jadwal: $countScheduled", color = Color.Gray)
                    Text("• Guru Tidak Hadir: $countTeacherAbsent", color = StatusAlfa)
                    Text("• Guru Pengganti (Infal): $countInfal", color = AlAqshaGold)
                }
            },
            confirmButton = {
                Button(onClick = { showRekap07Dialog = false }, colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)) {
                    Text("Tutup")
                }
            }
        )
    }

    // Dialog: Teacher Leave Request
    if (showTeacherLeaveDialog) {
        var selectedGuru by remember { mutableStateOf<Guru?>(guruList.firstOrNull()) }
        var hoursBefore by remember { mutableStateOf("8.0") }
        var alasan by remember { mutableStateOf("") }
        var isEmergency by remember { mutableStateOf(false) }
        var expandedGuru by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showTeacherLeaveDialog = false },
            title = { Text("Pengajuan Izin Guru", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = expandedGuru,
                        onExpandedChange = { expandedGuru = !expandedGuru }
                    ) {
                        OutlinedTextField(
                            value = selectedGuru?.nama ?: "Pilih Guru",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Guru") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGuru) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedGuru,
                            onDismissRequest = { expandedGuru = false }
                        ) {
                            guruList.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text("${g.nama} (${g.nip})") },
                                    onClick = {
                                        selectedGuru = g
                                        expandedGuru = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hoursBefore,
                        onValueChange = { hoursBefore = it },
                        label = { Text("Waktu Pengajuan Sebelum Sesi (Jam)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = { Text("Alasan Berhalangan Hadir") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(
                            checked = isEmergency,
                            onCheckedChange = { isEmergency = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Otorisasi Darurat / Emergency (Bypass 6 Jam)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hours = hoursBefore.toDoubleOrNull() ?: 8.0
                        if (selectedGuru != null && alasan.isNotBlank()) {
                            viewModel.submitGuruIzin(
                                guruId = selectedGuru!!.id,
                                tanggal = "2026-09-12",
                                jamMulai = "08:50",
                                jamSelesai = "09:30",
                                alasan = alasan,
                                hoursBeforeSession = hours,
                                isEmergency = isEmergency,
                                actor = "Biro Akademik / Guru",
                                onResult = { success, _ ->
                                    if (success) showTeacherLeaveDialog = false
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
                ) {
                    Text("Ajukan Izin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTeacherLeaveDialog = false }) { Text("Batal") }
            }
        )
    }
}
