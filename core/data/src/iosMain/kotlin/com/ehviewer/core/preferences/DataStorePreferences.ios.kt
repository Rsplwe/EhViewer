package com.ehviewer.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.ehviewer.core.files.filesDir

actual fun getDataStore(name: String?): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath {
    filesDir / "${name ?: "preferences"}.preferences_pb"
}
