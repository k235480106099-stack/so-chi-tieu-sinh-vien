package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.state.BudgetAlertLevel
import com.example.ui.state.BudgetSummary
import com.example.ui.theme.AppTheme
import com.example.ui.util.formatVnd
import kotlin.math.abs

@Composable
fun BudgetStatusCard(
    summary: BudgetSummary,
    onEditBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finance = AppTheme.financeColors

    val accentColor = when (summary.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> finance.danger
        BudgetAlertLevel.WARNING_80 -> finance.warning
        BudgetAlertLevel.SAFE -> finance.income
        BudgetAlertLevel.NONE -> MaterialTheme.colorScheme.primary
    }

    val containerColor = when (summary.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> finance.dangerContainer
        BudgetAlertLevel.WARNING_80 -> finance.warningContainer
        else -> MaterialTheme.colorScheme.surface
    }

    val borderColor = when (summary.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> finance.danger.copy(alpha = 0.45f)
        BudgetAlertLevel.WARNING_80 -> finance.warning.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val statusIcon = when (summary.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> Icons.Outlined.ErrorOutline
        BudgetAlertLevel.WARNING_80 -> Icons.Outlined.WarningAmber
        BudgetAlertLevel.SAFE -> Icons.Outlined.CheckCircle
        BudgetAlertLevel.NONE -> Icons.Outlined.Savings
    }

    val animatedProgress by animateFloatAsState(
        targetValue = summary.progressFraction,
        animationSpec = tween(durationMillis = 380),
        label = "budget_progress"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onEditBudget)
            .testTag("budget_status_card"),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_budget_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (summary.limitAmount == null) {
                            stringResource(R.string.action_set_budget)
                        } else {
                            stringResource(R.string.action_edit_budget)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (summary.limitAmount == null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.label_budget_not_set),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))

                // Horizontal progress track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (summary.alertLevel == BudgetAlertLevel.SAFE) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(accentColor)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatVnd(summary.spentAmount)} / ${formatVnd(summary.limitAmount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = if (summary.remainingAmount >= 0L) {
                            stringResource(R.string.status_budget_remaining, formatVnd(summary.remainingAmount))
                        } else {
                            stringResource(R.string.status_budget_over, formatVnd(abs(summary.remainingAmount)))
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val statusText = when (summary.alertLevel) {
                    BudgetAlertLevel.EXCEEDED -> stringResource(R.string.warning_budget_exceeded, summary.usagePercent)
                    BudgetAlertLevel.WARNING_80 -> stringResource(R.string.warning_budget_80, summary.usagePercent)
                    else -> stringResource(R.string.status_budget_safe, summary.usagePercent)
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
