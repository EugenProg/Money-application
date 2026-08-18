package com.kogen.money.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kogen.money.R
import com.kogen.money.domain.model.BudgetStatus

/**
 * "Насколько я в графике": что по плану должно было бы остаться от месячного бюджета сегодня, и
 * насколько фактический остаток лучше или хуже этого плана — чтобы понимать, можно ли ещё
 * потратить или лучше придержать.
 */
@Composable
fun PaceCard(
    actualRemaining: Long,
    expectedRemainingToday: Long,
    status: BudgetStatus,
    modifier: Modifier = Modifier,
) {
    val diff = actualRemaining - expectedRemainingToday

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatusDot(status)
                Text(
                    text = stringResource(R.string.home_pace_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Text(
                text = stringResource(R.string.home_pace_expected_format, expectedRemainingToday.formatAmount()),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = if (diff >= 0) {
                    stringResource(R.string.home_pace_ahead_format, diff.formatAmount())
                } else {
                    stringResource(R.string.home_pace_behind_format, (-diff).formatAmount())
                },
                style = MaterialTheme.typography.titleMedium,
                color = status.color(),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
