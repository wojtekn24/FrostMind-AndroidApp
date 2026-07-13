package com.frostmind

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

enum class AuthMode {
    LOGIN, REGISTER, FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://frostmind-73e70-default-rtdb.europe-west1.firebasedatabase.app/").reference
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val credentialManager = CredentialManager.create(context)
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepNavy.copy(alpha = 0.7f))
                .border(1.dp, FrostBlue.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when(mode) {
                    AuthMode.LOGIN -> "FROST LOGIN"
                    AuthMode.REGISTER -> "CREATE ACCOUNT"
                    AuthMode.FORGOT_PASSWORD -> "RESET PASSWORD"
                },
                color = IceWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(color = CrystalCyan, modifier = Modifier.padding(vertical = 16.dp))
            } else {
                when (mode) {
                    AuthMode.LOGIN -> {
                        LoginForm(
                            onLoginClick = { email, password ->
                                isLoading = true
                                errorMessage = null
                                infoMessage = null
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val user = auth.currentUser
                                            if (user != null && user.isEmailVerified) {
                                                isLoading = false
                                                onLoginSuccess()
                                            } else {
                                                isLoading = false
                                                errorMessage = "Please verify your email address. Check your inbox."
                                                auth.signOut()
                                            }
                                        } else {
                                            isLoading = false
                                            errorMessage = task.exception?.localizedMessage
                                        }
                                    }
                            },
                            onForgotPasswordClick = {
                                mode = AuthMode.FORGOT_PASSWORD
                                errorMessage = null
                                infoMessage = null
                            }
                        )
                    }
                    AuthMode.REGISTER -> {
                        RegisterForm(
                            onRegisterClick = { nickname, email, password ->
                                isLoading = true
                                errorMessage = null
                                infoMessage = null
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val user = auth.currentUser
                                            if (user != null) {
                                                // Save nickname to database
                                                database.child("users").child(user.uid).child("displayName").setValue(nickname)
                                                database.child("users").child(user.uid).child("uid").setValue(user.uid)
                                                
                                                user.sendEmailVerification()
                                                    .addOnCompleteListener { verifyTask ->
                                                        isLoading = false
                                                        if (verifyTask.isSuccessful) {
                                                            infoMessage = "Verification email sent to $email. Please confirm your account."
                                                            mode = AuthMode.LOGIN
                                                            auth.signOut()
                                                        } else {
                                                            errorMessage = verifyTask.exception?.localizedMessage
                                                        }
                                                    }
                                            }
                                        } else {
                                            isLoading = false
                                            errorMessage = task.exception?.localizedMessage
                                        }
                                    }
                            }
                        )
                    }
                    AuthMode.FORGOT_PASSWORD -> {
                        ForgotPasswordForm(
                            onResetClick = { email ->
                                if (email.isBlank()) {
                                    errorMessage = "Please enter your email"
                                } else {
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    auth.sendPasswordResetEmail(email)
                                        .addOnCompleteListener {
                                            isLoading = false
                                            infoMessage = "If the e-mail exists in the database, the reset link was sent to it"
                                        }
                                }
                            },
                            onBackClick = {
                                mode = AuthMode.LOGIN
                                errorMessage = null
                                infoMessage = null
                            }
                        )
                    }
                }
            }

            errorMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            infoMessage?.let {
                Text(
                    text = it,
                    color = CrystalCyan,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            if (mode != AuthMode.FORGOT_PASSWORD) {
                Spacer(modifier = Modifier.height(16.dp))

                // Google Sign In Button
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            infoMessage = null
                            try {
                                val rawNonce = UUID.randomUUID().toString()
                                val bytes = rawNonce.toByteArray()
                                val md = MessageDigest.getInstance("SHA-256")
                                val digest = md.digest(bytes)
                                val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

                                val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.default_web_client_id))
                                    .setAutoSelectEnabled(false)
                                    .setNonce(hashedNonce)
                                    .build()

                                val request: GetCredentialRequest = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()

                                val result = credentialManager.getCredential(
                                    context = context,
                                    request = request
                                )

                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, rawNonce)
                                
                                auth.signInWithCredential(firebaseCredential)
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            // Google accounts are usually pre-verified
                                            onLoginSuccess()
                                        } else {
                                            errorMessage = task.exception?.localizedMessage
                                        }
                                    }
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "Sign-In failed: ${e.localizedMessage}"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_google_logo),
                            contentDescription = "Google Logo",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign in with Google", color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (mode == AuthMode.LOGIN) "Don't have an account? Sign Up" else "Already have an account? Login",
                    color = FrostBlue,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { 
                        mode = if (mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN 
                        errorMessage = null
                        infoMessage = null
                    }
                )
            }
        }
    }
}

@Composable
fun LoginForm(
    onLoginClick: (String, String) -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FrostTextField(
            value = email,
            onValueChange = { email = it },
            label = "EMAIL",
            icon = Icons.Default.Person
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        FrostTextField(
            value = password,
            onValueChange = { password = it },
            label = "PASSWORD",
            icon = Icons.Default.Lock,
            isPassword = true
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "Forget the password",
                color = FrostBlue,
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable { onForgotPasswordClick() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        FrostButton(
            text = "LOGIN",
            onClick = { onLoginClick(email, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        )
    }
}

@Composable
fun ForgotPasswordForm(
    onResetClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Please enter your email to receive a password reset link.",
            color = IceWhite.copy(alpha = 0.7f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        FrostTextField(
            value = email,
            onValueChange = { email = it },
            label = "EMAIL",
            icon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(32.dp))

        FrostButton(
            text = "SEND RESET LINK",
            onClick = { onResetClick(email) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Back to Login",
            color = FrostBlue,
            fontSize = 14.sp,
            modifier = Modifier.clickable { onBackClick() }
        )
    }
}

@Composable
fun RegisterForm(onRegisterClick: (String, String, String) -> Unit) {
    var nickname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun validatePassword(pass: String): Boolean {
        if (pass.length <= 8) return false
        if (!pass.any { it.isUpperCase() }) return false
        if (!pass.any { it.isDigit() }) return false
        return true
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FrostTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = "NICKNAME",
            icon = Icons.Default.Person
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        FrostTextField(
            value = email,
            onValueChange = { email = it },
            label = "EMAIL",
            icon = Icons.Default.Email
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        FrostTextField(
            value = password,
            onValueChange = { password = it },
            label = "PASSWORD",
            icon = Icons.Default.Lock,
            isPassword = true
        )

        if (errorText != null) {
            Text(
                text = errorText!!,
                color = Color.Red.copy(alpha = 0.8f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        FrostButton(
            text = "REGISTER",
            onClick = {
                if (nickname.isBlank()) {
                    errorText = "Nickname cannot be empty"
                } else if (validatePassword(password)) {
                    onRegisterClick(nickname, email, password)
                } else {
                    errorText = "Password must be > 8 digits, have 1 uppercase and 1 number"
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        )
    }
}

@Composable
fun FrostTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(label, color = IceWhite.copy(alpha = 0.5f), fontSize = 12.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = FrostBlue) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = when {
            isPassword -> KeyboardOptions(keyboardType = KeyboardType.Password)
            label.contains("EMAIL", ignoreCase = true) -> KeyboardOptions(keyboardType = KeyboardType.Email)
            else -> KeyboardOptions.Default
        },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CrystalCyan,
            unfocusedBorderColor = FrostBlue.copy(alpha = 0.5f),
            disabledBorderColor = FrostBlue.copy(alpha = 0.3f),
            cursorColor = CrystalCyan,
            focusedTextColor = IceWhite,
            unfocusedTextColor = IceWhite,
            disabledTextColor = IceWhite
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}
