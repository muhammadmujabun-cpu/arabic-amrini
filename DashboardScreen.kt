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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AlAqshaViewModel
import com.example.ui.AppRole
import com.example.ui.components.StatCard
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AlAqshaViewModel,
    onNavigateToAkademik: () -> Unit,
    onNavigateToAbsensi: () -> Unit,
    onNavigateToPerizinan: () -> Unit,
    onNavigateToPembinaan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val santriList by viewModel.allSantri.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()
    val kelasList by viewModel.allKelas.collectAsState()
    val sesiToday by viewModel.sesiToday.collectAsState()
    val izinSantriList by viewModel.allIzinSantri.collectAsState()
    val guruIzinList by viewModel.allGuruIzin.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    var expandedRoleMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header: Pondok Modern Al Aqsha
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AlAqshaGreenPrimary
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SISTEM INFORMASI TERPADU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "Pondok Modern Al-Aqsha",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = AlAqshaGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Jatinangor, Sumedang • Jawa Barat",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        // Role Tag Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AlAqshaGold.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, AlAqshaGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = currentRole.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Date & Active Portal Switcher
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📅 Tanggal: $selectedDate",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "Sesi KBM: ${sesiToday.size} Terjadwal",
                                fontSize = 11.sp,
                                color = AlAqshaGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Live Metric Counters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Santri Terdaftar",
                    value = "${santriList.size}",
                    subtitle = "${kelasList.size} Rombel Aktif",
                    icon = Icons.Default.People,
                    accentColor = AlAqshaGreenPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Asatidz / Guru",
                    value = "${guruList.size}",
                    subtitle = "Pengampu Aktif",
                    icon = Icons.Default.School,
                    accentColor = AlAqshaGold,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Izin Santri",
                    value = "${izinSantriList.size}",
                    subtitle = "Pulang / Sakit",
                    icon = Icons.Default.ExitToApp,
                    accentColor = StatusIzin,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // SECTION: 4 MAIN MODULE NAVIGATION CARDS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MODUL UTAMA SISTEM TERPADU",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlAqshaGreenPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Pilih modul untuk mengakses fitur operasional pondok",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Navigation Card 1: AKADEMIK
        item {
            ModuleNavigationCard(
                title = "Akademik & Kurikulum",
                subtitle = "Jadwal Sesi KBM, Rombel Kelas, Penilaian Harian/UTS/UAS, dan Pembagian Guru Infal",
                icon = Icons.Default.School,
                badgeText = "${kelasList.size} Kelas • 18 Mapel",
                badgeColor = AlAqshaGreenPrimary,
                actionLabel = "Buka Modul Akademik",
                onClick = onNavigateToAkademik
            )
        }

        // Navigation Card 2: ABSENSI
        item {
            ModuleNavigationCard(
                title = "Absensi & Presensi Sesi KBM",
                subtitle = "Presensi KBM per sesi jam pelajaran, validasi kehadiran batas 07.00, bukti foto kamera & alert <75%",
                icon = Icons.Default.CheckCircle,
                badgeText = "Rule-04 Auto-Sinkron",
                badgeColor = StatusHadir,
                actionLabel = "Buka Presensi KBM",
                onClick = onNavigateToAbsensi
            )
        }

        // Navigation Card 3: PERIZINAN
        item {
            ModuleNavigationCard(
                title = "Perizinan & Dispensasi (Santri & Staff)",
                subtitle = "Formulir izin pulang, sakit poskestren, dispensasi santri, izin asatidz (aturan 6 jam) & live tracking",
                icon = Icons.Default.ExitToApp,
                badgeText = "${izinSantriList.size} Izin Aktif",
                badgeColor = StatusIzin,
                actionLabel = "Buka Layanan Perizinan",
                onClick = onNavigateToPerizinan
            )
        }

        // Navigation Card 4: PEMBINAAN
        item {
            ModuleNavigationCard(
                title = "Pembinaan, Akhlak & Prestasi",
                subtitle = "Pencatatan pelanggaran, poin kedisiplinan sholat jamaah, tahfidz Al-Qur'an, dan prestasi santri",
                icon = Icons.Default.Star,
                badgeText = "Pengasuhan & OPPMA",
                badgeColor = AlAqshaGold,
                actionLabel = "Buka Modul Pembinaan",
                onClick = onNavigateToPembinaan
            )
        }

        // Quick Role Portal Switcher
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AlAqshaGreenPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Akses Khusus Berdasarkan Peran:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AppRole.GURU,
                            AppRole.WALI_KELAS,
                            AppRole.PENGASUHAN,
                            AppRole.OPPMA
                        ).forEach { role ->
                            val isSelected = currentRole == role
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) AlAqshaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.setRole(role) }
                            ) {
                                Text(
                                    text = role.name.replace("_", " "),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AppRole.WALI_SANTRI,
                            AppRole.KESISWAAN,
                            AppRole.PIMPINAN,
                            AppRole.ADMIN
                        ).forEach { role ->
                            val isSelected = currentRole == role
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) AlAqshaGold else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.setRole(role) }
                            ) {
                                Text(
                                    text = role.name.replace("_", " "),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String,
    badgeColor: Color,
    actionLabel: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = badgeColor.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
