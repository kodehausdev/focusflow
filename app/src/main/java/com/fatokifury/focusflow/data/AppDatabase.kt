package com.fatokifury.focusflow.data // Or your specific data package

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FocusSessionEvent::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun focusSessionEventDao(): FocusSessionEventDao

    companion object {
        // Volatile annotation ensures that the INSTANCE variable is always up-to-date
        // and the same to all execution threads.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // If the INSTANCE is not null, then return it,
            // if it is, then create the database
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "focus_flow_database" // Name of your database file
                )
                    // Wipes and rebuilds instead of migrating if no Migration object.
                    // Migration is not covered in this basic setup.
                    // .fallbackToDestructiveMigration() // Use this during development if you change schema often
                    .build()
                INSTANCE = instance
                // return instance
                instance
            }
        }
    }
}
