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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Star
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
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusAlfa
import com.example.ui.theme.StatusAlfaBg
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KesiswaanScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                                text = "PORTAL KESISWAAN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Prestasi, Akhlak & Disiplin Santri",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Catat Prestasi", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Prestasi Terdata",
                            value = "28 Piagam",
                            subtitle = "Tingkat Wilayah & Nasional",
                            icon = Icons.Default.EmojiEvents,
                            accentColor = AlAqshaGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Poin Penghargaan",
                            value = "450 Poin",
                            subtitle = "Semester Ganjil 26/27",
                            icon = Icons.Default.Star,
                            accentColor = StatusHadir,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Demo achievements list
        item {
            Text(
                text = "DAFTAR PRESTASI TERBARU SANTRI:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val demoAchievements = listOf(
            Triple("Zaid bin Tsabit (SAN-004)", "Juara 1 Lomba MQK Jawa Barat", "+25 Poin Penghargaan • Kategori: Kitab Fiqih Fathul Qarib"),
            Triple("Ahmad Fauzan (SAN-001)", "Mumtaz Tahfidz 5 Juz Sekali Duduk", "+30 Poin Penghargaan • Halaqah Al-Qur'an"),
            Triple("Muhammad Ahmad (SAN-010)", "Juara 2 Pidato Bahasa Arab", "+15 Poin Penghargaan • Pekan Olahraga & Seni")
        )

        items(demoAchievements) { (nama, judul, desc) ->
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(judul, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenDark)
                        Text("Santri: $nama", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AlAqshaGold.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, AlAqshaGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "PRESTASI",
                            color = AlAqshaGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var selectedSantri by remember { mutableStateOf(santriList.firstOrNull()) }
        var judul by remember { mutableStateOf("") }
        var deskripsi by remember { mutableStateOf("") }
        var poin by remember { mutableStateOf("20") }
        var expandedSantri by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text("Tambah Prestasi Santri", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Nama Prestasi / Perlombaan") },
                        placeholder = { Text("Contoh: Juara 1 Pidato Bahasa Inggris") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Keterangan & Tingkat Prestasi") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = poin,
                        onValueChange = { poin = it },
                        label = { Text("Poin Penghargaan (Reward)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedSantri != null && judul.isNotBlank()) {
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.addCatatan(
                                CatatanSantri(
                                    santriId = selectedSantri!!.id,
                                    kategori = "PRESTASI",
                                    judul = judul,
                                    deskripsi = deskripsi,
                                    tanggal = today,
                                    dibuatOleh = "Biro Kesiswaan",
                                    poin = poin.toIntOrNull() ?: 20
                                ),
                                actor = "Biro Kesiswaan"
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
                ) {
                    Text("Simpan Prestasi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
