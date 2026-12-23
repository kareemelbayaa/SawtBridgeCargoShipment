package com.tajalhowah.myapplication.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.tajalhowah.myapplication.domain.repository.OnboardingStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "app_onboarding")

@Singleton
class DataStoreOnboardingStore @Inject constructor(
    @ApplicationContext private val context: Context
) : OnboardingStore {

    private val completedKey = booleanPreferencesKey("completed")

    override val completedFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[completedKey] ?: false
        }

    override suspend fun markCompleted() {
        context.dataStore.edit { preferences ->
            preferences[completedKey] = true
        }
    }

    override suspend fun reset() {
        context.dataStore.edit { preferences ->
            preferences[completedKey] = false
        }
    }
}
