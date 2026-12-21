package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow

/**
 * Interface for persisting authentication sessions across app restarts.
 * Implementations can use encrypted shared preferences, secure storage, or other mechanisms.
 */
interface SessionStore {
    /** Emits the current auth session, or null if not logged in */
    val sessionFlow: Flow<AuthSession?>

    /** Saves the given auth session */
    suspend fun save(session: AuthSession)

    /** Clears the stored session (logs out) */
    suspend fun clear()

    /** Loads the stored auth session, returns null if not logged in */
    suspend fun load(): AuthSession?
}