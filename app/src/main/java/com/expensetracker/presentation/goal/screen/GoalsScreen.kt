package com.expensetracker.presentation.goal.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.presentation.goal.components.ChallengesList
import com.expensetracker.presentation.goal.components.GoalsList
import com.expensetracker.presentation.goal.viewmodel.GoalsScreenState
import com.expensetracker.presentation.ui.theme.TealGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    state: GoalsScreenState,
    currency: String = "₹",
    onAddGoal: () -> Unit = {},
    onAddChallenge: () -> Unit = {},
    onGoalClick: (SavingsGoal) -> Unit = {},
    onChallengeClick: (SpendingChallenge) -> Unit = {},
    onDeleteGoal: (String) -> Unit = {},
    onDeleteChallenge: (String) -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Goals & Challenges",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    IconButton(onClick = if (selectedTab == 0) onAddGoal else onAddChallenge) {
                        Icon(Icons.Rounded.Add, "Add")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {

            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color = TealGreen
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                ) {
                    Text(
                        text = "Savings Goals",
                        modifier = Modifier.padding(vertical = 14.dp),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                ) {
                    Text(
                        text = "Challenges",
                        modifier = Modifier.padding(vertical = 14.dp),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            when (selectedTab) {
                0 -> GoalsList(
                    goals = state.goals,
                    currency = currency,
                    isLoading = state.isLoading,
                    onGoalClick = onGoalClick,
                    onDeleteGoal = onDeleteGoal,
                    onAddGoal = onAddGoal
                )

                1 -> ChallengesList(
                    challenges = state.challenges,
                    currency = currency,
                    isLoading = state.isLoading,
                    onChallengeClick = onChallengeClick,
                    onDeleteChallenge = onDeleteChallenge,
                    onAddChallenge = onAddChallenge
                )
            }
        }
    }
}