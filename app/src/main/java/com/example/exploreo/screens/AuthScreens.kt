package com.example.exploreo.screens

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exploreo.R
import com.example.exploreo.auth.AuthEffect
import com.example.exploreo.auth.AuthViewModel
import com.example.exploreo.auth.FacebookCallbackRegistry
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val activity = context as? Activity

    val serverClientId = context.getString(R.string.default_web_client_id)
    val hasGoogleClientConfigured = !serverClientId.startsWith("ADD_")

    val googleClient = remember(serverClientId) {
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(serverClientId)
                .build()
        )
    }

    LaunchedEffect(googleClient) { googleClient.signOut() }

    val facebookAppId = context.getString(R.string.facebook_app_id)
    val hasFacebookConfigured = !facebookAppId.startsWith("ADD_")

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            viewModel.signInWithGoogle(account.idToken)
        } catch (error: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    error.localizedMessage ?: context.getString(R.string.auth_error_google)
                )
            }
        }
    }

    val callbackManager = remember { CallbackManager.Factory.create() }

    if (hasFacebookConfigured) {
        DisposableEffect(callbackManager) {
            FacebookCallbackRegistry.callbackManager = callbackManager
            val loginManager = LoginManager.getInstance()
            val callback = object : FacebookCallback<LoginResult> {
                override fun onCancel() {
                    scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.auth_error_facebook)) }
                }

                override fun onError(error: FacebookException) {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            error.localizedMessage ?: context.getString(R.string.auth_error_facebook)
                        )
                    }
                }

                override fun onSuccess(result: LoginResult) {
                    viewModel.signInWithFacebook(result.accessToken?.token)
                }
            }
            loginManager.registerCallback(callbackManager, callback)
            onDispose {
                FacebookCallbackRegistry.callbackManager = null
            }
        }
    } else {
        DisposableEffect(Unit) {
            FacebookCallbackRegistry.callbackManager = null
            onDispose { FacebookCallbackRegistry.callbackManager = null }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AuthEffect.LoginSuccess -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.auth_success_logged_in))
                    onLoginSuccess()
                }

                is AuthEffect.Error -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(resolveAuthError(context, effect.message))
                    }
                }

                else -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(id = R.string.auth_brand_name),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(id = R.string.auth_login_welcome),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(id = R.string.auth_login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AuthTextField(
                    value = loginState.email,
                    onValueChange = viewModel::onLoginEmailChanged,
                    label = stringResource(id = R.string.auth_email_label),
                )
                PasswordTextField(
                    value = loginState.password,
                    label = stringResource(id = R.string.auth_password_label),
                    isVisible = loginState.isPasswordVisible,
                    onValueChange = viewModel::onLoginPasswordChanged,
                    onToggleVisibility = viewModel::toggleLoginPasswordVisibility
                )
                val inlineError = loginState.error?.let { resolveAuthError(context, it) }
                if (!inlineError.isNullOrBlank()) {
                    Text(
                        text = inlineError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = { viewModel.login() },
                    enabled = !loginState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    if (loginState.isLoading) {
                        androidx.compose.material3.CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(text = stringResource(id = R.string.auth_login_button))
                    }
                }
                TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(text = stringResource(id = R.string.auth_register_cta))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Divider(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(id = R.string.auth_or_continue_with),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Divider(modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SocialLoginButton(
                        label = stringResource(id = R.string.auth_continue_with_google),
                        iconRes = R.drawable.google_icon,
                        contentDescription = stringResource(id = R.string.content_desc_google_logo),
                        loading = loginState.isGoogleLoading,
                        onClick = {
                            if (!hasGoogleClientConfigured) {
                                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.auth_setup_google_missing)) }
                                return@SocialLoginButton
                            }
                            if (loginState.isGoogleLoading) return@SocialLoginButton
                            googleLauncher.launch(googleClient.signInIntent)
                        }
                    )
                    SocialLoginButton(
                        label = stringResource(id = R.string.auth_continue_with_facebook),
                        iconRes = R.drawable.facebook_icon,
                        contentDescription = stringResource(id = R.string.content_desc_facebook_logo),
                        loading = loginState.isFacebookLoading,
                        onClick = {
                            if (!hasFacebookConfigured) {
                                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.auth_setup_facebook_missing)) }
                                return@SocialLoginButton
                            }
                            if (loginState.isFacebookLoading) return@SocialLoginButton
                            activity?.let { LoginManager.getInstance().logInWithReadPermissions(it, listOf("email", "public_profile")) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val registerState by viewModel.registerState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AuthEffect.RegisterSuccess -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.auth_success_registered))
                    onRegistered()
                }

                is AuthEffect.Error -> scope.launch {
                    snackbarHostState.showSnackbar(resolveAuthError(context, effect.message))
                }

                else -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(id = R.string.auth_register_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(id = R.string.auth_register_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AuthTextField(
                    value = registerState.name,
                    onValueChange = viewModel::onRegisterNameChanged,
                    label = stringResource(id = R.string.auth_name_label),
                )
                AuthTextField(
                    value = registerState.email,
                    onValueChange = viewModel::onRegisterEmailChanged,
                    label = stringResource(id = R.string.auth_email_label),
                )
                PasswordTextField(
                    value = registerState.password,
                    label = stringResource(id = R.string.auth_password_label),
                    isVisible = registerState.isPasswordVisible,
                    onValueChange = viewModel::onRegisterPasswordChanged,
                    onToggleVisibility = viewModel::toggleRegisterPasswordVisibility
                )
                PasswordTextField(
                    value = registerState.confirmPassword,
                    label = stringResource(id = R.string.auth_confirm_password_label),
                    isVisible = registerState.isConfirmPasswordVisible,
                    onValueChange = viewModel::onRegisterConfirmPasswordChanged,
                    onToggleVisibility = viewModel::toggleRegisterConfirmVisibility
                )
                val inlineError = registerState.error?.let { resolveAuthError(context, it) }
                if (!inlineError.isNullOrBlank()) {
                    Text(
                        text = inlineError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = { viewModel.register() },
                    enabled = !registerState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    if (registerState.isLoading) {
                        androidx.compose.material3.CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(text = stringResource(id = R.string.auth_register_button))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.auth_have_account),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = " ${stringResource(id = R.string.auth_login_here)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onBack)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = keyboardOptions ?: androidx.compose.foundation.text.KeyboardOptions.Default,
        colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordTextField(
    value: String,
    label: String,
    isVisible: Boolean,
    onValueChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
) {
    val context = LocalContext.current
    val toggleLabel = if (isVisible) {
        stringResource(id = R.string.auth_hide)
    } else {
        stringResource(id = R.string.auth_show)
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = onToggleVisibility) {
                Text(toggleLabel)
            }
        },
        colors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowScope.SocialLoginButton(
    label: String,
    iconRes: Int,
    contentDescription: String,
    loading: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val container = if (pressed) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface.copy(
        alpha = 0.6f
    )
    Button(
        onClick = onClick,
        enabled = !loading,
        modifier = Modifier
            .weight(1f),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        interactionSource = interaction
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (loading) {
                Spacer(modifier = Modifier.size(8.dp))
                androidx.compose.material3.CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun resolveAuthError(context: Context, code: String?): String {
    if (code.isNullOrBlank()) return context.getString(R.string.auth_error_unknown)
    return when (code) {
        "invalid_email" -> context.getString(R.string.auth_error_invalid_email)
        "weak_password" -> context.getString(R.string.auth_error_weak_password)
        "password_mismatch" -> context.getString(R.string.auth_error_password_mismatch)
        "name_required" -> context.getString(R.string.auth_error_name_required)
        "google_sign_in_failed" -> context.getString(R.string.auth_error_google)
        "facebook_sign_in_failed" -> context.getString(R.string.auth_error_facebook)
        else -> code
    }
}

