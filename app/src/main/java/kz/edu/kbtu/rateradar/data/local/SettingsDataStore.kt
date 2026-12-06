package kz.edu.kbtu.rateradar.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** One DataStore file "settings" for the whole app. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
