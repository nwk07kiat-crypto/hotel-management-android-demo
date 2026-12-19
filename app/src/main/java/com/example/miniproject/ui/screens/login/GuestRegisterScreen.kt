package com.example.miniproject.ui.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.data.AppContainer
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import kotlinx.coroutines.launch

class IcNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text.filter { it.isDigit() }.take(12)
        val sb = StringBuilder()
        for (i in raw.indices) {
            if (i == 6 || i == 8) {
                sb.append('-')
            }
            sb.append(raw[i])
        }
        val formatted = sb.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                return when {
                    clamped <= 6 -> clamped
                    clamped <= 8 -> clamped + 1
                    else -> (clamped + 2).coerceAtMost(formatted.length)
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return when {
                    clamped <= 6 -> clamped
                    clamped <= 9 -> (clamped - 1).coerceAtLeast(0)
                    else -> (clamped - 2).coerceAtLeast(0)
                }
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

fun formatIcNumberInput(rawInput: String): String {
    val digits = rawInput.filter { it.isDigit() }.take(12)
    val sb = StringBuilder()
    for (i in digits.indices) {
        if (i == 6 || i == 8) {
            sb.append('-')
        }
        sb.append(digits[i])
    }
    return sb.toString()
}

@Composable
fun GuestRegisterScreen(
    appContainer: AppContainer,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var username by remember { mutableStateOf("Anna") }
    var icPassportNo by remember { mutableStateOf("980101141234") }
    var phoneNo by remember { mutableStateOf("0123456789") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Back Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateToLogin) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Create your account",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Make yourself at home.",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "One account for every Sunny Hotel stay.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Username Input (Alphabets only)
        OutlinedTextField(
            value = username,
            onValueChange = { raw ->
                username = raw.filter { c -> c.isLetter() || c == ' ' }
                errorMessage = null
            },
            label = { Text("Username") },
            placeholder = { Text("Username (alphabets only)") },
            supportingText = { Text("Alphabets only (no digits or special characters)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorderGrey
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // IC Number Input (XXXXXX-XX-XXXX)
        OutlinedTextField(
            value = icPassportNo,
            onValueChange = { raw ->
                icPassportNo = raw.filter { it.isDigit() }.take(12)
                errorMessage = null
            },
            label = { Text("IC Number") },
            placeholder = { Text("XXXXXX-XX-XXXX") },
            supportingText = { Text("12 numeric digits (format XXXXXX-XX-XXXX)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorderGrey
            ),
            singleLine = true,
            visualTransformation = IcNumberVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Phone Number Input (10-11 Digits)
        OutlinedTextField(
            value = phoneNo,
            onValueChange = { raw ->
                phoneNo = raw.filter { it.isDigit() }.take(11)
                errorMessage = null
            },
            label = { Text("Phone number") },
            placeholder = { Text("0123456789") },
            supportingText = { Text("10 to 11 digits only (no letters or special characters)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorderGrey
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email Address Input
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = { Text("Email address") },
            placeholder = { Text("guest@example.com") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorderGrey
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password Input
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = { Text("Password") },
            placeholder = { Text("Minimum 8 characters (must include letters and digits)") },
            supportingText = { Text("Minimum 8 characters (must include letters and digits)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RoyalBlue,
                unfocusedBorderColor = CardBorderGrey
            ),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        InlineErrorText(message = errorMessage)

        Spacer(modifier = Modifier.height(16.dp))

        // Disclaimer Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Your details stay private",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "By creating an account, you agree to the booking terms and privacy notice in this concept.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onNavigateToLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, RoyalBlue)
        ) {
            Text(
                text = "Already have an account? Sign in",
                color = RoyalBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        isLoading = true
                        errorMessage = null

                        val trimmedPass = password.trim()
                        val hasMinLength = trimmedPass.length >= 8
                        val hasAlpha = trimmedPass.any { it.isLetter() }
                        val hasDigit = trimmedPass.any { it.isDigit() }

                        if (!hasMinLength) {
                            errorMessage = "Password must be at least 8 characters long."
                            return@launch
                        }
                        if (!(hasAlpha && hasDigit)) {
                            errorMessage = "Password must contain a combination of both alphabets and digits."
                            return@launch
                        }

                        val formattedIc = if (icPassportNo.length == 12) {
                            "${icPassportNo.substring(0, 6)}-${icPassportNo.substring(6, 8)}-${icPassportNo.substring(8, 12)}"
                        } else {
                            icPassportNo
                        }

                        if (formattedIc.length != 14 || !Regex("^\\d{6}-\\d{2}-\\d{4}$").matches(formattedIc)) {
                            errorMessage = "IC number must contain 12 numeric digits (format XXXXXX-XX-XXXX)."
                            return@launch
                        }

                        val res = appContainer.authRepository.registerGuestAccount(
                            fullName = username,
                            icPassportNo = formattedIc,
                            phoneNo = phoneNo,
                            email = email,
                            password = password,
                            guestRepository = appContainer.guestRepository
                        )
                        if (res.isValid) {
                            try { appContainer.supabaseSyncManager.pullAllFromSupabase() } catch (_: Exception) {}
                            onRegisterSuccess()
                        } else {
                            errorMessage = res.errorMessage
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("AuthRegister", "Registration failed", e)
                        errorMessage = "Registration failed: ${e.localizedMessage ?: "Unexpected error"}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text(
                text = if (isLoading) "Creating account..." else "Create account",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
