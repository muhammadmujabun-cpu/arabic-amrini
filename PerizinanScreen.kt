package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.example.data.model.Guru
import com.example.data.model.GuruIzin
import com.example.data.model.IzinSantri
import com.example.data.model.Santri
import com.example.ui.AlAqshaViewModel
import com.example.ui.ApplicantType
import com.example.ui.PerizinanViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenLight
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusAlfa
import com.example.ui.theme.StatusAlfaBg
import com.example.ui.theme.StatusDispen
import com.example.ui.theme.StatusDispenBg
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirBg
import com.example.ui.theme.StatusIzin
import com.example.ui.theme.StatusIzinBg
import com.example.ui.theme.StatusSakit
import com.example.ui.theme.StatusSakitBg
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PerizinanScreen(
    viewModel: AlAqshaViewModel,
    perizinanViewModel: PerizinanViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()
    val izinSantriList by viewModel.allIzinSantri.collectAsState()
    val guruIzinList by viewModel.allGuruIzin.collectAsState()

    var selectedMainTab by remember { mutableStateOf(0) } // 0: Formulir Pengajuan, 1: Status Tracking

    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Module Header Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MODUL PERIZINAN TERPADU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Layanan Izin Santri & Asatidz",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tersinkronisasi otomatis ke Sesi KBM & Jejak Audit",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AlAqshaGreenPrimary.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = AlAqshaGreenPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SOP Rule-04",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlAqshaGreenPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick Statistics Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Izin Santri Aktif",
                            value = "${izinSantriList.size}",
                            subtitle = "Hari Ini",
                            icon = Icons.Default.ExitToApp,
                            accentColor = StatusIzin,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Izin Asatidz",
                            value = "${guruIzinList.size}",
                            subtitle = "Perlu Infal",
                            icon = Icons.Default.School,
                            accentColor = AlAqshaGold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tab Navigation: Form Pengajuan vs Status Tracking
                    TabRow(
                        selectedTabIndex = selectedMainTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = AlAqshaGreenPrimary
                    ) {
                        Tab(
                            selected = selectedMainTab == 0,
                            onClick = { selectedMainTab = 0 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Formulir Izin", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        )
                        Tab(
                            selected = selectedMainTab == 1,
                            onClick = { selectedMainTab = 1 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Status Tracking (${izinSantriList.size + guruIzinList.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        if (selectedMainTab == 0) {
            // ================= FORMULIR PENGAJUAN IZIN (STATEFUL) =================
            item {
                PerizinanFormCard(
                    santriList = santriList,
                    guruList = guruList,
                    todayStr = todayStr,
                    onSubmitSantriIzin = { santriId, jenis, subjenis, startDate, endDate, alasan, penjamin ->
                        viewModel.submitIzinSantri(
                            santriId = santriId,
                            jenis = jenis,
                            subjenis = if (penjamin.isNotBlank()) "$subjenis • Penjamin: $penjamin" else subjenis,
                            mulai = startDate,
                            selesai = endDate,
                            alasan = alasan,
                            sumber = "PORTAL_PERIZINAN",
                            actor = "Biro Pengasuhan & Keasramaan"
                        )
                        selectedMainTab = 1 // Switch to tracking view
                    },
                    onSubmitStaffIzin = { guruId, date, startTime, endTime, alasan, hoursBefore, isEmergency ->
                        viewModel.submitGuruIzin(
                            guruId = guruId,
                            tanggal = date,
                            jamMulai = startTime,
                            jamSelesai = endTime,
                            alasan = alasan,
                            hoursBeforeSession = hoursBefore,
                            isEmergency = isEmergency,
                            actor = "Staff Asatidz",
                            onResult = { success, msg ->
                                if (success) {
                                    selectedMainTab = 1
                                }
                            }
                        )
                    }
                )
            }
        } else {
            // ================= STATUS TRACKING SECTION =================
            item {
                PerizinanTrackingSection(
                    santriList = santriList,
                    guruList = guruList,
                    izinSantriList = izinSantriList,
                    guruIzinList = guruIzinList
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PerizinanFormCard(
    santriList: List<Santri>,
    guruList: List<Guru>,
    todayStr: String,
    onSubmitSantriIzin: (
        santriId: String,
        jenis: String,
        subjenis: String,
        startDate: String,
        endDate: String,
        alasan: String,
        penjamin: String
    ) -> Unit,
    onSubmitStaffIzin: (
        guruId: String,
        date: String,
        startTime: String,
        endTime: String,
        alasan: String,
        hoursBefore: Double,
        isEmergency: Boolean
    ) -> Unit
) {
    // Stateful form state
    var applicantType by remember { mutableStateOf(ApplicantType.SANTRI) }

    // Santri Form State
    var selectedSantri by remember { mutableStateOf<Santri?>(santriList.firstOrNull()) }
    var jenisIzin by remember { mutableStateOf("PULANG") } // PULANG, SAKIT, DISPEN, KHUSUS
    var subjenis by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(todayStr) }
    var endDate by remember { mutableStateOf(todayStr) }
    var durationDays by remember { mutableStateOf(1) }
    var alasan by remember { mutableStateOf("") }
    var penjamin by remember { mutableStateOf("") }
    var expandedSantriDropdown by remember { mutableStateOf(false) }

    // Staff Form State
    var selectedGuru by remember { mutableStateOf<Guru?>(guruList.firstOrNull()) }
    var staffDate by remember { mutableStateOf(todayStr) }
    var startTime by remember { mutableStateOf("07:30") }
    var endTime by remember { mutableStateOf("11:30") }
    var staffAlasan by remember { mutableStateOf("") }
    var hoursBefore by remember { mutableStateOf("8.0") }
    var isEmergency by remember { mutableStateOf(false) }
    var expandedGuruDropdown by remember { mutableStateOf(false) }

    // Form validation error
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "FORMULIR PENGAJUAN SURAT IZIN RESMI",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AlAqshaGreenPrimary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Applicant Type Switcher (Santri vs Staff Asatidz)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = applicantType == ApplicantType.SANTRI,
                    onClick = {
                        applicantType = ApplicantType.SANTRI
                        errorMessage = null
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Izin Santri (Siswa)", fontWeight = FontWeight.Bold)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlAqshaGreenPrimary,
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = applicantType == ApplicantType.STAFF,
                    onClick = {
                        applicantType = ApplicantType.STAFF
                        errorMessage = null
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Izin Staff (Asatidz)", fontWeight = FontWeight.Bold)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlAqshaGold,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (applicantType == ApplicantType.SANTRI) {
                // ================= SANTRI FORM =================
                // 1. Santri Picker
                ExposedDropdownMenuBox(
                    expanded = expandedSantriDropdown,
                    onExpandedChange = { expandedSantriDropdown = !expandedSantriDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedSantri?.let { "${it.namaLengkap} (${it.nis} - Kelas ${it.kelasId.replace("KLS-", "")})" }
                            ?: "Pilih Santri",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Nama Santri") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSantriDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSantriDropdown,
                        onDismissRequest = { expandedSantriDropdown = false }
                    ) {
                        santriList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.namaLengkap} (${s.nis} • Kelas ${s.kelasId.replace("KLS-", "")})") },
                                onClick = {
                                    selectedSantri = s
                                    penjamin = s.orangTuaNama
                                    expandedSantriDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Kategori Izin Chips
                Text(
                    text = "Kategori / Jenis Izin:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf(
                        Pair("PULANG", "Izin Pulang"),
                        Pair("SAKIT", "Sakit Poskestren"),
                        Pair("DISPEN", "Dispensasi Kegiatan"),
                        Pair("KHUSUS", "Izin Khusus / Walimah")
                    )
                    categories.forEach { (catKey, catLabel) ->
                        val isSelected = jenisIzin == catKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { jenisIzin = catKey },
                            label = { Text(catLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (catKey) {
                                    "PULANG" -> StatusIzin
                                    "SAKIT" -> StatusSakit
                                    "DISPEN" -> StatusDispen
                                    else -> AlAqshaGreenPrimary
                                },
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Date Range Fields
                Text(
                    text = "Rentang Tanggal Izin (Mulai s.d. Selesai):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Tgl Mulai (YYYY-MM-DD)") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("Tgl Selesai (YYYY-MM-DD)") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Duration Helper Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Pair(1, "1 Hari"),
                        Pair(2, "2 Hari"),
                        Pair(3, "3 Hari"),
                        Pair(7, "1 Pekan")
                    ).forEach { (days, label) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (durationDays == days) AlAqshaGreenPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (durationDays == days) AlAqshaGreenPrimary else Color.Transparent),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    durationDays = days
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    val cal = Calendar.getInstance()
                                    startDate = sdf.format(cal.time)
                                    cal.add(Calendar.DAY_OF_YEAR, days - 1)
                                    endDate = sdf.format(cal.time)
                                }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (durationDays == days) FontWeight.Bold else FontWeight.Normal,
                                color = if (durationDays == days) AlAqshaGreenPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 6.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Subjenis / Keperluan
                OutlinedTextField(
                    value = subjenis,
                    onValueChange = { subjenis = it },
                    label = { Text("Keperluan Spesifik") },
                    placeholder = { Text("Contoh: Menghadiri Walimatul 'Ursy / Lomba MQK") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Alasan Lengkap
                OutlinedTextField(
                    value = alasan,
                    onValueChange = { alasan = it },
                    label = { Text("Alasan Lengkap Perizinan *") },
                    placeholder = { Text("Jelaskan alasan izin secara rinci dan objektif") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 6. Penjamin / Penjemput
                OutlinedTextField(
                    value = penjamin,
                    onValueChange = { penjamin = it },
                    label = { Text("Nama Penjamin / Penjemput Resmi") },
                    placeholder = { Text("Nama Wali / Orang Tua yang menjemput") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // ================= STAFF / ASATIDZ FORM =================
                // 1. Asatidz Picker
                ExposedDropdownMenuBox(
                    expanded = expandedGuruDropdown,
                    onExpandedChange = { expandedGuruDropdown = !expandedGuruDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedGuru?.let { "${it.nama} (${it.nip} - ${it.mataPelajaranUtama})" } ?: "Pilih Ustadz",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Ustadz Pengampu") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGuruDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedGuruDropdown,
                        onDismissRequest = { expandedGuruDropdown = false }
                    ) {
                        guruList.forEach { g ->
                            DropdownMenuItem(
                                text = { Text("${g.nama} (${g.mataPelajaranUtama})") },
                                onClick = {
                                    selectedGuru = g
                                    expandedGuruDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Tanggal & Jam Sesi
                OutlinedTextField(
                    value = staffDate,
                    onValueChange = { staffDate = it },
                    label = { Text("Tanggal Izin (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Jam Mulai (HH:mm)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("Jam Selesai (HH:mm)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Waktu Pengajuan Sebelum Sesi (Rule-09: Min 6 Jam)
                OutlinedTextField(
                    value = hoursBefore,
                    onValueChange = { hoursBefore = it },
                    label = { Text("Pengajuan Berapa Jam Sebelum Sesi? (Min 6 Jam)") },
                    placeholder = { Text("Contoh: 8.0") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Alasan
                OutlinedTextField(
                    value = staffAlasan,
                    onValueChange = { staffAlasan = it },
                    label = { Text("Alasan Berhalangan Hadir *") },
                    placeholder = { Text("Contoh: Dinas pondok / Sakit mendadak") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Emergency Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = isEmergency,
                        onCheckedChange = { isEmergency = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Kategori Darurat / Emergency (Bypass Aturan 6 Jam)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isEmergency) StatusAlfa else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Memerlukan konfirmasi dari Kepala Sekolah / KMMI",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Error display
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StatusAlfaBg,
                    border = BorderStroke(1.dp, StatusAlfa.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAlfa, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(errorMessage!!, color = StatusAlfa, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Submit Button
            Button(
                onClick = {
                    if (applicantType == ApplicantType.SANTRI) {
                        if (selectedSantri == null) {
                            errorMessage = "Silakan pilih santri terlebih dahulu!"
                        } else if (alasan.isBlank()) {
                            errorMessage = "Alasan perizinan wajib diisi lengkap!"
                        } else {
                            errorMessage = null
                            onSubmitSantriIzin(
                                selectedSantri!!.id,
                                jenisIzin,
                                subjenis,
                                startDate,
                                endDate,
                                alasan,
                                penjamin
                            )
                        }
                    } else {
                        if (selectedGuru == null) {
                            errorMessage = "Silakan pilih ustadz pengampu!"
                        } else if (staffAlasan.isBlank()) {
                            errorMessage = "Alasan berhalangan wajib diisi!"
                        } else {
                            val hours = hoursBefore.toDoubleOrNull() ?: 8.0
                            if (hours < 6.0 && !isEmergency) {
                                errorMessage = "Aturan Rule-09: Pengajuan reguler harus minimal 6 jam sebelum sesi. Centang 'Kategori Darurat' jika kondisi mendesak."
                            } else {
                                errorMessage = null
                                onSubmitStaffIzin(
                                    selectedGuru!!.id,
                                    staffDate,
                                    startTime,
                                    endTime,
                                    staffAlasan,
                                    hours,
                                    isEmergency
                                )
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (applicantType == ApplicantType.SANTRI) AlAqshaGreenPrimary else AlAqshaGold
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (applicantType == ApplicantType.SANTRI) "KIRIM PERMOHONAN IZIN SANTRI" else "AJUKAN IZIN ASATIDZ (GURU INFAL)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PerizinanTrackingSection(
    santriList: List<Santri>,
    guruList: List<Guru>,
    izinSantriList: List<IzinSantri>,
    guruIzinList: List<GuruIzin>
) {
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, APPROVED, PENDING, SAKIT, DISPEN

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Filter Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Pair("ALL", "Semua (${izinSantriList.size + guruIzinList.size})"),
                Pair("APPROVED", "Disetujui"),
                Pair("PENDING", "Menunggu"),
                Pair("SAKIT", "Sakit"),
                Pair("DISPEN", "Dispen")
            ).forEach { (fKey, fLabel) ->
                val isSelected = statusFilter == fKey
                FilterChip(
                    selected = isSelected,
                    onClick = { statusFilter = fKey },
                    label = { Text(fLabel, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlAqshaGreenPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Section: Izin Santri Trackers
        Text(
            text = "DAFTAR TRACKING STATUS PERIZINAN SANTRI:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val filteredSantriIzin = izinSantriList.filter {
            when (statusFilter) {
                "ALL" -> true
                "APPROVED" -> it.status == "APPROVED"
                "PENDING" -> it.status == "PENDING"
                "SAKIT" -> it.jenis == "SAKIT"
                "DISPEN" -> it.jenis == "DISPEN"
                else -> true
            }
        }

        if (filteredSantriIzin.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tidak ada riwayat perizinan santri pada filter ini.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            filteredSantriIzin.forEach { izin ->
                val santri = santriList.find { it.id == izin.santriId }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(status = if (izin.jenis == "SAKIT") "S" else "I", labelOverride = izin.jenis)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = santri?.namaLengkap ?: "Santri (${izin.santriId})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            // Tracking Status Badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (izin.status == "APPROVED") StatusHadirBg else AlAqshaGold.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, (if (izin.status == "APPROVED") StatusHadir else AlAqshaGold).copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (izin.status == "APPROVED") "DISETUJUI & AKTIF" else "PROSES VERIFIKASI",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (izin.status == "APPROVED") StatusHadir else AlAqshaGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Alasan: ${izin.alasan}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!izin.subjenis.isNullOrBlank()) {
                            Text(
                                text = "Keterangan: ${izin.subjenis}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Visual Stepper for Perizinan Tracking Flow
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrackingStepItem(label = "1. Pengajuan", isCompleted = true)
                            Text("→", color = Color.Gray, fontSize = 11.sp)
                            TrackingStepItem(label = "2. Pengasuhan", isCompleted = true)
                            Text("→", color = Color.Gray, fontSize = 11.sp)
                            TrackingStepItem(label = "3. KBM Terkunci", isCompleted = izin.status == "APPROVED")
                            Text("→", color = Color.Gray, fontSize = 11.sp)
                            TrackingStepItem(label = "4. Selesai", isCompleted = false)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Rentang: ${izin.mulai} s.d. ${izin.selesai}",
                                fontSize = 11.sp,
                                color = AlAqshaGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Disahkan: ${izin.approvedBy}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section: Izin Asatidz / Staff Trackers
        Text(
            text = "DAFTAR TRACKING STATUS IZIN ASATIDZ (GURU):",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        guruIzinList.forEach { gIzin ->
            val guru = guruList.find { it.id == gIzin.guruId }
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = guru?.nama ?: "Ustadz (${gIzin.guruId})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mapel: ${guru?.mataPelajaranUtama ?: "-"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (gIzin.isEmergency) StatusAlfaBg else StatusHadirBg,
                            border = BorderStroke(1.dp, (if (gIzin.isEmergency) StatusAlfa else StatusHadir).copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (gIzin.isEmergency) "DARURAT (INFAL SEGERA)" else "STATUS: ${gIzin.status}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (gIzin.isEmergency) StatusAlfa else StatusHadir,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Alasan: ${gIzin.alasan}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Sesi Terdampak: ${gIzin.tanggal} (${gIzin.jamMulai} - ${gIzin.jamSelesai})",
                        fontSize = 11.sp,
                        color = AlAqshaGreenDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun TrackingStepItem(label: String, isCompleted: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (isCompleted) StatusHadir else Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal,
            color = if (isCompleted) StatusHadir else Color.Gray
        )
    }
}
