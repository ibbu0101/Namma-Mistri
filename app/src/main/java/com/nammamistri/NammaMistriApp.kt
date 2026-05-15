package com.nammamistri

import android.app.Application
import com.nammamistri.data.AppDatabase
import com.nammamistri.data.NammaMistriRepository

class NammaMistriApp : Application() {
    // Lazy initialization of Database and Repository
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { NammaMistriRepository(database.siteDao(), database.laborerDao(), database.materialRateDao()) }
}
