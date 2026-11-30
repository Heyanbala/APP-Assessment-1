package com.example.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.UserDao

enum class AdminRole(val display: String, val databaseValue: String) {
    ADMIN("Admin", "Admin"),
    COORDINATOR("Coordinator", "Coordinator"),
    SUPPORT_WORKER("Support Worker", "Worker"),
    REVIEWER("Reviewer", "Reviewer"),
    CARER("Carer", "Carer"),
    RESIDENT("Resident", "Resident");

    companion object {
        fun fromDatabaseValue(value: String): AdminRole {
            return entries.firstOrNull {
                it.databaseValue.equals(value, ignoreCase = true) ||
                    it.display.equals(value, ignoreCase = true) ||
                    it.name.equals(value, ignoreCase = true)
            } ?: RESIDENT
        }
    }
}

data class StaffUser(
    val id: Int,
    val fullName: String,
    val email: String,
    val password: String,
    val role: AdminRole,
    val active: Boolean
)

@Composable
fun AdminUsersScreen(
    currentUserId: Int,
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val userDao = remember {
        UserDao(WelfareDatabaseHelper(context))
    }
    val users = remember {
        mutableStateListOf<StaffUser>()
    }

    fun reloadUsers() {
        users.clear()
        users.addAll(userDao.getStaffUsers())
    }

    if (users.isEmpty()) {
        reloadUsers()
    }

    var showDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<StaffUser?>(null) }
    var disableCandidate by remember { mutableStateOf<StaffUser?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingUser = null
                    showDialog = true
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New staff"
                    )
                },
                text = {
                    Text(stringResource(R.string.new_staff))
                }
            )
        },
        bottomBar = {
            AdminUsersBottomNavBar(
                onDashboardClick = onDashboardClick,
                onUsersClick = { },
                onCategoriesClick = onCategoriesClick,
                onAnalyticsClick = onAnalyticsClick,
                onSettingsClick = onSettingsClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            TextButton(
                onClick = onBackClick
            ) {
                Text(stringResource(R.string.back))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.user_management),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.user_management_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            users.forEach { user ->
                StaffUserCard(
                    user = user,
                    currentUserId = currentUserId,
                    onEditClick = {
                        editingUser = user
                        showDialog = true
                    },
                    onToggleActiveClick = {
                        if (!user.active) {
                            userDao.setStaffUserActive(user.id, true)
                            reloadUsers()
                        } else if (user.id != currentUserId && user.role != AdminRole.ADMIN) {
                            disableCandidate = user
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showDialog) {
        StaffUserDialog(
            initialUser = editingUser,
            onDismiss = {
                showDialog = false
                editingUser = null
            },
            onSave = { savedUser ->
                if (editingUser == null) {
                    userDao.insertStaffUser(savedUser)
                } else {
                    userDao.updateStaffUser(savedUser)
                }

                reloadUsers()

                showDialog = false
                editingUser = null
            }
        )
    }

    disableCandidate?.let { user ->
        AlertDialog(
            onDismissRequest = {
                disableCandidate = null
            },
            title = {
                Text(stringResource(R.string.disable_account_title))
            },
            text = {
                Text(stringResource(R.string.disable_account_body))
            },
            confirmButton = {
                Button(
                    onClick = {
                        userDao.setStaffUserActive(user.id, false)
                        reloadUsers()
                        disableCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.disable))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        disableCandidate = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun StaffUserCard(
    user: StaffUser,
    currentUserId: Int,
    onEditClick: () -> Unit,
    onToggleActiveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Staff user",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(13.dp)
                    )
                }

                Spacer(modifier = Modifier.size(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = user.role.display,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (user.active) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    Text(
                        text = if (user.active) stringResource(R.string.active) else stringResource(R.string.disabled),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (user.active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.edit))
                }

                Button(
                    onClick = onToggleActiveClick,
                    enabled = user.id != currentUserId && user.role != AdminRole.ADMIN,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.active) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (user.active) stringResource(R.string.disable) else stringResource(R.string.enable),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StaffUserDialog(
    initialUser: StaffUser?,
    onDismiss: () -> Unit,
    onSave: (StaffUser) -> Unit
) {
    var fullName by remember { mutableStateOf(initialUser?.fullName ?: "") }
    var email by remember { mutableStateOf(initialUser?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(initialUser?.role ?: AdminRole.SUPPORT_WORKER) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialUser == null) "Add staff member" else "Edit staff member",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (initialUser == null) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = "Role",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminRole.entries.forEach { item ->
                        FilterChip(
                            selected = role == item,
                            onClick = { role = item },
                            label = { Text(item.display) }
                        )
                    }
                }

                if (error.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    error = when {
                        fullName.isBlank() -> "Full name is required"
                        email.isBlank() -> "Email is required"
                        initialUser == null && password.length < 6 -> "Password must be at least 6 characters"
                        else -> ""
                    }

                    if (error.isBlank()) {
                        onSave(
                            StaffUser(
                                id = initialUser?.id ?: 0,
                                fullName = fullName,
                                email = email,
                                password = if (initialUser == null) password else initialUser.password,
                                role = role,
                                active = initialUser?.active ?: true
                            )
                        )
                    }
                }
            ) {
                Text(
                    text = if (initialUser == null) "Create" else "Save"
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AdminUsersBottomNavBar(
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onDashboardClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Dashboard"
                )
            },
            label = { Text(stringResource(R.string.dashboard)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = onUsersClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Users"
                )
            },
            label = { Text(stringResource(R.string.users)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onCategoriesClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Categories"
                )
            },
            label = { Text(stringResource(R.string.categories)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onAnalyticsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Audit"
                )
            },
            label = { Text(stringResource(R.string.audit)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onSettingsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
