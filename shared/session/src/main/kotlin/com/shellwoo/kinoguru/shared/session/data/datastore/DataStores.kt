package com.shellwoo.kinoguru.shared.session.data.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

private const val SESSION_DATA_STORE = "SESSION_DATA_STORE"

val Context.sessionDataStore by preferencesDataStore(SESSION_DATA_STORE)
