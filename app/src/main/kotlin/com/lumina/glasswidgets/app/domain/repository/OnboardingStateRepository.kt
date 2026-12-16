package com.lumina.glasswidgets.app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Persisted "has the user finished onboarding" flag. Defaults to false on first launch. */
interface OnboardingStateRepository {
    val isOnboardingCompleted: Flow<Boolean>

    /** Called when the user finishes or skips the onboarding introduction. */
    suspend fun markOnboardingCompleted()
}
