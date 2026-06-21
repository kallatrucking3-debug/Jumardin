package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SparepartEntity::class], version = 1, exportSchema = false)
abstract class SparepartDatabase : RoomDatabase() {
    abstract fun sparepartDao(): SparepartDao

    companion object {
        @Volatile
        private var INSTANCE: SparepartDatabase? = null

        fun getDatabase(context: Context): SparepartDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SparepartDatabase::class.java,
                    "sparepart_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
