package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        CandidateProfile::class,
        Message::class,
        CoinTransaction::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DatingDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun candidateProfileDao(): CandidateProfileDao
    abstract fun messageDao(): MessageDao
    abstract fun coinTransactionDao(): CoinTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: DatingDatabase? = null

        fun getDatabase(context: Context): DatingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatingDatabase::class.java,
                    "dating_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
