package com.example.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.example.R

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedAuthScreen(
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit,
    onLoginClick: (String, String) -> AuthResult,
    onRegisterClick: (LocalAuthUser) -> AuthResult
) {
    var registerMode by remember { mutableStateOf(false) }

    val topWeight by animateFloatAsState(
        targetValue = if (registerMode) 0.70f else 0.30f,
        animationSpec = tween(durationMillis = 900),
        label = "topBoxWeight"
    )

    val bottomWeight by animateFloatAsState(
        targetValue = if (registerMode) 0.30f else 0.70f,
        animationSpec = tween(durationMillis = 900),
        label = "bottomWeight"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (registerMode) 40.dp else 30.dp,
        animationSpec = tween(durationMillis = 900),
        label = "cornerRadius"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ONLY VISIBLE BOX: REGISTER BOX
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(topWeight)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(
                            bottomStart = cornerRadius,
                            bottomEnd = cornerRadius
                        ),
                        clip = false
                    )
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(
                            bottomStart = cornerRadius,
                            bottomEnd = cornerRadius
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = registerMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith
                                fadeOut(animationSpec = tween(400))
                    },
                    label = "topContentAnimation"
                ) { isRegisterMode ->
                    if (isRegisterMode) {
                        RegisterForm(
                            onCreateAccountClick = onRegisterClick
                        )
                    } else {
                        RegisterInviteBox(
                            onRegisterClick = {
                                registerMode = true
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(bottomWeight)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = registerMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith
                                fadeOut(animationSpec = tween(400))
                    },
                    label = "bottomContentAnimation"
                ) { isRegisterMode ->
                    if (isRegisterMode) {
                        AlreadyHaveAccountBox(
                            onSignInClick = {
                                registerMode = false
                            }
                        )
                    } else {
                        LoginForm(
                            onLoginClick = onLoginClick
                        )
                    }
                }
            }
        }

        ElevatedButton(
            onClick = onThemeChange,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            elevation = ButtonDefaults.elevatedButtonElevation(
                defaultElevation = 5.dp,
                pressedElevation = 2.dp
            )
        ) {
            Text(
                text = if (isDarkTheme) stringResource(R.string.light) else stringResource(R.string.dark),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

//==================================================================================================
@Composable
fun RegisterInviteBox(
    onRegisterClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.new_account),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.create_your_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        AppButton(
            text = stringResource(R.string.register),
            onClick = onRegisterClick
        )
    }
}


//==================================================================================================
@Composable
fun LoginForm(
    onLoginClick: (String, String) -> AuthResult
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var disabledAccountDialog by remember { mutableStateOf(false) }
    val disabledAccountMessage = stringResource(R.string.account_disabled)
    val pleaseEnterEmailPasswordMessage = stringResource(R.string.please_enter_email_password)
    val loginSuccessfulMessage = stringResource(R.string.login_successful)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.sign_in),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.email),
            icon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = stringResource(R.string.email)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.password),
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = stringResource(R.string.password)
                )
            },
            isPassword = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        AppButton(
            text = stringResource(R.string.log_in),
            onClick = {
                message = if (email.isBlank() || password.isBlank()) {
                    pleaseEnterEmailPasswordMessage
                } else {
                    when (val result = onLoginClick(email, password)) {
                        is AuthResult.Success -> loginSuccessfulMessage
                        is AuthResult.Error -> {
                            if (result.message == disabledAccountMessage) {
                                disabledAccountDialog = true
                            }
                            result.message
                        }
                    }
                }
            }
        )

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (disabledAccountDialog) {
            AlertDialog(
                onDismissRequest = {
                    disabledAccountDialog = false
                },
                title = {
                    Text(stringResource(R.string.account_disabled_title))
                },
                text = {
                    Text(stringResource(R.string.account_disabled))
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            disabledAccountDialog = false
                        }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }
    }
}


//==================================================================================================
// register page
@Composable
fun RegisterForm(
    onCreateAccountClick: (LocalAuthUser) -> AuthResult
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Resident") }
    var message by remember { mutableStateOf("") }
    val publicRoles = listOf("Resident", "Carer")
    val residentLabel = stringResource(R.string.resident)
    val carerLabel = stringResource(R.string.carer)
    val pleaseFillAllFieldsMessage = stringResource(R.string.please_fill_all_fields)
    val publicRegistrationRolesError = stringResource(R.string.public_registration_roles_error)
    val accountCreatedMessage = stringResource(R.string.account_created)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {

        //------------------------------------------------------------------------------------------
        //heading registor page
        Text(
            text = stringResource(R.string.create_account),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        //------------------------------------------------------------------------------------------
        //text field for the name
        AppTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = stringResource(R.string.full_name),
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.full_name)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        //------------------------------------------------------------------------------------------
        //text field for the email
        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.email),
            icon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = stringResource(R.string.email)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        //------------------------------------------------------------------------------------------
        //text field for the password
        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.password),
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = stringResource(R.string.password)
                )
            },
            isPassword = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        //------------------------------------------------------------------------------------------
        Text(
            text = stringResource(R.string.i_am_a),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            publicRoles.forEach { item ->
                FilterChip(
                    selected = role == item,
                    onClick = { role = item },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    label = {
                        Text(
                            text = if (item == "Resident") residentLabel else carerLabel,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        AppButton(
            text = stringResource(R.string.create_account),
            onClick = {
                message = if (
                    fullName.isBlank() ||
                    email.isBlank() ||
                    password.isBlank()
                ) {
                    pleaseFillAllFieldsMessage
                } else if (role !in publicRoles) {
                    publicRegistrationRolesError
                } else {
                    val user = LocalAuthUser(
                        fullName = fullName,
                        email = email,
                        password = password,
                        role = role
                    )

                    when (val result = onCreateAccountClick(user)) {
                        is AuthResult.Success -> accountCreatedMessage
                        is AuthResult.Error -> result.message
                    }
                }
            }
        )

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}


//==================================================================================================
// the small screen that help to return to the login page from register page.
@Composable
fun AlreadyHaveAccountBox(
    onSignInClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.already_have_account),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.go_back_to_sign_in),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        AppButton(
            text = stringResource(R.string.sign_in),
            onClick = onSignInClick
        )
    }
}


//==================================================================================================
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}


//==================================================================================================
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: @Composable () -> Unit,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = icon,
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}
