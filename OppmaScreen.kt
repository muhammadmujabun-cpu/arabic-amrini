package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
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
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusDispen
import com.example.ui.theme.StatusDispenBg
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirBg
import com.example.ui.theme.StatusSakit
import com.example.ui.theme.StatusSakitBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OppmaScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    val izinList by viewModel.allIzinSantri.collectAsState()
    val oppmaList = izinList.filter { it.sumber == "OPPMA" }

    var showDialogType by remember { mutableStateOf<String?>(null) } // "SAKIT" or "DISPEN"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // OPPMA Header & Action Buttons
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PORTAL OPPMA (ORGANISASI SANTRI)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlAqshaGreenPrimary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Bagian Kesehatan & Pengajaran",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats wireframe: Sakit Hari Ini: 8 | Dispen: 5
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Sakit Poskestren",
                            value = "${oppmaList.count { it.jenis == "SAKIT" }} Santri",
                            subtitle = "Klinik & Rawat",
                            icon = Icons.Default.LocalHospital,
                            accentColor = StatusSakit,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Dispen Kegiatan",
                            value = "${oppmaList.count { it.jenis == "DISPEN" }} Santri",
                            subtitle = "Lomba & Kepanitiaan",
                            icon = Icons.Default.Assignment,
                            accentColor = StatusDispen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Buttons [ + DATA SAKIT ] [ + DATA DISPEN ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDialogType = "SAKIT" },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusSakit),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ DATA SAKIT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showDialogType = "DISPEN" },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDispen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ DATA DISPEN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // List OPPMA Records
        item {
            Text(
                text = "LOG RESMI SAKIT & DISPENSASI TERDAFTAR:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(oppmaList) { record ->
            val santri = santriList.find { it.id == record.santriId }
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
                                status = if (record.jenis == "SAKIT") "S" else "DISPEN",
                                labelOverride = record.jenis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = santri?.namaLengkap ?: "Santri (${record.santriId})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusHadirBg,
                            border = BorderStroke(1.dp, StatusHadir.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "Tersinkron ke KBM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusHadir,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Kegiatan/Diagnosis: ${record.alasan}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!record.subjenis.isNullOrBlank()) {
                        Text(
                            text = "Catatan: ${record.subjenis}",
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
                            text = "Tanggal: ${record.mulai}",
                            fontSize = 11.sp,
                            color = AlAqshaGold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Petugas: ${record.approvedBy}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog for Input Sakit / Dispen
    if (showDialogType != null) {
        val isSakit = showDialogType == "SAKIT"
        var selectedSantri by remember { mutableStateOf(santriList.firstOrNull()) }
        var alasan by remember { mutableStateOf("") }
        var subjenis by remember { mutableStateOf("") }
        var expandedSantri by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialogType = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isSakit) Icons.Default.LocalHospital else Icons.Default.Assignment,
                        contentDescription = null,
                        tint = if (isSakit) StatusSakit else StatusDispen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isSakit) "Input Santri Sakit" else "Input Dispensasi Santri", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isSakit)
                            "Sesuai RULE-05: Data sakit divalidasi OPPMA Poskestren dan otomatis menetapkan status 'S' pada sesi KBM hari ini."
                        else
                            "Sesuai RULE-06: Dispensasi (perlombaan, tamu, delegasi) memetakan status izin pada sesi terkait.",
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

                    OutlinedTextField(
                        value = subjenis,
                        onValueChange = { subjenis = it },
                        label = { Text(if (isSakit) "Diagnosa / Rawat" else "Nama Event / Kegiatan") },
                        placeholder = { Text(if (isSakit) "Contoh: Demam & Rawat di Poskestren" else "Contoh: Lomba MQK Tingkat Provinsi") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = { Text(if (isSakit) "Keluhan & Catatan Obat" else "Tugas & Keterangan Dispen") },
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
                                jenis = if (isSakit) "SAKIT" else "DISPEN",
                                subjenis = subjenis,
                                mulai = today,
                                selesai = today,
                                alasan = alasan,
                                sumber = "OPPMA",
                                actor = if (isSakit) "OPPMA Bidang Kesehatan" else "OPPMA Bagian Pengajaran"
                            )
                            showDialogType = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSakit) StatusSakit else StatusDispen)
                ) {
                    Text("Simpan & Sinkron KBM")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialogType = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
