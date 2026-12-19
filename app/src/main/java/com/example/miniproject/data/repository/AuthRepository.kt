package com.example.miniproject.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class UserSession(
    val role: String, // "Guest", "Front-Desk", "Housekeeping"
    val email: String,
    val displayName: String,
    val guestId: Long? = null
)

class AuthRepository(
    context: Context,
    private val guestDao: GuestDao,
    private val syncManager: SupabaseSyncManager? = null
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sunny_hotel_user_session", Context.MODE_PRIVATE)

    private val _currentSession = MutableStateFlow<UserSession?>(loadSavedSession())
    val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    private fun loadSavedSession(): UserSession? {
        val jsonStr = prefs.getString("user_session_json", null) ?: return null
        return try {
            val json = JSONObject(jsonStr)
            UserSession(
                role = json.getString("role"),
                email = json.getString("email"),
                displayName = json.getString("displayName"),
                guestId = if (json.has("guestId") && !json.isNull("guestId")) json.getLong("guestId") else null
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveSession(session: UserSession?) {
        _currentSession.value = session
        if (session == null) {
            prefs.edit().remove("user_session_json").apply()
        } else {
            val json = JSONObject().apply {
                put("role", session.role)
                put("email", session.email)
                put("displayName", session.displayName)
                if (session.guestId != null) put("guestId", session.guestId)
            }
            prefs.edit().putString("user_session_json", json.toString()).apply()
        }
    }

    private fun getGuestAccounts(): MutableMap<String, String> {
        val stored = prefs.getString("guest_accounts_map", null)
        val map = mutableMapOf("guest123@gmail.com" to "123456g")
        if (!stored.isNullOrBlank()) {
            try {
                val json = JSONObject(stored)
                json.keys().forEach { key ->
                    map[key.lowercase()] = json.getString(key)
                }
            } catch (_: Exception) {}
        }
        return map
    }

    private fun saveGuestCredentials(email: String, pass: String) {
        val map = getGuestAccounts()
        map[email.trim().lowercase()] = pass
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString("guest_accounts_map", json.toString()).apply()
    }

    // Local-Only Default Staff Accounts (No Supabase staff table required)
    private val staffAccounts = mapOf(
        "fdstaff123@gmail.com" to Triple("123456fd", "Front-Desk", "Aina Sofea"),
        "hkstaff123@gmail.com" to Triple("123456hk", "Housekeeping", "Siti Nurhaliza")
    )

    private suspend fun safeInsertOrFetchGuest(guestEntity: GuestEntity): GuestEntity {
        val existingByEmail = guestDao.getGuestByEmail(guestEntity.email)
        if (existingByEmail != null) return existingByEmail

        val existingByIc = guestDao.getGuestByIc(guestEntity.icPassportNo)
        if (existingByIc != null) return existingByIc

        return try {
            val generatedId = guestDao.insertGuest(guestEntity)
            val created = guestEntity.copy(guestId = generatedId)
            try { syncManager?.pushGuest(created, isNew = true) } catch (_: Exception) {}
            created
        } catch (e: Exception) {
            Log.w("AuthRepository", "Safe insert guest collision fallback", e)
            guestDao.getGuestByEmail(guestEntity.email)
                ?: guestDao.getGuestByIc(guestEntity.icPassportNo)
                ?: guestEntity.copy(guestId = 1L)
        }
    }

    suspend fun loginGuest(email: String, password: String): ValidationResult {
        return withContext(Dispatchers.IO) {
            try {
                val trimmedEmail = email.trim().lowercase()
                val trimmedPass = password.trim()

                if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
                    return@withContext ValidationResult.error("Please enter both email and password.")
                }

                // Try pulling latest from Supabase first (for online sync)
                try {
                    syncManager?.pullAllFromSupabase()
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Supabase sync pull during guest login failed", e)
                }

                var guest = guestDao.getGuestByEmail(trimmedEmail)
                val guestAccounts = getGuestAccounts()
                val storedPass = guestAccounts[trimmedEmail]

                // Check demo account specifically
                if (trimmedEmail == "guest123@gmail.com") {
                    if (trimmedPass != "123456g") {
                        return@withContext ValidationResult.error("Incorrect password. Please try again.")
                    }
                    if (guest == null) {
                        val demoEntity = GuestEntity(
                            fullName = "Anna",
                            icPassportNo = "980101-14-1234",
                            phoneNo = "0123456789",
                            email = "guest123@gmail.com",
                            vipPreference = "Regular guest",
                            password = "123456g"
                        )
                        guest = safeInsertOrFetchGuest(demoEntity)
                    }
                    saveGuestCredentials("guest123@gmail.com", "123456g")
                    val session = UserSession(
                        role = "Guest",
                        email = guest.email,
                        displayName = guest.fullName,
                        guestId = guest.guestId
                    )
                    saveSession(session)
                    return@withContext ValidationResult.Success
                }

                // Non-demo accounts
                if (guest == null && storedPass == null) {
                    return@withContext ValidationResult.error("No guest account found with this email. Please check your email or register a new account.")
                }

                val expectedPassword = guest?.password ?: storedPass
                if (expectedPassword != trimmedPass) {
                    return@withContext ValidationResult.error("Incorrect password. Please try again.")
                }

                if (guest == null) {
                    val newGuestEntity = GuestEntity(
                        fullName = "Guest User",
                        icPassportNo = "99${(System.currentTimeMillis() % 1000000000L).toString().padStart(9, '0')}",
                        phoneNo = "0123456789",
                        email = trimmedEmail,
                        vipPreference = "Regular guest",
                        password = trimmedPass
                    )
                    guest = safeInsertOrFetchGuest(newGuestEntity)
                }

                saveGuestCredentials(trimmedEmail, trimmedPass)

                val session = UserSession(
                    role = "Guest",
                    email = guest.email,
                    displayName = guest.fullName,
                    guestId = guest.guestId
                )
                saveSession(session)
                return@withContext ValidationResult.Success
            } catch (e: Exception) {
                Log.e("AuthLogin", "Login failed", e)
                return@withContext ValidationResult.error("Login failed: ${e.localizedMessage ?: "Unexpected error"}")
            }
        }
    }

    suspend fun loginStaff(email: String, password: String, selectedRole: String): ValidationResult {
        return withContext(Dispatchers.IO) {
            try {
                val trimmedEmail = email.trim().lowercase()
                val trimmedPass = password.trim()

                if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
                    return@withContext ValidationResult.error("Please enter staff email and password.")
                }

                val expected = staffAccounts[trimmedEmail]
                if (expected == null) {
                    return@withContext ValidationResult.error("Invalid $selectedRole credentials. Please check your email, password, and selected role.")
                }

                val (correctPass, actualRole, displayName) = expected

                if (correctPass != trimmedPass) {
                    return@withContext ValidationResult.error("Incorrect password. Please try again.")
                }

                if (actualRole != selectedRole) {
                    return@withContext ValidationResult.error("This account belongs to $actualRole. Please switch the role selector to $actualRole.")
                }

                val session = UserSession(
                    role = selectedRole,
                    email = email.trim(),
                    displayName = displayName,
                    guestId = null
                )
                saveSession(session)
                return@withContext ValidationResult.Success
            } catch (e: Exception) {
                Log.e("AuthLogin", "Staff login failed", e)
                return@withContext ValidationResult.error("Staff login error: ${e.localizedMessage ?: "Unexpected error"}")
            }
        }
    }

    suspend fun registerGuestAccount(
        fullName: String,
        icPassportNo: String,
        phoneNo: String,
        email: String,
        password: String,
        guestRepository: GuestRepository
    ): ValidationResult {
        val trimmedName = fullName.trim()
        val trimmedIc = icPassportNo.trim()
        val trimmedPhone = phoneNo.filter { it.isDigit() }
        val trimmedEmail = email.trim().lowercase()
        val trimmedPass = password.trim()

        if (trimmedName.isBlank() || !trimmedName.any { it.isLetter() } || !trimmedName.all { it.isLetter() || it == ' ' }) {
            return ValidationResult.error("Username must contain alphabets only (no digits or special characters).")
        }

        if (!Regex("^\\d{6}-\\d{2}-\\d{4}$").matches(trimmedIc)) {
            return ValidationResult.error("IC number must follow the format XXXXXX-XX-XXXX (12 digits).")
        }

        if (trimmedPhone.length !in 10..11) {
            return ValidationResult.error("Phone number must be 10 to 11 digits only (no letters or special characters).")
        }

        if (trimmedEmail.isBlank()) {
            return ValidationResult.error("Email address is required.")
        }

        val hasMinLength = trimmedPass.length >= 8
        val hasAlpha = trimmedPass.any { it.isLetter() }
        val hasDigit = trimmedPass.any { it.isDigit() }

        if (!hasMinLength) {
            return ValidationResult.error("Password must be at least 8 characters long.")
        }
        if (!(hasAlpha && hasDigit)) {
            return ValidationResult.error("Password must contain a combination of both alphabets and digits.")
        }

        val guestAccounts = getGuestAccounts()
        if (guestAccounts.containsKey(trimmedEmail) || guestDao.getGuestByEmail(trimmedEmail) != null) {
            return ValidationResult.error("An account with email '$trimmedEmail' already exists.")
        }

        val newGuest = GuestEntity(
            fullName = trimmedName,
            icPassportNo = trimmedIc,
            phoneNo = trimmedPhone,
            email = trimmedEmail,
            vipPreference = "Regular guest",
            password = trimmedPass
        )

        val saveRes = guestRepository.saveGuest(newGuest)
        if (!saveRes.isValid) {
            return saveRes
        }

        saveGuestCredentials(trimmedEmail, trimmedPass)

        val registeredGuest = guestDao.getGuestByEmail(trimmedEmail)
        val session = UserSession(
            role = "Guest",
            email = trimmedEmail,
            displayName = trimmedName,
            guestId = registeredGuest?.guestId ?: 0L
        )
        saveSession(session)
        return ValidationResult.Success
    }

    fun logout() {
        saveSession(null)
    }

    fun setGuestSession(guest: GuestEntity) {
        val session = UserSession(
            role = "Guest",
            email = guest.email,
            displayName = guest.fullName,
            guestId = guest.guestId
        )
        saveSession(session)
    }

    fun updateGuestSessionId(guestId: Long) {
        val cur = _currentSession.value
        if (cur != null) {
            val updated = cur.copy(guestId = guestId)
            saveSession(updated)
        }
    }
}
