package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Absensi
import com.example.data.model.AppConfig
import com.example.data.model.AuditLog
import com.example.data.model.BiodataRequest
import com.example.data.model.CatatanSantri
import com.example.data.model.Guru
import com.example.data.model.GuruIzin
import com.example.data.model.IzinSantri
import com.example.data.model.Jadwal
import com.example.data.model.Kelas
import com.example.data.model.LedgerAkhlak
import com.example.data.model.LedgerUnit
import com.example.data.model.MataPelajaran
import com.example.data.model.Nilai
import com.example.data.model.OrangTua
import com.example.data.model.Santri
import com.example.data.model.SesiKbm
import com.example.data.model.User
import com.example.data.model.WhatsAppLog

@Database(
    entities = [
        User::class,
        Santri::class,
        Guru::class,
        OrangTua::class,
        Kelas::class,
        MataPelajaran::class,
        Jadwal::class,
        SesiKbm::class,
        Absensi::class,
        IzinSantri::class,
        GuruIzin::class,
        Nilai::class,
        CatatanSantri::class,
        BiodataRequest::class,
        AuditLog::class,
        WhatsAppLog::class,
        AppConfig::class,
        LedgerAkhlak::class,
        LedgerUnit::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AlAqshaDao

    companion object {
        const val DATABASE_NAME = "al_aqsha_santri.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
