package com.kogen.money.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kogen.money.R
import com.kogen.money.domain.model.BudgetStatus

/** Карточка с лимитом/тратами/остатком одного периода (день или месяц), подсвеченная статус-цветом. */
@Composable
fun BudgetSummaryCard(
    title: String,
    limit: Long,
    spent: Long,
    remaining: Long,
    status: BudgetStatus,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatusDot(status)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Text(
                text = stringResource(R.string.budget_summary_spent_format, spent.formatAmount(), limit.formatAmount()),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = if (remaining >= 0) {
                    stringResource(R.string.budget_summary_remaining_format, remaining.formatAmount())
                } else {
                    stringResource(R.string.budget_summary_overspent_format, (-remaining).formatAmount())
                },
                style = MaterialTheme.typography.titleMedium,
                color = status.color(),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
fun StatusDot(status: BudgetStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(top = 4.dp)
            .clip(CircleShape),
    ) {
        Text(text = stringResource(R.string.status_dot_symbol), color = status.color())
    }
}

