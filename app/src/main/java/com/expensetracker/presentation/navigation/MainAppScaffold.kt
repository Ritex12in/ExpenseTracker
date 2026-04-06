package com.expensetracker.presentation.navigation

import android.content.Intent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.expensetracker.core.utils.FileExportHelper
import com.expensetracker.presentation.goal.components.AddChallengeSheet
import com.expensetracker.presentation.goal.components.AddGoalSheet
import com.expensetracker.presentation.goal.screen.GoalsScreen
import com.expensetracker.presentation.goal.viewmodel.GoalsViewModel
import com.expensetracker.presentation.home.screen.HomeScreen
import com.expensetracker.presentation.home.viewmodel.HomeViewModel
import com.expensetracker.presentation.insight.screen.InsightsScreen
import com.expensetracker.presentation.insight.viewmodel.InsightsViewModel
import com.expensetracker.presentation.notification.screen.NotificationsScreen
import com.expensetracker.presentation.notification.viewmodel.NotificationsViewModel
import com.expensetracker.presentation.profile.screen.ProfileScreen
import com.expensetracker.presentation.profile.viewmodel.ProfileUiEvent
import com.expensetracker.presentation.profile.viewmodel.ProfileViewModel
import com.expensetracker.presentation.transaction.screen.AddTransactionScreen
import com.expensetracker.presentation.transaction.screen.TransactionsScreen
import com.expensetracker.presentation.transaction.viewmodel.AddTransactionViewModel
import com.expensetracker.presentation.transaction.viewmodel.TransactionsViewModel

val bottomNavItems = listOf(
    Screen.Home, Screen.Goal, Screen.Insight, Screen.Transactions, Screen.Profile
)

private val bottomNavRoutes = bottomNavItems.map { it.route }.toSet()


@Composable
fun MainAppScaffold() {
    val innerNavController = rememberNavController()
    val notificationsViewModel = hiltViewModel<NotificationsViewModel>()
    val pendingCount by notificationsViewModel.pendingCount.collectAsState()

    val navBackStack by innerNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                AppNavigationBar(
                    navController = innerNavController,
                    pendingCount = pendingCount
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = innerNavController,
            startDestination = Screen.Home.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val vm = hiltViewModel<HomeViewModel>()
                val state by vm.uiState.collectAsState()

                HomeScreen(
                    state = state,
                    onNavigateToAddTransaction = {
                        innerNavController.navigate(
                            Screen.AddTransaction.route(
                                "new"
                            )
                        )
                    },
                    onNavigateToTransactions = { innerNavController.navigate(Screen.Transactions.route) },
                    onNavigateToGoals = { innerNavController.navigate(Screen.Goal.route) },
                    onNavigateToInsights = { innerNavController.navigate(Screen.Insight.route) },
                    onNavigateToNotifications = { innerNavController.navigate(Screen.Notifications.route) },
                )
            }

            composable(Screen.Goal.route) {
                val vm = hiltViewModel<GoalsViewModel>()
                val state by vm.uiState.collectAsState()
                val goalForm by vm.goalForm.collectAsState()
                val chalForm by vm.challengeForm.collectAsState()

                GoalsScreen(
                    state = state,
                    currency = state.currency,
                    onAddGoal = { vm.showAddGoalSheet() },
                    onAddChallenge = { vm.showAddChallengeSheet() },
                    onGoalClick = { goal -> vm.showAddGoalSheet(goal) },
                    onChallengeClick = { ch -> vm.showAddChallengeSheet(ch) },
                    onDeleteGoal = { vm.deleteGoal(it) },
                    onDeleteChallenge = { vm.deleteChallenge(it) }
                )

                if (state.showAddGoalSheet) {
                    AddGoalSheet(
                        form = goalForm,
                        onDismiss = { vm.hideGoalSheet() },
                        onTitleChange = { vm.onGoalTitle(it) },
                        onTargetChange = { vm.onGoalTarget(it) },
                        onSavedChange = { vm.onGoalSaved(it) },
                        onDeadlineChange = { vm.onGoalDeadline(it) },
                        onIconChange = { vm.onGoalIcon(it) },
                        onColorChange = { vm.onGoalColor(it) },
                        onSave = { vm.saveGoal() }
                    )
                }

                if (state.showAddChallengeSheet) {
                    AddChallengeSheet(
                        form = chalForm,
                        onDismiss = { vm.hideChallengeSheet() },
                        onTitleChange = { vm.onChallengeTitle(it) },
                        onDescChange = { vm.onChallengeDesc(it) },
                        onLimitChange = { vm.onChallengeLimit(it) },
                        onAmountChange = { vm.onChallengeAmount(it) },
                        onCategoryChange = { vm.onChallengeCategory(it) },
                        onDurationChange = { vm.onChallengeDuration(it) },
                        onSave = { vm.saveChallenge() }
                    )
                }
            }

            composable(Screen.Insight.route) {
                val vm = hiltViewModel<InsightsViewModel>()
                val state by vm.uiState.collectAsState()

                InsightsScreen(
                    state = state,
                    currency = state.currency,
                    onPeriodChange = { vm.selectPeriod(it) }
                )
            }

            composable(Screen.Transactions.route) {
                val vm = hiltViewModel<TransactionsViewModel>()
                val state by vm.uiState.collectAsState()

                TransactionsScreen(
                    state = state,
                    currency = state.currency,
                    onAddTransaction = { innerNavController.navigate(Screen.AddTransaction.route("new")) },
                    onEditTransaction = { tx ->
                        innerNavController.navigate(
                            Screen.AddTransaction.route(
                                tx.id
                            )
                        )
                    },
                    onDeleteTransaction = { vm.delete(it) },
                    onSearchChange = { vm.onSearch(it) },
                    onFilterChange = { vm.onFilterType(it) },
                    onCategoryFilterChange = { vm.onFilterCategory(it) },
                    onDateRangeChange = { vm.onFilterDate(it) }
                )
            }

            composable(
                route = Screen.AddTransaction.route,
                arguments = listOf(navArgument(Screen.AddTransaction.ARG) {
                    type = NavType.StringType
                    defaultValue = "new"
                })
            ) { backStack ->
                val txId = backStack.arguments?.getString(Screen.AddTransaction.ARG)
                val vm = hiltViewModel<AddTransactionViewModel>()
                val state by vm.uiState.collectAsState()

                LaunchedEffect(txId) {
                    if (txId != null && txId != "new") vm.loadForEdit(txId)
                }
                LaunchedEffect(state.isSaved) {
                    if (state.isSaved) {
                        vm.resetSaved()
                        innerNavController.popBackStack()
                    }
                }

                AddTransactionScreen(
                    state = state,
                    currency = "₹",
                    onBack = { innerNavController.popBackStack() },
                    onAmountChange = { vm.onAmount(it) },
                    onTypeChange = { vm.onType(it) },
                    onCategoryChange = { vm.onCategory(it) },
                    onTitleChange = { vm.onTitle(it) },
                    onNoteChange = { vm.onNote(it) },
                    onDateChange = { vm.onDate(it) },
                    onSave = { vm.save() }
                )
            }

            composable(Screen.Notifications.route) {
                val vm = hiltViewModel<NotificationsViewModel>()
                val state by vm.uiState.collectAsState()

                NotificationsScreen(
                    state = state,
                    currency = "₹",
                    onBack = { innerNavController.popBackStack() },
                    onSaveTransaction = { notification ->
                        vm.saveTransaction(notification)
                    },
                    onDismissAlert = { vm.dismiss(it) },
                    onDismissAll = { vm.dismissAll() },
                )
            }

            composable(Screen.Profile.route) { _ ->
                val vm = hiltViewModel<ProfileViewModel>()
                val state by vm.uiState.collectAsState()

                val context = LocalContext.current

                LaunchedEffect(Unit) {
                    vm.events.collect { event ->
                        when (event) {
                            is ProfileUiEvent.ShareCsv -> {
                                val uri = FileExportHelper.createCsvFile(context, event.content)

                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                context.startActivity(Intent.createChooser(shareIntent, "Share CSV"))
                            }

                            else -> {}
                        }
                    }
                }

                ProfileScreen(
                    state = state,
                    onToggleDarkMode = { vm.toggleDarkMode(it) },
                    onToggleBiometric = { vm.toggleBiometric(it) },
                    onBudgetChange = { vm.setMonthlyBudget(it) },
                    onSignOut = { vm.signOut() },
                    onExportData = { vm.exportTransactions() }
                )
            }
        }
    }
}