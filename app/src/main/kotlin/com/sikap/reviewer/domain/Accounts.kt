package com.sikap.reviewer.domain

data class StudyAccount(val email: String)

class AccountFailure(val reason: Reason) : Exception() {
    enum class Reason { Unavailable, IncorrectCredentials, Unconfirmed, InvalidCode, WeakPassword, Expired, RateLimited, Storage, Rejected }
}

interface Accounts {
    val configured: Boolean
    suspend fun restore(): StudyAccount?
    suspend fun signIn(email: String, password: String): StudyAccount
    suspend fun signUp(email: String, password: String): StudyAccount?
    suspend fun confirm(email: String, code: String): StudyAccount
    suspend fun resendConfirmation(email: String)
    suspend fun sendRecovery(email: String)
    suspend fun resetPassword(email: String, code: String, password: String)
    suspend fun loadProfile(): StudyProfile?
    suspend fun saveProfile(profile: StudyProfile)
    suspend fun signOut(): Boolean
}
