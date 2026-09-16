package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatatanSantri
import com.example.data.model.Santri
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppNotificationDialog
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGoldContainer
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
fun WaliKelasScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    var selectedSantriForWa by remember { mutableStateOf<Santri?>(null) }
    var showAddCatatanDialog by remember { mutableStateOf<Santri?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Class Header & Summary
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
                                text = "MONITORING WALI KELAS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Kelas X-A (Putra)",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Wali Kelas: Ustadz Rahmat Hidayat, Lc.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AlAqshaGreenPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Total: ${santriList.size} Santri",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats row as per BRD wireframe: Kehadiran 92% | 4 Santri Perlu Perhatian | H 92% | I 3% | S 2% | A 3%
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Kehadiran Kelas",
                            value = "92.0%",
                            subtitle = "Target min 90%",
                            accentColor = StatusHadir,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Perlu Perhatian",
                            value = "1 Santri",
                            subtitle = "Kehadiran < 75%",
                            icon = Icons.Default.Warning,
                            accentColor = StatusAlfa,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // H / I / S / A percentage strip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Text("Hadir: 92%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusHadir)
                            Text("•", color = Color.Gray)
                            Text("Izin: 3%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusIzin)
                            Text("•", color = Color.Gray)
                            Text("Sakit: 2%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusSakit)
                            Text("•", color = Color.Gray)
                            Text("Alfa: 3%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusAlfa)
                        }
                    }
                }
            }
        }

        // Section: Santri Perlu Perhatian (<75%) - Trigger alert & WhatsApp
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = StatusAlfaBg),
                border = BorderStroke(1.dp, StatusAlfa.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = StatusAlfa,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PERINGATAN ATURAN RULE-14 (<75%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusAlfa
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Santri: Muhammad Ahmad (NIS: 20261010) memiliki persentase kehadiran 74.69% (< 75%). Sistem otomatis memicu notifikasi peringatan resmi ke Wali Santri.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "H: 121 | I: 16 | S: 14 | A: 11",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Wali: Bapak Hendra (+6281298765432)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val muhammadAhmad = santriList.find { it.id == "SAN-010" }
                        Button(
                            onClick = { selectedSantriForWa = muhammadAhmad },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusHadir),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Notifikasi WA", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // List Santri in Kelas X-A
        item {
            Text(
                text = "DAFTAR REKAPITULASI SANTRI KELAS X-A:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(santriList) { santri ->
            val isLowAttendance = santri.id == "SAN-010"
            val attendanceRate = if (isLowAttendance) 74.69 else if (santri.id == "SAN-001") 98.2 else 92.5

            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isLowAttendance) StatusAlfa.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isLowAttendance) StatusAlfaBg else AlAqshaGreenDark.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = santri.namaPanggilan.take(1),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLowAttendance) StatusAlfa else AlAqshaGreenDark,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = santri.namaLengkap,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "NIS: ${santri.nis} • Wali: ${santri.orangTuaNama}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Rate Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isLowAttendance) StatusAlfaBg else StatusHadirBg,
                            border = BorderStroke(1.dp, (if (isLowAttendance) StatusAlfa else StatusHadir).copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${attendanceRate}%",
                                color = if (isLowAttendance) StatusAlfa else StatusHadir,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showAddCatatanDialog = santri }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = AlAqshaGreenPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Catatan Pembinaan", fontSize = 11.sp, color = AlAqshaGreenPrimary)
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        OutlinedButton(
                            onClick = { selectedSantriForWa = santri },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kirim Rekap WA", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // Dialog for WhatsApp sending
    if (selectedSantriForWa != null) {
        val s = selectedSantriForWa!!
        val isLow = s.id == "SAN-010"
        WhatsAppNotificationDialog(
            santriName = s.namaLengkap,
            parentHp = s.orangTuaHp,
            percentage = if (isLow) 74.69 else 94.0,
            hadir = if (isLow) 121 else 150,
            izin = if (isLow) 16 else 5,
            sakit = if (isLow) 14 else 3,
            alfa = if (isLow) 11 else 2,
            onDismiss = { selectedSantriForWa = null }
        )
    }

    // Dialog for adding Pembinaan / Akhlak note
    if (showAddCatatanDialog != null) {
        val target = showAddCatatanDialog!!
        var kategori by remember { mutableStateOf("PEMBINAAN") }
        var judul by remember { mutableStateOf("") }
        var deskripsi by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCatatanDialog = null },
            title = {
                Text("Input Catatan Santri", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Santri: ${target.namaLengkap} (${target.nis})",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Catatan") },
                        placeholder = { Text("Contoh: Pembinaan Disiplin & Sholat") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Uraian Pembinaan / Tindak Lanjut") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (judul.isNotBlank()) {
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.addCatatan(
                                CatatanSantri(
                                    santriId = target.id,
                                    kategori = kategori,
                                    judul = judul,
                                    deskripsi = deskripsi,
                                    tanggal = today,
                                    dibuatOleh = "Wali Kelas X-A"
                                ),
                                actor = "Wali Kelas X-A"
                            )
                            showAddCatatanDialog = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
                ) {
                    Text("Simpan Catatan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCatatanDialog = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
