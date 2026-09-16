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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AlAqshaViewModel
import com.example.ui.components.StatCard
import com.example.ui.theme.AlAqshaGold
import com.example.ui.theme.AlAqshaGreenDark
import com.example.ui.theme.AlAqshaGreenPrimary
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirBg

@Composable
fun PimpinanScreen(
    viewModel: AlAqshaViewModel,
    modifier: Modifier = Modifier
) {
    val sesiList by viewModel.sesiToday.collectAsState()
    val guruList by viewModel.allGuru.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pimpinan Header Card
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
                                text = "PORTAL PIMPINAN (KMMI & KEPALA SEKOLAH)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGreenPrimary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Eksekutif Dashboard KBM",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pengawasan Mutu Pembelajaran & Kepesantrenan",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Kelengkapan Sesi",
                            value = "98.4%",
                            subtitle = "Target KPI: ≥98%",
                            icon = Icons.Default.CheckCircle,
                            accentColor = StatusHadir,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Kelas Kosong",
                            value = "0 Kasus",
                            subtitle = "Target KPI: 0 Kasus",
                            icon = Icons.Default.Shield,
                            accentColor = AlAqshaGreenDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Section: KPI Keberhasilan (Blueprint Section 3.3)
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "EVALUASI KPI KEBERHASILAN (SECTION 3.3 DOKUMEN):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlAqshaGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val kpis = listOf(
                        Triple("Kelengkapan Absensi Sesi", "Target ≥ 98% aktif", "Capaian: 98.4% (Tuntas)"),
                        Triple("Ketepatan Perizinan", "100% izin masuk sesi terdampak", "Capaian: 100% (Tersinkron)"),
                        Triple("Kelas Kosong Tanpa Status", "Target: 0 kasus", "Capaian: 0 Kasus (Terpenuhi)"),
                        Triple("Alert Presensi < 75%", "100% santri terdeteksi", "Capaian: 100% Notifikasi Siap"),
                        Triple("Audit Perubahan Kritis", "100% perubahan tercatat", "Capaian: 100% Audit Log Aktif")
                    )

                    kpis.forEach { (judul, target, capaian) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(judul, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(target, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = StatusHadirBg,
                                border = BorderStroke(1.dp, StatusHadir.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = capaian,
                                    color = StatusHadir,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section: Ringkasan Sesi Hari Ini
        item {
            Text(
                text = "MONITORING KBM & PENUGASAN GURU INFAL:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(sesiList) { sesi ->
            val guru = guruList.find { it.id == sesi.guruId }
            val infal = guruList.find { it.id == sesi.guruInfalId }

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
                    Column {
                        Text(
                            text = "Jam ${sesi.jamKode} (${sesi.waktuMulai} - ${sesi.waktuSelesai}) • Kelas ${sesi.kelasId.replace("KLS-", "")}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Guru Utama: ${guru?.nama ?: sesi.guruId}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (infal != null) {
                            Text(
                                text = "Pengganti (Infal): ${infal.nama}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlAqshaGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (sesi.status) {
                            "COMPLETED" -> StatusHadirBg
                            "OPEN" -> AlAqshaGreenPrimary.copy(alpha = 0.12f)
                            "SUBSTITUTE_ASSIGNED" -> AlAqshaGold.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = sesi.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (sesi.status) {
                                "COMPLETED" -> StatusHadir
                                "OPEN" -> AlAqshaGreenPrimary
                                "SUBSTITUTE_ASSIGNED" -> AlAqshaGold
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
