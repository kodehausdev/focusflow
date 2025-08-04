package com.fatokifury.focusflow

import android.app.Application
import com.fatokifury.focusflow.data.AppDatabase
import com.fatokifury.focusflow.data.FocusRepository // Adjust import if you placed it elsewhere

class FocusFlowApplication : Application() {

    // Using by lazy so the database and repository are only created when they're needed
    // and only once.
    val database by lazy { AppDatabase.getDatabase(this) }
    val focusRepository by lazy { FocusRepository(database.focusSessionEventDao()) }

    override fun onCreate() {
        super.onCreate()
        // You can perform other app-wide initializations here
    }
}