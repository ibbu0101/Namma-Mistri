package com.nammamistri.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [SiteEntity::class, LaborerEntity::class, WageLogEntity::class, MaterialRateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun siteDao(): SiteDao
    abstract fun laborerDao(): LaborerDao
    abstract fun materialRateDao(): MaterialRateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_mistri_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        // Pre-populate default material rates
                        val dao = database.materialRateDao()
                        dao.insertAll(
                            listOf(
                                MaterialRateEntity(MaterialType.CEMENT_BAG.name, 400.0),
                                MaterialRateEntity(MaterialType.BRICK_PIECE.name, 8.0),
                                MaterialRateEntity(MaterialType.SAND_LOAD.name, 4500.0)
                            )
                        )
                    }
                }
            }
        }
    }
}
