package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.presentation.components.EmptyState
import com.expensetracker.presentation.components.ShimmerBox
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.NavyBlack

@Composable
fun ChallengesList(
    challenges: List<SpendingChallenge>,
    currency: String,
    isLoading: Boolean,
    onChallengeClick: (SpendingChallenge) -> Unit,
    onDeleteChallenge: (String) -> Unit,
    onAddChallenge: () -> Unit
) {
    if (isLoading) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(120.dp)) }
        }
        return
    }
    if (challenges.isEmpty()) {
        EmptyState(
            iconRes  = R.drawable.ic_empty_challenges,
            title = "No active challenges",
            subtitle = "Create a spending challenge to build better habits",
            action = {
                Button(onClick = onAddChallenge,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberYellow)) {
                    Text("Start Challenge", color = NavyBlack)
                }
            }
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(challenges) { challenge ->
            ChallengeCard(
                challenge = challenge,
                currency = currency,
                onClick = { onChallengeClick(challenge) },
                onDelete = { onDeleteChallenge(challenge.id) }
            )
        }
    }
}