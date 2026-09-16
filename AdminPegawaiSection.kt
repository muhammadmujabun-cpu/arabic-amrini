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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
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
import com.example.ui.AlAqshaViewModel
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPegawaiSection(viewModel: AlAqshaViewModel) {
    val guruList by viewModel.allGuru.collectAsState()
    val userList by viewModel.allUsers.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedPegawai by remember { mutableStateOf<Guru?>(null) }
    var pegawaiToDelete by remember { mutableStateOf<Guru?>(null) }

    val filteredList = remember(guruList, searchQuery) {
        if (searchQuery.isBlank()) guruList
        else {
            guruList.filter {
                it.nama.contains(searchQuery, ignoreCase = true) ||
                it.nip.contains(searchQuery, ignoreCase = true) ||
                it.jabatanUtama.contains(searchQuery, ignoreCase = true) ||
                it.statusPegawai.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Section Header with Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DAFTAR PEGAWAI & ASATIDZ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlAqshaGreenPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Manajemen Biodata, Status & Kredensial",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = {
                    selectedPegawai = null
                    showDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ Tambah Pegawai", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari nama, NIP, status (GTY/GTT), atau jabatan...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Total: ${filteredList.size} Pegawai terdaftar",
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        // List of Pegawai
        filteredList.forEach { guru ->
            val linkedUser = userList.find { it.referenceId == guru.id || it.id == guru.userId }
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
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = AlAqshaGreenPrimary.copy(alpha = 0.15f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = AlAqshaGreenPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = guru.nama,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "NIP: ${guru.nip.ifEmpty { "-" }} • Masuk: ${guru.tahunMasuk.ifEmpty { "-" }}",
                                    fontSize = 11.5.sp,
                                    color = Color.Gray
                                )
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Status Badge (GTY/GTT/Abdi/Invite)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = when (guru.statusPegawai.uppercase()) {
                                            "GTY" -> AlAqshaGreenPrimary.copy(alpha = 0.15f)
                                            "GTT" -> AlAqshaGold.copy(alpha = 0.15f)
                                            "ABDI" -> Color(0xFFE8EAF6)
                                            else -> Color(0xFFF3E5F5)
                                        }
                                    ) {
                                        Text(
                                            text = guru.statusPegawai.ifEmpty { "GTY" },
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (guru.statusPegawai.uppercase()) {
                                                "GTY" -> AlAqshaGreenDark
                                                "GTT" -> Color(0xFFB78103)
                                                "ABDI" -> Color(0xFF283593)
                                                else -> Color(0xFF6A1B9A)
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    // Jabatan Utama Badge
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFEDE7F6)
                                    ) {
                                        Text(
                                            text = guru.jabatanUtama.ifEmpty { "Guru" },
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4527A0),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    if (guru.jabatanLain.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFE0F2F1)
                                        ) {
                                            Text(
                                                text = "+ ${guru.jabatanLain}",
                                                fontSize = 10.sp,
                                                color = Color(0xFF00695C),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Actions: Edit and Delete
                        Row {
                            IconButton(onClick = {
                                selectedPegawai = guru
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AlAqshaGreenPrimary)
                            }
                            IconButton(onClick = { pegawaiToDelete = guru }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFD32F2F))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Detail Grid
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "TTL: ${guru.tempatLahir.ifEmpty { "-" }}, ${guru.tanggalLahir.ifEmpty { "-" }}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "Mutasi: ${guru.tahunMutasi.ifEmpty { "-" }}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alamat: ${guru.alamat.ifEmpty { "-" }}",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Key,
                                    contentDescription = null,
                                    tint = AlAqshaGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (linkedUser != null) "Akun: ${linkedUser.username} (Role: ${linkedUser.role})"
                                    else "Akun Kredensial: Belum dibuat",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (linkedUser != null) AlAqshaGreenDark else Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Add/Edit Pegawai
    if (showDialog) {
        PegawaiFormDialog(
            guru = selectedPegawai,
            existingUser = userList.find { it.referenceId == selectedPegawai?.id || it.id == selectedPegawai?.userId },
            onDismiss = { showDialog = false },
            onSave = { updatedGuru, username, password ->
                viewModel.savePegawai(updatedGuru, username, password)
                showDialog = false
            }
        )
    }

    // Dialog Confirm Delete
    if (pegawaiToDelete != null) {
        AlertDialog(
            onDismissRequest = { pegawaiToDelete = null },
            title = { Text("Konfirmasi Hapus Pegawai") },
            text = { Text("Apakah Anda yakin ingin menghapus data pegawai '${pegawaiToDelete?.nama}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        pegawaiToDelete?.let { viewModel.deletePegawai(it) }
                        pegawaiToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pegawaiToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PegawaiFormDialog(
    guru: Guru?,
    existingUser: com.example.data.model.User?,
    onDismiss: () -> Unit,
    onSave: (Guru, String?, String?) -> Unit
) {
    var nama by remember { mutableStateOf(guru?.nama ?: "") }
    var nip by remember { mutableStateOf(guru?.nip ?: "") }
    var alamat by remember { mutableStateOf(guru?.alamat ?: "") }
    var tempatLahir by remember { mutableStateOf(guru?.tempatLahir ?: "") }
    var tanggalLahir by remember { mutableStateOf(guru?.tanggalLahir ?: "") }
    var tahunMasuk by remember { mutableStateOf(guru?.tahunMasuk ?: "2020") }
    var tahunMutasi by remember { mutableStateOf(guru?.tahunMutasi ?: "-") }
    var noHp by remember { mutableStateOf(guru?.noHp ?: "+6281") }
    var email by remember { mutableStateOf(guru?.email ?: "") }

    // Status: GTY/GTT/Abdi/Invite
    val statusOptions = listOf("GTY", "GTT", "Abdi", "Invite")
    var statusPegawai by remember { mutableStateOf(guru?.statusPegawai.takeIf { !it.isNullOrBlank() } ?: "GTY") }
    var statusExpanded by remember { mutableStateOf(false) }

    // Jabatan Utama: Guru, TU, Pengasuhan, Wali Kelas, Pembina kamar, Kepala Unit, Anggota Unit, BK, Kesiswaan, dll
    val jabatanOptions = listOf("Guru", "TU", "Pengasuhan", "Wali Kelas", "Pembina kamar", "Kepala Unit", "Anggota Unit", "BK", "Kesiswaan")
    var jabatanUtama by remember { mutableStateOf(guru?.jabatanUtama.takeIf { !it.isNullOrBlank() } ?: "Guru") }
    var jabatanExpanded by remember { mutableStateOf(false) }

    // Jabatan Lain
    var jabatanLain by remember { mutableStateOf(guru?.jabatanLain ?: "") }

    // Username & Password
    var username by remember { mutableStateOf(existingUser?.username ?: guru?.userId ?: "") }
    var password by remember { mutableStateOf(existingUser?.passwordHash ?: "guru123") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (guru == null) "Tambah Pegawai Baru" else "Edit Biodata Pegawai",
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

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap & Gelar *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nip,
                        onValueChange = { nip = it },
                        label = { Text("NIP / NIY") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tahunMasuk,
                        onValueChange = { tahunMasuk = it },
                        label = { Text("Tahun Masuk") },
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

                OutlinedTextField(
                    value = alamat,
                    onValueChange = { alamat = it },
                    label = { Text("Alamat Tempat Tinggal") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Status Dropdown (GTY/GTT/Abdi/Invite)
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = statusPegawai,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status Pegawai") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statusOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        statusPegawai = opt
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = tahunMutasi,
                        onValueChange = { tahunMutasi = it },
                        label = { Text("Tahun Mutasi") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Jabatan Utama Dropdown
                ExposedDropdownMenuBox(
                    expanded = jabatanExpanded,
                    onExpandedChange = { jabatanExpanded = !jabatanExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = jabatanUtama,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jabatan Utama *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jabatanExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = jabatanExpanded,
                        onDismissRequest = { jabatanExpanded = false }
                    ) {
                        jabatanOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    jabatanUtama = opt
                                    jabatanExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = jabatanLain,
                    onValueChange = { jabatanLain = it },
                    label = { Text("Jabatan Lain (Opsional)") },
                    placeholder = { Text("Contoh: Pembina kamar, bendahara Unit") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = it },
                        label = { Text("No. WhatsApp") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Kredensial Akun (Username dan Password - user requirement 2.f and 3.a)
                Text(
                    text = "Kredensial Akses Aplikasi (Admin Panel)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlAqshaGreenPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username Login") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Kata Sandi") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nama.isBlank()) {
                        errorMessage = "Nama lengkap wajib diisi!"
                        return@Button
                    }
                    val targetId = guru?.id ?: "GURU-${System.currentTimeMillis()}"
                    val updated = Guru(
                        id = targetId,
                        nip = nip.trim(),
                        nama = nama.trim(),
                        noHp = noHp.trim(),
                        email = email.trim(),
                        mataPelajaranUtama = guru?.mataPelajaranUtama ?: "Pendidikan Agama & Umum",
                        userId = if (username.isNotBlank()) "USR-$targetId" else guru?.userId,
                        alamat = alamat.trim(),
                        tempatLahir = tempatLahir.trim(),
                        tanggalLahir = tanggalLahir.trim(),
                        tahunMasuk = tahunMasuk.trim(),
                        statusPegawai = statusPegawai.trim(),
                        tahunMutasi = tahunMutasi.trim(),
                        jabatanUtama = jabatanUtama.trim(),
                        jabatanLain = jabatanLain.trim(),
                        photoUrl = guru?.photoUrl ?: ""
                    )
                    onSave(updated, username.ifBlank { null }, password.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlAqshaGreenPrimary)
            ) {
                Text("Simpan Pegawai")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
