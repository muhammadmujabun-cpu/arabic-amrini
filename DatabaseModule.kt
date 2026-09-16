package com.example.di

import android.content.Context
import com.example.data.local.AlAqshaDao
import com.example.data.local.AppDatabase
import com.example.data.repository.AlAqshaRepository

/**
 * DatabaseModule - Dependency Injection Module for Local Room Database
 *
 * Provides singleton dependencies for AppDatabase, AlAqshaDao, and AlAqshaRepository
 * to decouple database instantiation, manage connection lifecycle, and support test overrides.
 */
object DatabaseModule {

    @Volatile
    private var databaseInstance: AppDatabase? = null

    @Volatile
    private var repositoryInstance: AlAqshaRepository? = null

    /**
     * Provides the singleton instance of AppDatabase, initializing the SQLite Room connection.
     */
    fun provideDatabase(context: Context): AppDatabase {
        return databaseInstance ?: synchronized(this) {
            databaseInstance ?: AppDatabase.getInstance(context).also {
                databaseInstance = it
            }
        }
    }

    /**
     * Provides the AlAqshaDao instance directly from the AppDatabase instance.
     */
    fun provideDao(database: AppDatabase): AlAqshaDao {
        return database.dao()
    }

    /**
     * Convenience provider for AlAqshaDao using application context.
     */
    fun provideDao(context: Context): AlAqshaDao {
        return provideDatabase(context).dao()
    }

    /**
     * Provides the singleton AlAqshaRepository instance using injected DAO and context.
     */
    fun provideRepository(context: Context): AlAqshaRepository {
        return repositoryInstance ?: synchronized(this) {
            repositoryInstance ?: AlAqshaRepository(
                dao = provideDao(context),
                context = context.applicationContext
            ).also {
                repositoryInstance = it
            }
        }
    }

    /**
     * Allows test suites to inject custom or in-memory Room database instances.
     */
    fun setDatabaseForTesting(database: AppDatabase?) {
        databaseInstance = database
        repositoryInstance = null
    }
}
