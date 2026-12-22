package com.example.campuspass.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campuspass.R
import com.example.campuspass.ui.common.StatusBarIcons

/** Shared look for the Log in and Create account screens. */
object AuthColors {
    val Blue = Color(0xFF2340C8)
    val Yellow = Color(0xFFFFD23F)
    val Ink = Color(0xFF131A33)
    val FieldBorder = Color(0xFFD5D9E6)
    val ErrorRed = Color(0xFFC62828)
}

/** Blue header with the ticket logo and title, over a white panel with 28dp top corners. */
@Composable
fun AuthLayout(
    heading: String,
    showTagline: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    StatusBarIcons(darkIcons = false)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthColors.Blue)
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(
                    start = 24.dp, end = 24.dp,
                    top = if (showTagline) 40.dp else 24.dp,
                    bottom = if (showTagline) 32.dp else 24.dp,
                )
        ) {
            TicketLogo()
            Spacer(Modifier.height(if (showTagline) 20.dp else 12.dp))
            Text(
                text = stringResource(R.string.login_brand),
                color = Color.White,
                fontSize = if (showTagline) 32.sp else 26.sp,
                fontWeight = FontWeight.Bold,
            )
            if (showTagline) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.login_tagline),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                )
            }
        }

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
                text = heading,
                color = AuthColors.Ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

/** 54dp outlined field with 12dp corners. */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isPassword: Boolean = false,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        enabled = enabled,
        isError = isError,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AuthColors.Ink,
            unfocusedTextColor = AuthColors.Ink,
            errorTextColor = AuthColors.Ink,
            disabledTextColor = AuthColors.Ink.copy(alpha = 0.6f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = AuthColors.Blue,
            unfocusedBorderColor = AuthColors.FieldBorder,
            errorBorderColor = AuthColors.ErrorRed,
            disabledBorderColor = AuthColors.FieldBorder,
            cursorColor = AuthColors.Blue,
            errorCursorColor = AuthColors.ErrorRed,
            focusedPlaceholderColor = AuthColors.Ink.copy(alpha = 0.45f),
            unfocusedPlaceholderColor = AuthColors.Ink.copy(alpha = 0.45f),
            errorPlaceholderColor = AuthColors.Ink.copy(alpha = 0.45f),
            disabledPlaceholderColor = AuthColors.Ink.copy(alpha = 0.3f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    )
}

/** 56dp blue button with 14dp corners; shows a spinner and is disabled while loading. */
@Composable
fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    val loadingDescription = stringResource(R.string.auth_loading)
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthColors.Blue,
            contentColor = Color.White,
            disabledContainerColor = AuthColors.Blue.copy(alpha = 0.5f),
            disabledContentColor = Color.White,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .size(22.dp)
                    .semantics { contentDescription = loadingDescription },
            )
        } else {
            Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AuthErrorText(message: String) {
    Text(
        text = message,
        color = AuthColors.ErrorRed,
        fontSize = 14.sp,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
