package com.example.example.ui.resident

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.CategoryDao
import com.example.example.data.dao.RequestDao
import com.example.example.data.model.WelfareRequestRecord

enum class RequestStatus(val display: String) {
    ALL("All"),
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    IN_PROGRESS("In-Progress"),
    COMPLETED("Completed"),
    CLOSED("Closed");

    companion object {
        fun fromDatabaseValue(value: String): RequestStatus {
            if (
                value.equals("Visit Completed", ignoreCase = true) ||
                value.equals("VISIT_COMPLETED", ignoreCase = true) ||
                value.equals("VERIFIED", ignoreCase = true)
            ) {
                return COMPLETED
            }
            if (
                value.equals("Under Review", ignoreCase = true) ||
                value.equals("UNDER_REVIEW", ignoreCase = true) ||
                value.equals("IN_PROGRESS", ignoreCase = true)
            ) {
                return IN_PROGRESS
            }
            if (value.equals("ESCALATED", ignoreCase = true)) {
                return CLOSED
            }

            return entries.firstOrNull {
                it.display.equals(value, ignoreCase = true) ||
                    it.name.equals(value.replace("-", "_"), ignoreCase = true)
            } ?: SUBMITTED
        }
    }
}

private data class RequestCategoryOption(
    val name: String,
    val priority: String,
    val icon: ImageVector
)

private enum class PreferredContact(
    val display: String,
    val icon: ImageVector
) {
    PHONE("Phone", Icons.Default.Phone),
    EMAIL("Email", Icons.Default.Email),
    SMS("SMS", Icons.Default.Email),
    LETTER("Letter", Icons.Default.Email)
}

@Composable
fun NewRequestScreen(
    userId: Int,
    userName: String,
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val context = LocalContext.current
    val databaseHelper = remember {
        WelfareDatabaseHelper(context)
    }
    val categoryDao = remember {
        CategoryDao(databaseHelper)
    }
    val requestDao = remember {
        RequestDao(databaseHelper)
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val categoryOptions = remember {
        val activeCategories = categoryDao.getConcernCategories()
            .filter { it.active }
            .map {
                RequestCategoryOption(
                    name = it.name,
                    priority = it.defaultPriority.display,
                    icon = iconForCategory(it.name)
                )
            }

        activeCategories.ifEmpty {
            listOf(
                RequestCategoryOption(
                    name = "Other",
                    priority = "Medium",
                    icon = Icons.Default.MoreVert
                )
            )
        }
    }

    var selectedCategory by remember { mutableStateOf(categoryOptions.first()) }
    var selectedContact by remember { mutableStateOf(PreferredContact.PHONE) }

    fun saveRequest(status: RequestStatus): Boolean {
        error = when {
            title.isBlank() -> context.getString(R.string.title_required_error)
            status != RequestStatus.DRAFT && description.isBlank() -> context.getString(R.string.description_required_error)
            status != RequestStatus.DRAFT && address.isBlank() -> context.getString(R.string.address_required_error)
            else -> ""
        }

        if (error.isNotBlank()) return false

        return requestDao.insertWelfareRequest(
            WelfareRequestRecord(
                title = title,
                description = description,
                address = address,
                category = selectedCategory.name,
                preferredContact = selectedContact.display,
                notes = notes,
                requesterUserId = userId,
                residentName = userName,
                status = status.display,
                priority = selectedCategory.priority,
                submittedDate = ""
            )
        ).also { saved ->
            if (!saved) {
                error = context.getString(R.string.request_save_error)
            }
        }
    }

    Scaffold(
        topBar = {
            NewRequestTopBar(
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            NewRequestBottomActions(
                onSaveDraftClick = {
                    if (saveRequest(RequestStatus.DRAFT)) {
                        onSaveDraftClick()
                    }
                },
                onSubmitClick = {
                    if (saveRequest(RequestStatus.SUBMITTED)) {
                        onSubmitClick()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(24.dp),
                        clip = false
                    ),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    FormLabel(stringResource(R.string.title_required_label))

                    AppRequestTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = stringResource(R.string.enter_short_title)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    FormLabel(stringResource(R.string.describe_concern_required))

                    AppRequestTextField(
                        value = description,
                        onValueChange = {
                            if (it.length <= 500) description = it
                        },
                        placeholder = stringResource(R.string.describe_concern_placeholder),
                        minHeight = 140.dp,
                        singleLine = false
                    )

                    CharacterCount(
                        current = description.length,
                        max = 500
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    FormLabel(stringResource(R.string.address_required))

                    AppRequestTextField(
                        value = address,
                        onValueChange = { address = it },
                        placeholder = stringResource(R.string.enter_full_address),
                        leadingIcon = Icons.Default.LocationOn
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    FormLabel(stringResource(R.string.concern_category_required))

                    Spacer(modifier = Modifier.height(10.dp))

                    ConcernCategoryScrollableRow(
                        categories = categoryOptions,
                        selectedCategory = selectedCategory,
                        onCategorySelected = {
                            selectedCategory = it
                        }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    FormLabel(stringResource(R.string.preferred_contact_method))

                    Spacer(modifier = Modifier.height(10.dp))

                    PreferredContactScrollableRow(
                        selectedContact = selectedContact,
                        onContactSelected = {
                            selectedContact = it
                        }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    FormLabel(stringResource(R.string.optional_notes))

                    AppRequestTextField(
                        value = notes,
                        onValueChange = {
                            if (it.length <= 300) notes = it
                        },
                        placeholder = stringResource(R.string.optional_notes_placeholder),
                        minHeight = 110.dp,
                        singleLine = false
                    )

                    CharacterCount(
                        current = notes.length,
                        max = 300
                    )
                }
            }

            if (error.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NewRequestTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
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

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = stringResource(R.string.new_request),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun FormLabel(
    text: String
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun AppRequestTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector? = null,
    minHeight: androidx.compose.ui.unit.Dp = 64.dp,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(text = placeholder)
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            null
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        singleLine = singleLine,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun CharacterCount(
    current: Int,
    max: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = "$current/$max",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConcernCategoryScrollableRow(
    categories: List<RequestCategoryOption>,
    selectedCategory: RequestCategoryOption,
    onCategorySelected: (RequestCategoryOption) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onCategorySelected(category)
                },
                leadingIcon = {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.name,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = category.name,
                        fontWeight = if (selectedCategory == category) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == category,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 1.5.dp
                )
            )
        }
    }
}

private fun iconForCategory(categoryName: String): ImageVector {
    return when {
        categoryName.contains("routine", ignoreCase = true) -> Icons.Default.Home
        categoryName.contains("missed", ignoreCase = true) -> Icons.Default.AccountCircle
        categoryName.contains("wellbeing", ignoreCase = true) -> Icons.Default.Info
        categoryName.contains("housing", ignoreCase = true) -> Icons.Default.Home
        categoryName.contains("water", ignoreCase = true) -> Icons.Default.AccountCircle
        categoryName.contains("safety", ignoreCase = true) -> Icons.Default.Lock
        categoryName.contains("light", ignoreCase = true) -> Icons.Default.Build
        categoryName.contains("medication", ignoreCase = true) -> Icons.Default.Build
        else -> Icons.Default.Info
    }
}

@Composable
private fun PreferredContactScrollableRow(
    selectedContact: PreferredContact,
    onContactSelected: (PreferredContact) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PreferredContact.entries.forEach { contact ->
            FilterChip(
                selected = selectedContact == contact,
                onClick = {
                    onContactSelected(contact)
                },
                leadingIcon = {
                    Icon(
                        imageVector = contact.icon,
                        contentDescription = contact.display,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = contact.display,
                        fontWeight = if (selectedContact == contact) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedContact == contact,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 1.5.dp
                )
            )
        }
    }
}

@Composable
private fun NewRequestBottomActions(
    onSaveDraftClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onSaveDraftClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.save_draft)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.save_draft),
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onSubmitClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.submit_request)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.submit),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
