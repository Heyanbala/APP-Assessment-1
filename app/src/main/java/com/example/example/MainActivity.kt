package com.example.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.example.ui.admin.AdminHomeScreen
import com.example.example.ui.admin.AdminUsersScreen
import com.example.example.ui.admin.AdminCategoriesScreen
import com.example.example.ui.admin.AdminAuditScreen
import com.example.example.ui.auth.AnimatedAuthScreen
import com.example.example.ui.auth.AuthResult
import com.example.example.ui.auth.LocalAuthSession
import com.example.example.ui.auth.LocalAuthStore
import com.example.example.ui.auth.LocalAuthUser
import com.example.example.ui.coordinator.CoordinatorAssignScreen
import com.example.example.ui.coordinator.CoordinatorHomeScreen
import com.example.example.ui.coordinator.CoordinatorResidentsScreen
import com.example.example.ui.games.GamesScreen
import com.example.example.ui.profile.ProfileScreen
import com.example.example.ui.resident.NewRequestScreen
import com.example.example.ui.resident.ResidentHomeScreen
import com.example.example.ui.reviewer.ReviewerHistoryScreen
import com.example.example.ui.reviewer.ReviewerDashboardScreen
import com.example.example.ui.reviewer.ReviewerDecisionScreen
import com.example.example.ui.setting.SettingsScreen
import com.example.example.ui.theme.ExampleTheme
import com.example.example.ui.worker.WorkerVisitsScreen
import com.example.example.ui.worker.WorkerVisitHistoryScreen
import com.example.example.ui.worker.WorkerCompleteVisitScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val authStore = remember {
                LocalAuthStore(context)
            }
            val savedSession = remember {
                authStore.getSavedSession()
            }

            val isDarkTheme = rememberSaveable {
                mutableStateOf(false)
            }

            val currentScreen = rememberSaveable {
                mutableStateOf(
                    savedSession?.role?.let { role ->
                        when (role.trim().lowercase()) {
                            "admin" -> "admin"
                            "coordinator" -> "coordinator"
                            "worker", "support worker" -> "worker"
                            "reviewer" -> "reviewer"
                            else -> "home"
                        }
                    } ?: "auth"
                )
            }

            val currentUserId = rememberSaveable {
                mutableStateOf(savedSession?.userId ?: 0)
            }

            val currentUserName = rememberSaveable {
                mutableStateOf(savedSession?.fullName ?: "Sarah")
            }

            val currentUserEmail = rememberSaveable {
                mutableStateOf(savedSession?.email ?: "sarah@example.com")
            }

            val currentUserRole = rememberSaveable {
                mutableStateOf(savedSession?.role ?: "Resident")
            }

            val selectedCoordinatorRequestIds = rememberSaveable {
                mutableStateOf(emptyList<Int>())
            }

            val selectedWorkerVisitId = rememberSaveable {
                mutableStateOf(0)
            }

            val selectedReviewRequestId = rememberSaveable {
                mutableStateOf(0)
            }

            val openRoleScreen: (String) -> Unit = { role ->
                currentScreen.value = when (role.trim().lowercase()) {
                    "admin" -> "admin"
                    "coordinator" -> "coordinator"
                    "worker", "support worker" -> "worker"
                    "reviewer" -> "reviewer"
                    else -> "home"
                }
            }

            fun applySession(result: AuthResult.Success) {
                currentUserId.value = result.userId
                currentUserName.value = result.fullName
                currentUserEmail.value = result.email
                currentUserRole.value = result.role
                openRoleScreen(result.role)
            }

            ExampleTheme(
                darkTheme = isDarkTheme.value
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen.value) {
                        "auth" -> {
                            AnimatedAuthScreen(
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                },
                                onLoginClick = { email, password ->
                                    when (val result = authStore.loginUser(email, password)) {
                                        is AuthResult.Success -> {
                                            applySession(result)
                                            result
                                        }

                                        is AuthResult.Error -> result
                                    }
                                },
                                onRegisterClick = { user: LocalAuthUser ->
                                    when (val result = authStore.registerUser(user)) {
                                        is AuthResult.Success -> {
                                            applySession(result)
                                            result
                                        }

                                        is AuthResult.Error -> result
                                    }
                                }
                            )
                        }
                        "home" -> {
                            ResidentHomeScreen(
                                userId = currentUserId.value,
                                userName = currentUserName.value,
                                role = currentUserRole.value,
                                onNewRequestClick = {
                                    currentScreen.value = "request"
                                },
                                onGamesClick = {
                                    currentScreen.value = "games"
                                },
                                onProfileClick = {
                                    currentScreen.value =  "profile"
                                },
                                onSettingsClick = {
                                    currentScreen.value =  "settings"
                                }
                            )
                        }

                        "games" -> {
                            GamesScreen(
                                onBackHomeClick = {
                                    currentScreen.value = "home"
                                }
                            )
                        }

                        "request" -> {
                            NewRequestScreen(
                                userId = currentUserId.value,
                                userName = currentUserName.value,
                                onBackClick = {
                                    currentScreen.value = "home"
                                },
                                onSaveDraftClick = {
                                    currentScreen.value = "home"
                                },
                                onSubmitClick = {
                                    currentScreen.value = "home"
                                }
                            )
                        }

                        "profile" -> {
                            ProfileScreen(
                                userName = currentUserName.value,
                                emailAddress = currentUserEmail.value,
                                onBackClick = {
                                    currentScreen.value = "home"
                                },
                                onHomeClick = {
                                    currentScreen.value = "home"
                                },
                                onNewRequestClick = {
                                    currentScreen.value = "request"
                                },
                                onGamesClick = {
                                    currentScreen.value = "games"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "settings"
                                }
                            )
                        }

                        "settings" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen.value = "home"
                                },
                                onHomeClick = {
                                    currentScreen.value = "home"
                                },
                                onNewRequestClick = {
                                    currentScreen.value = "request"
                                },
                                onGamesClick = {
                                    currentScreen.value = "games"
                                },
                                onProfileClick = {
                                    currentScreen.value = "profile"
                                },
                                onSignOutClick = {
                                    authStore.signOut()
                                    currentScreen.value = "auth"
                                },
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                }
                            )
                        }

                        "admin_settings" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen.value = "admin"
                                },
                                onSignOutClick = {
                                    authStore.signOut()
                                    currentScreen.value = "auth"
                                },
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                },
                                isAdmin = true,
                                onAdminDashboardClick = {
                                    currentScreen.value = "admin"
                                },
                                onAdminUsersClick = {
                                    currentScreen.value = "admin_users"
                                },
                                onAdminCategoriesClick = {
                                    currentScreen.value = "admin_categories"
                                },
                                onAdminAuditClick = {
                                    currentScreen.value = "admin_audit"
                                }
                            )
                        }

                        "coordinator_settings" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen.value = "coordinator"
                                },
                                onSignOutClick = {
                                    authStore.signOut()
                                    currentScreen.value = "auth"
                                },
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                },
                                isCoordinator = true,
                                onCoordinatorDashboardClick = {
                                    currentScreen.value = "coordinator"
                                },
                                onCoordinatorResidentsClick = {
                                    currentScreen.value = "coordinator_residents"
                                }
                            )
                        }

                        "worker_settings" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen.value = "worker"
                                },
                                onSignOutClick = {
                                    authStore.signOut()
                                    currentScreen.value = "auth"
                                },
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                },
                                isWorker = true,
                                onWorkerVisitsClick = {
                                    currentScreen.value = "worker"
                                },
                                onWorkerHistoryClick = {
                                    currentScreen.value = "worker_history"
                                }
                            )
                        }

                        "reviewer_settings" -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentScreen.value = "reviewer"
                                },
                                onSignOutClick = {
                                    authStore.signOut()
                                    currentScreen.value = "auth"
                                },
                                isDarkTheme = isDarkTheme.value,
                                onThemeChange = {
                                    isDarkTheme.value = !isDarkTheme.value
                                },
                                isReviewer = true,
                                onReviewerDashboardClick = {
                                    currentScreen.value = "reviewer"
                                },
                                onReviewerHistoryClick = {
                                    currentScreen.value = "reviewer_history"
                                }
                            )
                        }

                        "admin" -> {
                            AdminHomeScreen(
                                onUsersClick = {
                                    currentScreen.value = "admin_users"
                                },
                                onCategoriesClick = {
                                    currentScreen.value = "admin_categories"
                                },
                                onAuditClick = {
                                    currentScreen.value = "admin_audit"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "admin_settings"
                                }
                            )
                        }
                        "admin_users" -> {
                            AdminUsersScreen(
                                currentUserId = currentUserId.value,
                                onBackClick = {
                                    currentScreen.value = "admin"
                                },
                                onDashboardClick = {
                                    currentScreen.value = "admin"
                                },
                                onCategoriesClick = {
                                    currentScreen.value = "admin_categories"
                                },
                                onAnalyticsClick = {
                                    currentScreen.value = "admin_audit"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "admin_settings"
                                }
                            )
                        }
                        "admin_categories" -> {
                            AdminCategoriesScreen(
                                onBackClick = {
                                    currentScreen.value = "admin"
                                },
                                onDashboardClick = {
                                    currentScreen.value = "admin"
                                },
                                onUsersClick = {
                                    currentScreen.value = "admin_users"
                                },
                                onAnalyticsClick = {
                                    currentScreen.value = "admin_audit"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "admin_settings"
                                }
                            )
                        }
                        "admin_audit" -> {
                            AdminAuditScreen(
                                onBackClick = {
                                    currentScreen.value = "admin"
                                },
                                onDashboardClick = {
                                    currentScreen.value = "admin"
                                },
                                onUsersClick = {
                                    currentScreen.value = "admin_users"
                                },
                                onCategoriesClick = {
                                    currentScreen.value = "admin_categories"
                                },
                                onAnalyticsClick = {
                                    currentScreen.value = "admin_audit"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "admin_settings"
                                }
                            )
                        }
                        "coordinator" -> {
                            CoordinatorHomeScreen(
                                onResidentsClick = {
                                    currentScreen.value = "coordinator_residents"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "coordinator_settings"
                                },
                                onAssignClick = { selectedIds ->
                                    selectedCoordinatorRequestIds.value = selectedIds
                                    currentScreen.value = "coordinator_assign"
                                }
                            )
                        }
                        "coordinator_assign" -> {
                            CoordinatorAssignScreen(
                                requestIds = selectedCoordinatorRequestIds.value,
                                coordinatorId = currentUserId.value,
                                onBackClick = {
                                    currentScreen.value = "coordinator"
                                },
                                onDashboardClick = {
                                    currentScreen.value = "coordinator"
                                },
                                onResidentsClick = {
                                    currentScreen.value = "coordinator_residents"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "coordinator_settings"
                                },
                                onConfirmAssignment = {
                                    currentScreen.value = "coordinator"
                                }
                            )
                        }
                        "coordinator_residents" -> {
                            CoordinatorResidentsScreen(
                                onDashboardClick = {
                                    currentScreen.value = "coordinator"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "coordinator_settings"
                                }
                            )
                        }
                        "worker" -> {
                            WorkerVisitsScreen(
                                workerId = currentUserId.value,
                                onVisitClick = { visitId ->
                                    selectedWorkerVisitId.value = visitId
                                    currentScreen.value = "worker_complete"
                                },
                                onHistoryClick = {
                                    currentScreen.value = "worker_history"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "worker_settings"
                                }
                            )
                        }

                        "worker_complete" -> {
                            WorkerCompleteVisitScreen(
                                visitId = selectedWorkerVisitId.value,
                                workerId = currentUserId.value,
                                onBackClick = {
                                    currentScreen.value = "worker"
                                },
                                onHistoryClick = {
                                    currentScreen.value = "worker_history"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "worker_settings"
                                },
                                onCompleteClick = {
                                    currentScreen.value = "worker"
                                }
                            )
                        }

                        "worker_history" -> {
                            WorkerVisitHistoryScreen(
                                workerId = currentUserId.value,
                                onVisitsClick = {
                                    currentScreen.value = "worker"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "worker_settings"
                                }
                            )
                        }
                        "reviewer" -> {
                            ReviewerDashboardScreen(
                                onReviewClick = { requestId ->
                                    selectedReviewRequestId.value = requestId
                                    currentScreen.value = "reviewer_decision"
                                },
                                onHistoryClick = {
                                    currentScreen.value = "reviewer_history"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "reviewer_settings"
                                }
                            )
                        }

                        "reviewer_decision" -> {
                            ReviewerDecisionScreen(
                                requestId = selectedReviewRequestId.value,
                                reviewerId = currentUserId.value,
                                onBackClick = {
                                    currentScreen.value = "reviewer"
                                },
                                onHistoryClick = {
                                    currentScreen.value = "reviewer_history"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "reviewer_settings"
                                },
                                onDecisionComplete = {
                                    currentScreen.value = "reviewer"
                                }
                            )
                        }

                        "reviewer_history" -> {
                            ReviewerHistoryScreen(
                                onDashboardClick = {
                                    currentScreen.value = "reviewer"
                                },
                                onSettingsClick = {
                                    currentScreen.value = "reviewer_settings"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
