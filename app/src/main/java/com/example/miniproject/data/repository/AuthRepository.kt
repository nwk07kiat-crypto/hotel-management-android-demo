package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.entity.GuestEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// TODO: Replace with Supabase Auth session model when Supabase is integrated
data class UserSession(
    val role: String, // "Guest", "Front-Desk", "Housekeeping"
    val email: String,
    val displayName: String,
    val guestId: Long? = null
)

class AuthRepository(private val guestDao: GuestDao) {

    private val _currentSession = MutableStateFlow<UserSession?>(null)
    val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    // TODO: Replace with Supabase Auth credentials database
    private val inMemoryGuestAccounts = mutableMapOf<String, String>(
        "guest123@gmail.com" to "123456g"
    )

    // TODO: Replace with Supabase Auth staff account database
    private val staffAccounts = mapOf(
        "FDstaff123@gmail.com" to Pair("123456fd", "Front-Desk"),
        "HKstaff123@gmail.com" to Pair("123456hk", "Housekeeping")
    )

    suspend fun loginGuest(email: String, password: String): ValidationResult {
        val trimmedEmail = email.trim()
        val trimmedPass = password.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            return ValidationResult.error("Please enter email address and password.")
        }

        // TODO: Replace with Supabase Auth signInWithPassword
        val storedPass = inMemoryGuestAccounts[trimmedEmail]
        if (storedPass == null || storedPass != trimmedPass) {
            return ValidationResult.error("Invalid email or password.")
        }

        // Ensure a corresponding GuestEntity exists in Room database
        var guest = guestDao.getGuestByEmail(trimmedEmail)
        if (guest == null) {
            val guestId = guestDao.insertGuest(
                GuestEntity(
                    fullName = "Anna",
                    icPassportNo = "980101-14-1234",
                    phoneNo = "012-345-6789",
                    email = trimmedEmail,
                    vipPreference = "High floor · Quiet room"
                )
            )
            guest = guestDao.getGuestByIc("980101-14-1234") ?: GuestEntity(
                guestId = guestId,
                fullName = "Anna",
                icPassportNo = "980101-14-1234",
                phoneNo = "012-345-6789",
                email = trimmedEmail,
                vipPreference = "High floor · Quiet room"
            )
        }

        _currentSession.value = UserSession(
            role = "Guest",
            email = guest.email,
            displayName = guest.fullName,
            guestId = guest.guestId
        )
        return ValidationResult.Success
    }

    suspend fun loginStaff(email: String, password: String, selectedRole: String): ValidationResult {
        val trimmedEmail = email.trim()
        val trimmedPass = password.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            return ValidationResult.error("Please enter staff email and password.")
        }

        // TODO: Replace with Supabase Auth staff authentication
        val expected = staffAccounts[trimmedEmail]
        if (expected == null || expected.first != trimmedPass) {
            return ValidationResult.error("Invalid staff credentials.")
        }

        if (expected.second != selectedRole) {
            return ValidationResult.error("Role mismatch! Selected '$selectedRole' does not match credentials for $trimmedEmail.")
        }

        _currentSession.value = UserSession(
            role = selectedRole,
            email = trimmedEmail,
            displayName = if (selectedRole == "Front-Desk") "Front-Desk Staff" else "Housekeeping Staff",
            guestId = null
        )
        return ValidationResult.Success
    }

    suspend fun registerGuestAccount(
        fullName: String,
        icPassportNo: String,
        phoneNo: String,
        email: String,
        password: String,
        guestRepository: GuestRepository
    ): ValidationResult {
        val trimmedEmail = email.trim()
        val trimmedPass = password.trim()

        if (fullName.isBlank()) return ValidationResult.error("Full name is required.")
        if (icPassportNo.isBlank()) return ValidationResult.error("IC / Passport number is required.")
        if (phoneNo.isBlank()) return ValidationResult.error("Phone number is required.")
        if (trimmedEmail.isBlank()) return ValidationResult.error("Email address is required.")
        if (trimmedPass.length < 6) return ValidationResult.error("Password must be at least 6 characters.")

        if (inMemoryGuestAccounts.containsKey(trimmedEmail)) {
            return ValidationResult.error("An account with email '$trimmedEmail' already exists.")
        }

        // Save GuestEntity into Room database via GuestRepository
        val newGuest = GuestEntity(
            fullName = fullName.trim(),
            icPassportNo = icPassportNo.trim(),
            phoneNo = phoneNo.trim(),
            email = trimmedEmail,
            vipPreference = "Regular guest"
        )

        val saveRes = guestRepository.saveGuest(newGuest)
        if (!saveRes.isValid) {
            return saveRes
        }

        // Store account credentials
        inMemoryGuestAccounts[trimmedEmail] = trimmedPass

        // Auto log-in newly registered guest
        val registeredGuest = guestDao.getGuestByEmail(trimmedEmail)
        _currentSession.value = UserSession(
            role = "Guest",
            email = trimmedEmail,
            displayName = fullName.trim(),
            guestId = registeredGuest?.guestId ?: 0L
        )

        return ValidationResult.Success
    }

    fun logout() {
        _currentSession.value = null
    }

    fun setGuestSession(guest: GuestEntity) {
        _currentSession.value = UserSession(
            role = "Guest",
            email = guest.email,
            displayName = guest.fullName,
            guestId = guest.guestId
        )
    }
}
