package com.example.example.ui.setting

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.R
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onSignOutClick: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit,
    onHomeClick: () -> Unit = {},
    onNewRequestClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    isAdmin: Boolean = false,
    isCoordinator: Boolean = false,
    isWorker: Boolean = false,
    isReviewer: Boolean = false,
    onAdminDashboardClick: () -> Unit = {},
    onAdminUsersClick: () -> Unit = {},
    onAdminCategoriesClick: () -> Unit = {},
    onAdminAuditClick: () -> Unit = {},
    onCoordinatorDashboardClick: () -> Unit = {},
    onCoordinatorResidentsClick: () -> Unit = {},
    onWorkerVisitsClick: () -> Unit = {},
    onWorkerHistoryClick: () -> Unit = {},
    onReviewerDashboardClick: () -> Unit = {},
    onReviewerHistoryClick: () -> Unit = {}
) {
    val context = LocalContext.current

    fun openLanguageSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        context.startActivity(intent)
    }

    Scaffold(
        bottomBar = {
            if (isAdmin) {
                AdminSettingsBottomNavBar(
                    onDashboardClick = onAdminDashboardClick,
                    onUsersClick = onAdminUsersClick,
                    onCategoriesClick = onAdminCategoriesClick,
                    onAuditClick = onAdminAuditClick
                )
            } else if (isCoordinator) {
                CoordinatorSettingsBottomNavBar(
                    onDashboardClick = onCoordinatorDashboardClick,
                    onResidentsClick = onCoordinatorResidentsClick
                )
            } else if (isWorker) {
                WorkerSettingsBottomNavBar(
                    onVisitsClick = onWorkerVisitsClick,
                    onHistoryClick = onWorkerHistoryClick
                )
            } else if (isReviewer) {
                ReviewerSettingsBottomNavBar(
                    onDashboardClick = onReviewerDashboardClick,
                    onHistoryClick = onReviewerHistoryClick
                )
            } else {
                SettingsBottomNavBar(
                    onHomeClick = onHomeClick,
                    onNewRequestClick = onNewRequestClick,
                    onGamesClick = onGamesClick,
                    onProfileClick = onProfileClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            SettingsTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SettingsRowWithStateButton(
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.dark_theme),
                        subtitle = stringResource(R.string.switch_light_dark),
                        isOn = isDarkTheme,
                        onClick = {
                            onThemeChange()
                        }
                    )

                    SettingsRow(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.language),
                        subtitle = stringResource(R.string.choose_language),
                        endText = stringResource(R.string.open_language_settings),
                        onClick = {
                            openLanguageSettings()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                )
            ) {
                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = stringResource(R.string.sign_out),
                    subtitle = stringResource(R.string.sign_out),
                    titleColor = Color(0xFFD32F2F),
                    iconTint = Color(0xFFD32F2F),
                    onClick = onSignOutClick
                )
            }
        }
    }
}

@Composable
private fun SettingsTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    endText: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.padding(13.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (endText != null) {
                Text(
                    text = endText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SettingsRowWithStateButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isOn: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(13.dp)
            )
        }

        Spacer(modifier = Modifier.size(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (isOn) stringResource(R.string.on) else stringResource(R.string.off),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SettingsBottomNavBar(
    onHomeClick: () -> Unit,
    onNewRequestClick: () -> Unit,
    onGamesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onHomeClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                contentDescription = stringResource(R.string.home)
                )
            },
            label = { Text(stringResource(R.string.home)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onGamesClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = stringResource(R.string.games)
                )
            },
            label = { Text(stringResource(R.string.games)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onNewRequestClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.request)
                )
            },
            label = { Text(stringResource(R.string.request)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onProfileClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.profile)
                )
            },
            label = { Text(stringResource(R.string.profile)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            },
            label = { Text("Settings") }
        )
    }
}

@Composable
private fun AdminSettingsBottomNavBar(
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAuditClick: () -> Unit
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
                    contentDescription = stringResource(R.string.dashboard)
                )
            },
            label = { Text(stringResource(R.string.dashboard)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onUsersClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.users)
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
                    contentDescription = stringResource(R.string.categories)
                )
            },
            label = { Text(stringResource(R.string.categories)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onAuditClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = stringResource(R.string.audit)
                )
            },
            label = { Text(stringResource(R.string.audit)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}

@Composable
private fun CoordinatorSettingsBottomNavBar(
    onDashboardClick: () -> Unit,
    onResidentsClick: () -> Unit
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
                    contentDescription = stringResource(R.string.dashboard)
                )
            },
            label = { Text(stringResource(R.string.dashboard)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onResidentsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.residents)
                )
            },
            label = { Text(stringResource(R.string.residents)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}

@Composable
private fun WorkerSettingsBottomNavBar(
    onVisitsClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onVisitsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = stringResource(R.string.my_visits)
                )
            },
            label = { Text(stringResource(R.string.my_visits)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onHistoryClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.history)
                )
            },
            label = { Text(stringResource(R.string.history)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}

@Composable
private fun ReviewerSettingsBottomNavBar(
    onDashboardClick: () -> Unit,
    onHistoryClick: () -> Unit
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
                    contentDescription = stringResource(R.string.review_queue)
                )
            },
            label = { Text(stringResource(R.string.review_queue)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onHistoryClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.history)
                )
            },
            label = { Text(stringResource(R.string.history)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
