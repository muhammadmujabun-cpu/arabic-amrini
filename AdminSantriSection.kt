package com.example.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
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
import com.example.data.model.Santri
import com.example.ui.AlAqshaViewModel
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSantriSection(viewModel: AlAqshaViewModel) {
    val santriList by viewModel.allSantri.collectAsState()
    val kelasList by viewModel.allKelas.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedSantri by remember { mutableStateOf<Santri?>(null) }
    var santriToDelete by remember { mutableStateOf<Santri?>(null) }
    var expandedSantriId by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(santriList, searchQuery) {
        if (searchQuery.isBlank()) santriList
        else {
            santriList.filter {
                it.namaLengkap.contains(searchQuery, ignoreCase = true) ||
                it.nis.contains(searchQuery, ignoreCase = true) ||
                it.nisn.contains(searchQuery, ignoreCase = true) ||
                it.kelasId.contains(searchQuery, ignoreCase = true) ||
                it.waliKelas.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DAFTAR BIODATA SANTRI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlAqshaGreenPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Master Data Lengkap & Orang Tua",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = {
                    selectedSantri = null
                    showDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ Tambah Santri", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari nama santri, NIS, NISN, atau kelas...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Total: ${filteredList.size} Santri terdaftar",
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        filteredList.forEach { santri ->
            val isExpanded = expandedSantriId == santri.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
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
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = if (santri.jenisKelamin == "L") Color(0xFFE3F2FD) else Color(0xFFFCE4EC),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (santri.jenisKelamin == "L") Color(0xFF1976D2) else Color(0xFFC2185B),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = santri.namaLengkap,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "NIS: ${santri.nis} • NISN: ${santri.nisn} • JK: ${santri.jenisKelamin}",
                                    fontSize = 11.5.sp,
                                    color = Color.Gray
                                )
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = AlAqshaGreenPrimary.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "Kelas: ${santri.kelasId}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AlAqshaGreenDark,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = AlAqshaGold.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = santri.status,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB78103),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row {
                            IconButton(onClick = {
                                selectedSantri = santri
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AlAqshaGreenPrimary)
                            }
                            IconButton(onClick = { santriToDelete = santri }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFD32F2F))
                            }
                            IconButton(onClick = {
                                expandedSantriId = if (isExpanded) null else santri.id
                            }) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }

                    // Quick Details Preview
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "Wali Kelas: ${santri.waliKelas.ifEmpty { "Ustadz Rahmat" }}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "Pengasuhan: ${santri.pengasuhan.ifEmpty { "Ust. Dahlan" }}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "TTL: ${santri.tempatLahir}, ${santri.tanggalLahir}",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }

                    // Expanded Comprehensive Details (Requirements 3.b)
                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Pembina & Kamar
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF9FBE7),
                                border = BorderStroke(1.dp, Color(0xFFDCE775)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Asrama & Kepengasuhan", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF827717))
                                    Text("Wali Hujrah / Kamar: ${santri.waliHujrah.ifEmpty { "Ustadz Zulkifli" }}", fontSize = 11.sp)
                                    Text("Asrama / Kamar: ${santri.asrama.ifEmpty { santri.rayon }} - ${santri.kamar}", fontSize = 11.sp)
                                }
                            }

                            // Alamat 7-Tingkat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AlAqshaGreenPrimary, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Alamat Lengkap Santri", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AlAqshaGreenDark)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Jalan / Gang: ${santri.jalanGang.ifEmpty { santri.alamat }}", fontSize = 11.sp)
                                    Text("Dusun / RT-RW: ${santri.dusun.ifEmpty { "-" }} • RT/RW: ${santri.rtRw.ifEmpty { "-" }}", fontSize = 11.sp)
                                    Text("Desa / Kelurahan: ${santri.desa.ifEmpty { "-" }} • Kec: ${santri.kecamatan.ifEmpty { "-" }}", fontSize = 11.sp)
                                    Text("Kabupaten/Kota: ${santri.kabupatenKota.ifEmpty { santri.tempatLahir }} • Provinsi: ${santri.provinsi.ifEmpty { "Jawa Barat" }} (${santri.kodePos.ifEmpty { "-" }})", fontSize = 11.sp)
                                }
                            }

                            // Asal Sekolah
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEDE7F6),
                                border = BorderStroke(1.dp, Color(0xFFD1C4E9)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF512DA8), modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Asal Sekolah Santri", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF512DA8))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Nama Sekolah Asal: ${santri.asalSekolahNama.ifEmpty { "SMP Islam Terpadu / MTs" }}", fontSize = 11.sp)
                                    Text("Nomor Ijazah: ${santri.noIjazahAsal.ifEmpty { "DN-02/D-SMP/26/001928" }}", fontSize = 11.sp)
                                    Text("Alamat Sekolah: ${santri.asalSekolahAlamat.ifEmpty { "Bandung, Jawa Barat" }}", fontSize = 11.sp)
                                }
                            }

                            // Biodata Orang Tua
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF3E0),
                                border = BorderStroke(1.dp, Color(0xFFFFCC80)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.FamilyRestroom, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Biodata Orang Tua / Wali", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFE65100))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Nama: ${santri.orangTuaNama} (${santri.hubunganOrangTua.ifEmpty { "Ayah Kandung" }})", fontSize = 11.sp)
                                    Text("Pekerjaan: ${santri.pekerjaanOrangTua.ifEmpty { "Wiraswasta / Pegawai" }} • Pendidikan: ${santri.pendidikanOrangTua.ifEmpty { "S1 / Sarjana" }}", fontSize = 11.sp)
                                    Text("No. HP / WhatsApp: ${santri.orangTuaHp}", fontSize = 11.sp)
                                    Text("Alamat Orang Tua: ${santri.alamatOrangTua.ifEmpty { santri.alamat }}", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Add/Edit Santri
    if (showDialog) {
        SantriFormDialog(
            santri = selectedSantri,
            kelasList = kelasList.map { it.nama },
            onDismiss = { showDialog = false },
            onSave = { updatedSantri ->
                viewModel.saveSantri(updatedSantri)
                showDialog = false
            }
        )
    }

    // Dialog Confirm Delete
    if (santriToDelete != null) {
        AlertDialog(
            onDismissRequest = { santriToDelete = null },
            title = { Text("Konfirmasi Hapus Santri") },
            text = { Text("Apakah Anda yakin ingin menghapus santri '${santriToDelete?.namaLengkap}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        santriToDelete?.let { viewModel.deleteSantri(it) }
                        santriToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { santriToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SantriFormDialog(
    santri: Santri?,
    kelasList: List<String>,
    onDismiss: () -> Unit,
    onSave: (Santri) -> Unit
) {
    var namaLengkap by remember { mutableStateOf(santri?.namaLengkap ?: "") }
    var nis by remember { mutableStateOf(santri?.nis ?: "") }
    var nisn by remember { mutableStateOf(santri?.nisn ?: "") }
    var jenisKelamin by remember { mutableStateOf(santri?.jenisKelamin ?: "L") }
    var tempatLahir by remember { mutableStateOf(santri?.tempatLahir ?: "") }
    var tanggalLahir by remember { mutableStateOf(santri?.tanggalLahir ?: "") }

    var kelasId by remember { mutableStateOf(santri?.kelasId ?: "X-A") }
    var waliKelas by remember { mutableStateOf(santri?.waliKelas ?: "Ustadz Rahmat Hidayat, Lc.") }
    var waliHujrah by remember { mutableStateOf(santri?.waliHujrah ?: "Ustadz Ahmad Dahlan, M.Pd.") }
    var pengasuhan by remember { mutableStateOf(santri?.pengasuhan ?: "Bagian Pengasuhan Santri") }

    // Alamat 7 Tingkat
    var jalanGang by remember { mutableStateOf(santri?.jalanGang ?: santri?.alamat ?: "") }
    var dusun by remember { mutableStateOf(santri?.dusun ?: "") }
    var rtRw by remember { mutableStateOf(santri?.rtRw ?: "02/05") }
    var desa by remember { mutableStateOf(santri?.desa ?: "") }
    var kecamatan by remember { mutableStateOf(santri?.kecamatan ?: "") }
    var kabupatenKota by remember { mutableStateOf(santri?.kabupatenKota ?: "") }
    var provinsi by remember { mutableStateOf(santri?.provinsi ?: "Jawa Barat") }
    var kodePos by remember { mutableStateOf(santri?.kodePos ?: "") }

    // Asal Sekolah
    var asalSekolahNama by remember { mutableStateOf(santri?.asalSekolahNama ?: "") }
    var noIjazahAsal by remember { mutableStateOf(santri?.noIjazahAsal ?: "") }
    var asalSekolahAlamat by remember { mutableStateOf(santri?.asalSekolahAlamat ?: "") }

    // Biodata Orang Tua
    var orangTuaNama by remember { mutableStateOf(santri?.orangTuaNama ?: "") }
    var hubunganOrangTua by remember { mutableStateOf(santri?.hubunganOrangTua ?: "AYAH") }
    var pekerjaanOrangTua by remember { mutableStateOf(santri?.pekerjaanOrangTua ?: "") }
    var pendidikanOrangTua by remember { mutableStateOf(santri?.pendidikanOrangTua ?: "S1") }
    var orangTuaHp by remember { mutableStateOf(santri?.orangTuaHp ?: "+6281") }
    var alamatOrangTua by remember { mutableStateOf(santri?.alamatOrangTua ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (santri == null) "Tambah Santri Baru" else "Edit Biodata Santri",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                errorMessage?.let {
                    Text(it, color = Color.Red, fontSize = 12.sp)
                }

                Text("Identitas Pribadi", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenPrimary)

                OutlinedTextField(
                    value = namaLengkap,
                    onValueChange = { namaLengkap = it },
                    label = { Text("Nama Lengkap Santri *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nis,
                        onValueChange = { nis = it },
                        label = { Text("NIS *") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nisn,
                        onValueChange = { nisn = it },
                        label = { Text("NISN *") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tempatLahir,
                        onValueChange = { tempatLahir = it },
                        label = { Text("Tempat Lahir") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jenisKelamin,
                        onValueChange = { jenisKelamin = it },
                        label = { Text("Jenis Kelamin (L/P)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kelasId,
                        onValueChange = { kelasId = it },
                        label = { Text("Kelas") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Pembina & Kelas", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenPrimary)

                OutlinedTextField(
                    value = waliKelas,
                    onValueChange = { waliKelas = it },
                    label = { Text("Wali Kelas") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = waliHujrah,
                        onValueChange = { waliHujrah = it },
                        label = { Text("Wali Hujrah / Kamar") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pengasuhan,
                        onValueChange = { pengasuhan = it },
                        label = { Text("Pengasuhan") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Alamat 7 Tingkat", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenPrimary)

                OutlinedTextField(
                    value = jalanGang,
                    onValueChange = { jalanGang = it },
                    label = { Text("Jalan / Gang / No Rumah") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dusun,
                        onValueChange = { dusun = it },
                        label = { Text("Dusun / Kampung") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rtRw,
                        onValueChange = { rtRw = it },
                        label = { Text("RT / RW") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = desa,
                        onValueChange = { desa = it },
                        label = { Text("Desa / Kelurahan") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kecamatan,
                        onValueChange = { kecamatan = it },
                        label = { Text("Kecamatan") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kabupatenKota,
                        onValueChange = { kabupatenKota = it },
                        label = { Text("Kabupaten / Kota") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = provinsi,
                        onValueChange = { provinsi = it },
                        label = { Text("Provinsi") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = kodePos,
                    onValueChange = { kodePos = it },
                    label = { Text("Kode Pos") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Asal Sekolah", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenPrimary)

                OutlinedTextField(
                    value = asalSekolahNama,
                    onValueChange = { asalSekolahNama = it },
                    label = { Text("Nama Sekolah Asal") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noIjazahAsal,
                        onValueChange = { noIjazahAsal = it },
                        label = { Text("No. Ijazah") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = asalSekolahAlamat,
                        onValueChange = { asalSekolahAlamat = it },
                        label = { Text("Alamat Sekolah Asal") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Biodata Orang Tua / Wali", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AlAqshaGreenPrimary)

                OutlinedTextField(
                    value = orangTuaNama,
                    onValueChange = { orangTuaNama = it },
                    label = { Text("Nama Lengkap Orang Tua / Wali") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hubunganOrangTua,
                        onValueChange = { hubunganOrangTua = it },
                        label = { Text("Hubungan (Ayah/Ibu/Wali)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pekerjaanOrangTua,
                        onValueChange = { pekerjaanOrangTua = it },
                        label = { Text("Pekerjaan Orang Tua") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pendidikanOrangTua,
                        onValueChange = { pendidikanOrangTua = it },
                        label = { Text("Pendidikan Terakhir") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = orangTuaHp,
                        onValueChange = { orangTuaHp = it },
                        label = { Text("No. WhatsApp Orang Tua") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = alamatOrangTua,
                    onValueChange = { alamatOrangTua = it },
                    label = { Text("Alamat Orang Tua") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (namaLengkap.isBlank() || nis.isBlank()) {
                        errorMessage = "Nama lengkap dan NIS wajib diisi!"
                        return@Button
                    }
                    val targetId = santri?.id ?: "SAN-${System.currentTimeMillis()}"
                    val updated = Santri(
                        id = targetId,
                        nis = nis.trim(),
                        nisn = nisn.trim(),
                        namaLengkap = namaLengkap.trim(),
                        namaPanggilan = santri?.namaPanggilan ?: namaLengkap.split(" ").firstOrNull() ?: "",
                        jenisKelamin = jenisKelamin.trim(),
                        tempatLahir = tempatLahir.trim(),
                        tanggalLahir = tanggalLahir.trim(),
                        kelasId = kelasId.trim(),
                        orangTuaNama = orangTuaNama.trim(),
                        orangTuaHp = orangTuaHp.trim(),
                        rayon = santri?.rayon ?: "Asrama Putra",
                        alamat = jalanGang.trim(),
                        status = santri?.status ?: "ACTIVE",
                        orangTuaId = santri?.orangTuaId ?: "ORT-$targetId",
                        asrama = santri?.asrama ?: "Asrama",
                        kamar = santri?.kamar ?: "Kamar 01",
                        waliKelas = waliKelas.trim(),
                        waliHujrah = waliHujrah.trim(),
                        pengasuhan = pengasuhan.trim(),
                        jalanGang = jalanGang.trim(),
                        dusun = dusun.trim(),
                        rtRw = rtRw.trim(),
                        desa = desa.trim(),
                        kecamatan = kecamatan.trim(),
                        kabupatenKota = kabupatenKota.trim(),
                        provinsi = provinsi.trim(),
                        kodePos = kodePos.trim(),
                        asalSekolahNama = asalSekolahNama.trim(),
                        noIjazahAsal = noIjazahAsal.trim(),
                        asalSekolahAlamat = asalSekolahAlamat.trim(),
                        hubunganOrangTua = hubunganOrangTua.trim(),
                        pekerjaanOrangTua = pekerjaanOrangTua.trim(),
                        pendidikanOrangTua = pendidikanOrangTua.trim(),
                        alamatOrangTua = alamatOrangTua.trim()
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
            ) {
                Text("Simpan Santri")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
