package com.example.campuspass.ui.register

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.data.Role
import com.example.campuspass.ui.login.AuthColors
import com.example.campuspass.ui.login.AuthErrorText
import com.example.campuspass.ui.login.AuthLayout
import com.example.campuspass.ui.login.AuthPrimaryButton
import com.example.campuspass.ui.login.AuthTextField

@Composable
fun RegisterScreen(
    onRegistered: (Role) -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.registeredRole) {
        state.registeredRole?.let { role ->
            onRegistered(role)
            viewModel.onNavigated()
        }
    }

    RegisterContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRoleChange = viewModel::onRoleChange,
        onRegister = viewModel::register,
        onBackToLogin = onBackToLogin,
    )
}

@Composable
fun RegisterContent(
    state: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRoleChange: (Role) -> Unit,
    onRegister: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onRegister()
    }
    val enabled = !state.isLoading
    val error = state.error

    AuthLayout(heading = stringResource(R.string.register_heading), showTagline = false) {
        AuthTextField(
            value = state.name,
            onValueChange = onNameChange,
            placeholder = stringResource(R.string.register_name),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
        )
        AuthTextField(
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = stringResource(R.string.login_email),
            enabled = enabled,
            isError = error == RegisterError.InvalidEmail || error == RegisterError.EmailTaken,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        AuthTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = stringResource(R.string.register_password_hint, MIN_PASSWORD_LENGTH),
            enabled = enabled,
            isPassword = true,
            isError = error == RegisterError.ShortPassword,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        )
        AuthTextField(
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = stringResource(R.string.register_confirm_password),
            enabled = enabled,
            isPassword = true,
            isError = error == RegisterError.PasswordMismatch,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )

        Text(
            text = stringResource(R.string.register_role_label),
            color = AuthColors.Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
        val roles = listOf(
            Role.Student to stringResource(R.string.register_role_student),
            Role.Organiser to stringResource(R.string.register_role_organiser),
        )
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            roles.forEachIndexed { index, (role, label) ->
                SegmentedButton(
                    selected = state.role == role,
                    onClick = { onRoleChange(role) },
                    enabled = enabled,
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = roles.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = AuthColors.Blue,
                        activeContentColor = Color.White,
                        activeBorderColor = AuthColors.Blue,
                        inactiveContainerColor = Color.White,
                        inactiveContentColor = AuthColors.Ink,
                        inactiveBorderColor = AuthColors.FieldBorder,
                    ),
                ) {
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        error?.let { AuthErrorText(stringResource(it.messageRes)) }

        AuthPrimaryButton(
            text = stringResource(R.string.register_button),
            isLoading = state.isLoading,
            onClick = submit,
        )

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.register_have_account),
                color = AuthColors.Ink.copy(alpha = 0.7f),
                fontSize = 15.sp,
            )
            TextButton(onClick = onBackToLogin, enabled = enabled) {
                Text(
                    text = stringResource(R.string.login_heading),
                    color = AuthColors.Blue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RegisterPreview() {
    RegisterContent(
        state = RegisterUiState(name = "Amina Juma", role = Role.Organiser, error = RegisterError.EmailTaken),
        onNameChange = {}, onEmailChange = {}, onPasswordChange = {}, onConfirmPasswordChange = {},
        onRoleChange = {}, onRegister = {}, onBackToLogin = {},
    )
}
