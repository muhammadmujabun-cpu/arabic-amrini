package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.Absensi
import com.example.data.model.Santri
import com.example.data.model.SesiKbm
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.CameraAttendanceDialog
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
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

@Composable
fun GuruScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val sesiList by viewModel.sesiToday.collectAsState()
    val santriList by viewModel.allSantri.collectAsState()
    val activeSesiId by viewModel.activeSesiId.collectAsState()

    val currentSesi = sesiList.find { it.id == activeSesiId } ?: sesiList.firstOrNull()

    // Local attendance state for current session
    val attendanceMap = remember { mutableStateMapOf<String, String>() }
    val lockedSourceMap = remember { mutableStateMapOf<String, String>() }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var showCameraDialog by remember { mutableStateOf(false) }

    // Synchronize initial attendance from database or seed
    LaunchedEffect(currentSesi?.id, santriList) {
        if (currentSesi != null) {
            // Muhammad Ali has Izin Pengasuhan, Abdullah has Sakit OPPMA, Zaid has Dispen OPPMA
            santriList.forEach { s ->
                when (s.id) {
                    "SAN-002" -> {
                        attendanceMap[s.id] = "I"
                        lockedSourceMap[s.id] = "Izin Pengasuhan"
                    }
                    "SAN-003" -> {
                        attendanceMap[s.id] = "S"
                        lockedSourceMap[s.id] = "Sakit OPPMA"
                    }
                    "SAN-004" -> {
                        attendanceMap[s.id] = "I"
                        lockedSourceMap[s.id] = "Dispen OPPMA"
                    }
                    "SAN-010" -> {
                        if (!attendanceMap.containsKey(s.id)) attendanceMap[s.id] = "A"
                    }
                    else -> {
                        if (!attendanceMap.containsKey(s.id)) attendanceMap[s.id] = "H"
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Teacher Profile & Today's Schedule Card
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
                                text = "PENGAMPU HARI INI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Ustadz Rahmat Hidayat, Lc.",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AlAqshaGreenPrimary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "NIP: 19850112",
                                fontSize = 11.sp,
                                color = AlAqshaGreenPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "DAFTAR SESI KBM HARI INI:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 4.dp)
                    ) {
                        items(sesiList) { sesi ->
                            val isSelected = sesi.id == currentSesi?.id
                            val isInfal = sesi.guruInfalId != null

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) AlAqshaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) AlAqshaGreenPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.clickable {
                                    viewModel.setActiveSesi(sesi.id)
                                }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (sesi.jamKode == "T") "Tahfidz" else "Jam ${sesi.jamKode}",
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        if (isInfal) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "• INFAL",
                                                color = if (isSelected) AlAqshaGold else AlAqshaGold,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${sesi.waktuMulai} - ${sesi.waktuSelesai}",
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = sesi.status,
                                        color = if (isSelected) AlAqshaGold else AlAqshaGreenPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Session Banner & Info
        if (currentSesi != null) {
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
                                    text = "KELAS ${currentSesi.kelasId.replace("KLS-", "")} • BAHASA ARAB",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AlAqshaGreenDark
                                )
                                Text(
                                    text = "Jam ${currentSesi.jamKode} (${currentSesi.waktuMulai} - ${currentSesi.waktuSelesai})",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(status = currentSesi.status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Camera Proof row
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = if (photoUri != null) StatusHadir else AlAqshaGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (photoUri != null) "Foto Bukti Terlampir" else "Wajib Ambil Foto Kelas",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (photoUri != null) "Sesuai standar BRD Section 17" else "Tekan untuk mengaktifkan kamera",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Button(
                                    onClick = { showCameraDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (photoUri != null) StatusHadir else AlAqshaGreenPrimary
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (photoUri != null) Icons.Default.Check else Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (photoUri != null) "Foto Sah" else "Buka Kamera",
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Fast Batch Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAFTAR PRESENSI SANTRI:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = {
                                    santriList.forEach { s ->
                                        if (!lockedSourceMap.containsKey(s.id)) {
                                            attendanceMap[s.id] = "H"
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = StatusHadir)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tandai Semua Hadir", fontSize = 11.sp, color = StatusHadir, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Student Attendance List (H/I/S/A)
            items(santriList) { santri ->
                val currentStatus = attendanceMap[santri.id] ?: "H"
                val lockedSource = lockedSourceMap[santri.id]
                val isLocked = lockedSource != null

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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = santri.namaLengkap,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isLocked) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Terkunci dari $lockedSource",
                                        tint = AlAqshaGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "NIS: ${santri.nis} • Rayon: ${santri.rayon.take(18)}...",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isLocked) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (currentStatus == "S") StatusSakitBg else StatusIzinBg,
                                    border = BorderStroke(1.dp, (if (currentStatus == "S") StatusSakit else StatusIzin).copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "Otomatis: $lockedSource (Terkunci)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (currentStatus == "S") StatusSakit else StatusIzin,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // H / I / S / A buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("H", "I", "S", "A").forEach { code ->
                                val isSelected = currentStatus == code
                                val (bgCol, txtCol) = when (code) {
                                    "H" -> Pair(StatusHadir, Color.White)
                                    "I" -> Pair(StatusIzin, Color.White)
                                    "S" -> Pair(StatusSakit, Color.White)
                                    else -> Pair(StatusAlfa, Color.White)
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) bgCol else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) bgCol else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clickable(enabled = !isLocked) {
                                            attendanceMap[santri.id] = code
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = code,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = if (isSelected) txtCol else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Save Attendance Button
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val attendanceList = santriList.map { s ->
                            Absensi(
                                sesiId = currentSesi.id,
                                santriId = s.id,
                                status = attendanceMap[s.id] ?: "H",
                                source = lockedSourceMap[s.id] ?: "GURU",
                                reasonCode = lockedSourceMap[s.id]
                            )
                        }
                        viewModel.submitAttendance(
                            sesiId = currentSesi.id,
                            attendanceList = attendanceList,
                            photoUri = photoUri,
                            actor = "Ustadz Rahmat Hidayat"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SIMPAN ABSENSI KBM (RESMI)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showCameraDialog && currentSesi != null) {
        CameraAttendanceDialog(
            sesiName = "Sesi ${currentSesi.jamKode} • Kelas ${currentSesi.kelasId.replace("KLS-", "")}",
            onDismiss = { showCameraDialog = false },
            onPhotoCaptured = { uri ->
                photoUri = uri
            }
        )
    }
}
