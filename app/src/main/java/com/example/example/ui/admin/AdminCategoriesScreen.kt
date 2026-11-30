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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.CategoryDao

enum class AdminPriority(val display: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromDatabaseValue(value: String): AdminPriority {
            return entries.firstOrNull {
                it.display.equals(value, ignoreCase = true) ||
                    it.name.equals(value, ignoreCase = true)
            } ?: MEDIUM
        }
    }
}

data class ConcernCategory(
    val id: Int,
    val name: String,
    val defaultDeadlineHours: Int,
    val defaultPriority: AdminPriority,
    val active: Boolean = true
)

@Composable
fun AdminCategoriesScreen(
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val categoryDao = remember {
        CategoryDao(WelfareDatabaseHelper(context))
    }
    val categories = remember {
        mutableStateListOf<ConcernCategory>()
    }

    fun reloadCategories() {
        categories.clear()
        categories.addAll(categoryDao.getConcernCategories())
    }

    if (categories.isEmpty()) {
        reloadCategories()
    }

    var showDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<ConcernCategory?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingCategory = null
                    showDialog = true
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.new_category)
                    )
                },
                text = { Text(stringResource(R.string.new_label)) }
            )
        },
        bottomBar = {
            AdminCategoriesBottomNavBar(
                onDashboardClick = onDashboardClick,
                onUsersClick = onUsersClick,
                onCategoriesClick = { },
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
            TextButton(onClick = onBackClick) {
                Text(stringResource(R.string.back))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.category_management),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.category_management_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            categories.forEach { category ->
                CategoryCard(
                    category = category,
                    onEditClick = {
                        editingCategory = category
                        showDialog = true
                    },
                    onToggleActiveClick = {
                        categoryDao.setConcernCategoryActive(category.id, !category.active)
                        reloadCategories()
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showDialog) {
        CategoryDialog(
            initial = editingCategory,
            onDismiss = {
                showDialog = false
                editingCategory = null
            },
            onSave = { savedCategory ->
                if (editingCategory == null) {
                    categoryDao.insertConcernCategory(savedCategory)
                } else {
                    categoryDao.updateConcernCategory(savedCategory)
                }

                reloadCategories()

                showDialog = false
                editingCategory = null
            }
        )
    }
}

@Composable
private fun CategoryCard(
    category: ConcernCategory,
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
                        imageVector = Icons.Default.Build,
                        contentDescription = stringResource(R.string.category),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(13.dp)
                    )
                }

                Spacer(modifier = Modifier.size(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.default_deadline, category.defaultDeadlineHours),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = stringResource(R.string.priority_value, category.defaultPriority.display),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (category.active) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    Text(
                        text = if (category.active) stringResource(R.string.active) else stringResource(R.string.disabled),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (category.active) {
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
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (category.active) stringResource(R.string.disable) else stringResource(R.string.enable),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryDialog(
    initial: ConcernCategory?,
    onDismiss: () -> Unit,
    onSave: (ConcernCategory) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var hours by remember { mutableStateOf((initial?.defaultDeadlineHours ?: 24).toString()) }
    var priority by remember { mutableStateOf(initial?.defaultPriority ?: AdminPriority.MEDIUM) }
    var error by remember { mutableStateOf("") }
    val categoryNameRequired = stringResource(R.string.category_name_required)
    val deadlineNumberRequired = stringResource(R.string.deadline_number_required)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) stringResource(R.string.new_category) else stringResource(R.string.edit_category),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.category_name)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.default_deadline_hours)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.default_priority),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminPriority.entries.forEach { item ->
                        FilterChip(
                            selected = priority == item,
                            onClick = { priority = item },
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
                        name.isBlank() -> categoryNameRequired
                        hours.toIntOrNull() == null -> deadlineNumberRequired
                        else -> ""
                    }

                    if (error.isBlank()) {
                        onSave(
                            ConcernCategory(
                                id = initial?.id ?: 0,
                                name = name,
                                defaultDeadlineHours = hours.toIntOrNull() ?: 24,
                                defaultPriority = priority,
                                active = initial?.active ?: true
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun AdminCategoriesBottomNavBar(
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
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.dashboard)) },
            label = { Text(stringResource(R.string.dashboard)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onUsersClick,
            icon = { Icon(Icons.Default.Person, contentDescription = stringResource(R.string.users)) },
            label = { Text(stringResource(R.string.users)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = onCategoriesClick,
            icon = { Icon(Icons.Default.Build, contentDescription = stringResource(R.string.categories)) },
            label = { Text(stringResource(R.string.categories)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onAnalyticsClick,
            icon = { Icon(Icons.Default.Info, contentDescription = stringResource(R.string.audit)) },
            label = { Text(stringResource(R.string.audit)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onSettingsClick,
            icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings)) },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
