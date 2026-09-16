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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mosque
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
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.CatatanSantri
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusDispen
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusIzin
import com.example.ui.theme.StatusSakit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengasuhanScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    val izinList by viewModel.allIzinSantri.collectAsState()
    var showAddIzinDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pengasuhan Header Card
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
                                text = "PORTAL PENGASUHAN SANTRI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Biro Pengasuhan & Disiplin",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = { showAddIzinDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Izin Baru", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Daily summary counters: Hari ini: 12 izin | 8 sakit | 5 dispen (from blueprint wireframe)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Izin Pulang",
                            value = "${izinList.count { it.jenis == "PULANG" || it.jenis == "IZIN" }} Santri",
                            subtitle = "Pengasuhan sah",
                            accentColor = StatusIzin,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Sakit & Dispen",
                            value = "${izinList.count { it.jenis == "SAKIT" || it.jenis == "DISPEN" }} Santri",
                            subtitle = "Sinkron OPPMA",
                            accentColor = StatusSakit,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick activity badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = AlAqshaGreenPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sholat Jamaah: 100%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = AlAqshaGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kajian Subuh: Tuntas", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Active Leaves List
        item {
            Text(
                text = "SURAT IZIN RESMI & SINKRONISASI KBM:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(izinList) { izin ->
            val santri = santriList.find { it.id == izin.santriId }
            Card(
                shape = RoundedCornerShape(10.dp),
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
                            StatusBadge(
                                status = if (izin.jenis == "SAKIT") "S" else "I",
                                labelOverride = izin.jenis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = santri?.namaLengkap ?: "Santri (${izin.santriId})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AlAqshaGreenPrimary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "Otoritas: ${izin.sumber}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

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

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Periode: ${izin.mulai} s.d. ${izin.selesai}",
                            fontSize = 11.sp,
                            color = AlAqshaGold,
                            fontWeight = FontWeight.SemiBold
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

    // Add Leave Dialog
    if (showAddIzinDialog) {
        var selectedSantri by remember { mutableStateOf(santriList.firstOrNull()) }
        var jenis by remember { mutableStateOf("PULANG") }
        var alasan by remember { mutableStateOf("") }
        var subjenis by remember { mutableStateOf("") }
        var expandedSantri by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddIzinDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = AlAqshaGreenPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buat Izin Santri Baru", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Aturan RULE-04: Izin dari Pengasuhan otomatis memetakan status 'I' dan mengunci presensi pada sesi KBM guru.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Santri Picker
                    ExposedDropdownMenuBox(
                        expanded = expandedSantri,
                        onExpandedChange = { expandedSantri = !expandedSantri }
                    ) {
                        OutlinedTextField(
                            value = selectedSantri?.namaLengkap ?: "Pilih Santri",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Santri") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSantri) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedSantri,
                            onDismissRequest = { expandedSantri = false }
                        ) {
                            santriList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.namaLengkap} (${s.nis})") },
                                    onClick = {
                                        selectedSantri = s
                                        expandedSantri = false
                                    }
                                )
                            }
                        }
                    }

                    // Leave type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { jenis = "PULANG" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (jenis == "PULANG") AlAqshaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Izin Pulang", color = if (jenis == "PULANG") Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { jenis = "IZIN" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (jenis == "IZIN") AlAqshaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Izin Khusus", color = if (jenis == "IZIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    OutlinedTextField(
                        value = subjenis,
                        onValueChange = { subjenis = it },
                        label = { Text("Subjenis / Keperluan") },
                        placeholder = { Text("Contoh: Kepentingan Keluarga / Walimah") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = { Text("Alasan Lengkap") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedSantri != null && alasan.isNotBlank()) {
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.submitIzinSantri(
                                santriId = selectedSantri!!.id,
                                jenis = jenis,
                                subjenis = subjenis,
                                mulai = today,
                                selesai = today,
                                alasan = alasan,
                                sumber = "PENGASUHAN",
                                actor = "Ustadz H. Syarifudin (Pengasuhan)"
                            )
                            showAddIzinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
                ) {
                    Text("Sahkan Izin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddIzinDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
