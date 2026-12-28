package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ConceptExplanationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MiMaestroDatabase : RoomDatabase() {
    abstract fun explanationDao(): ConceptExplanationDao

    companion object {
        @Volatile
        private var INSTANCE: MiMaestroDatabase? = null

        fun getInstance(context: Context): MiMaestroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiMaestroDatabase::class.java,
                    "mi_maestro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
