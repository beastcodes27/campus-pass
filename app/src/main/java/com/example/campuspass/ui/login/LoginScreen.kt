package com.example.campuspass.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.data.Role

private val Blue = Color(0xFF2340C8)
private val Ink = Color(0xFF131A33)
private val FieldBorder = Color(0xFFD5D9E6)
private val ErrorRed = Color(0xFFC62828)

/** Stateful entry point: wires the ViewModel to the stateless [LoginContent]. */
@Composable
fun LoginScreen(
    onLoggedIn: (Role) -> Unit,
    onCreateAccount: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // One-shot navigation once the session is saved.
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role ->
            onLoggedIn(role)
            viewModel.onNavigated()
        }
    }

    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onCreateAccount = onCreateAccount,
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Blue)
    ) {
        // Blue header
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 32.dp)
        ) {
            TicketLogo()
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.login_brand),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_tagline),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
        }

        // White panel
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.login_heading),
                color = Ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )

            LoginField(
                value = state.email,
                onValueChange = onEmailChange,
                placeholder = stringResource(R.string.login_email),
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )

            LoginField(
                value = state.password,
                onValueChange = onPasswordChange,
                placeholder = stringResource(R.string.login_password),
                enabled = !state.isLoading,
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    onLogin()
                }),
            )

            state.error?.let { error ->
                Text(
                    text = stringResource(error.messageRes),
                    color = ErrorRed,
                    fontSize = 14.sp,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            val loggingIn = stringResource(R.string.login_logging_in)
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onLogin()
                },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue,
                    contentColor = Color.White,
                    disabledContainerColor = Blue.copy(alpha = 0.5f),
                    disabledContentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .size(22.dp)
                            .semantics { contentDescription = loggingIn },
                    )
                } else {
                    Text(
                        text = stringResource(R.string.login_button),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            TextButton(
                onClick = onCreateAccount,
                enabled = !state.isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = stringResource(R.string.login_create_account),
                    color = Blue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        enabled = enabled,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            disabledTextColor = Ink.copy(alpha = 0.6f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = Blue,
            unfocusedBorderColor = FieldBorder,
            disabledBorderColor = FieldBorder,
            cursorColor = Blue,
            focusedPlaceholderColor = Ink.copy(alpha = 0.45f),
            unfocusedPlaceholderColor = Ink.copy(alpha = 0.45f),
            disabledPlaceholderColor = Ink.copy(alpha = 0.3f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoginPreview() {
    LoginContent(
        state = LoginUiState(),
        onEmailChange = {}, onPasswordChange = {}, onLogin = {}, onCreateAccount = {},
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoginLoadingErrorPreview() {
    LoginContent(
        state = LoginUiState(
            email = "amina@campus.ac",
            password = "secret",
            isLoading = true,
            error = LoginError.WrongCredentials,
        ),
        onEmailChange = {}, onPasswordChange = {}, onLogin = {}, onCreateAccount = {},
    )
}
