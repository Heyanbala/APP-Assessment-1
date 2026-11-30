package com.example.example.ui.admin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.AdminDao
import com.example.example.data.model.AdminDashboardStats
import com.example.example.data.model.CategoryRequestCount

@Composable
fun AdminHomeScreen(
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAuditClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val adminDao = remember {
        AdminDao(WelfareDatabaseHelper(context))
    }
    val stats = remember {
        adminDao.getAdminDashboardStats()
    }

    Scaffold(
        bottomBar = {
            AdminBottomNavBar(
                onDashboardClick = { },
                onUsersClick = onUsersClick,
                onCategoriesClick = onCategoriesClick,
                onAuditClick = onAuditClick,
                onSettingsClick = onSettingsClick
            )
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
            AdminTopHeader()

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.basic_analytics),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.analytics_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminMetricCard(
                    title = stringResource(R.string.active_users),
                    value = stats.activeUsers.toString(),
                    subtitle = stringResource(R.string.enabled_accounts),
                    modifier = Modifier.weight(1f)
                )

                AdminMetricCard(
                    title = stringResource(R.string.escalations),
                    value = stats.escalations.toString(),
                    subtitle = stringResource(R.string.total_cases),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminMetricCard(
                    title = stringResource(R.string.completed),
                    value = stats.completedRequests.toString(),
                    subtitle = "Resolved requests",
                    modifier = Modifier.weight(1f)
                )

                AdminMetricCard(
                    title = stringResource(R.string.total_requests),
                    value = stats.totalRequests.toString(),
                    subtitle = stringResource(R.string.active_categories_count, stats.activeCategories),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            RequestsByCategoryCard(
                counts = stats.requestsByCategory
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AdminTopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.size(16.dp))

        Text(
            text = stringResource(R.string.admin_dashboard),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RequestsByCategoryCard(
    counts: List<CategoryRequestCount>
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
            Text(
                text = "Requests per Category",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (counts.isEmpty()) {
                CategoryAnalyticsRow(
                    category = "No requests yet",
                    count = "0"
                )
            } else {
                counts.forEach { item ->
                    CategoryAnalyticsRow(
                        category = item.category,
                        count = item.count.toString()
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryAnalyticsRow(
    category: String,
    count: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = count,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun AdminBottomNavBar(
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAuditClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = true,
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
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.audit)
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
                    contentDescription = stringResource(R.string.settings)
                )
            },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
