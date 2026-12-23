package com.tajalhowah.myapplication.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persists whether the app onboarding walkthrough has been completed.
 *
 * Implementation: [DataStoreOnboardingStore] backed by `preferencesDataStore("app_onboarding")`,
 * provided from [com.tajalhowah.myapplication.di.DataModule].
 */
interface OnboardingStore {

    /** Emits `false` until first DataStore emission, then the persisted completion flag. */
    val completedFlow: Flow<Boolean>

    suspend fun markCompleted()
    suspend fun reset()
}
