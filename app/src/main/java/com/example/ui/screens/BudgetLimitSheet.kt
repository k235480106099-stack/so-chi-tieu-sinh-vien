package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.util.formatDigitsPreview
import com.example.ui.util.parsePositiveIntegerAmount

private val BudgetPresets = listOf(
    1_500_000L to "1,5 triệu",
    2_000_000L to "2 triệu",
    3_000_000L to "3 triệu",
    4_000_000L to "4 triệu",
    5_000_000L to "5 triệu"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetLimitSheet(
    currentLimit: Long?,
    monthTitle: String,
    onDismiss: () -> Unit,
    onSave: (limitAmount: Long, applyAsDefault: Boolean) -> Unit,
    onClear: (clearDefaultToo: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var limitText by remember(currentLimit) {
        mutableStateOf(currentLimit?.toString() ?: "")
    }
    var applyAsDefault by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${stringResource(R.string.dialog_budget_title)} ($monthTitle)",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.dialog_budget_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = limitText,
                onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() }.take(12)
                    limitText = digitsOnly
                    if (hasError && parsePositiveIntegerAmount(digitsOnly) != null) {
                        hasError = false
                    }
                },
                label = { Text(text = stringResource(R.string.label_budget_limit)) },
                placeholder = { Text(text = "Ví dụ: 3000000") },
                suffix = { Text(text = "₫", fontWeight = FontWeight.Bold) },
                isError = hasError,
                supportingText = {
                    when {
                        hasError -> Text(text = stringResource(R.string.error_budget_invalid))
                        limitText.isNotEmpty() -> Text(
                            text = "= ${formatDigitsPreview(limitText)}",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_limit_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BudgetPresets.forEach { (value, label) ->
                    SuggestionChip(
                        onClick = {
                            limitText = value.toString()
                            hasError = false
                        },
                        label = { Text(text = label) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { applyAsDefault = !applyAsDefault },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = applyAsDefault,
                    onCheckedChange = { applyAsDefault = it }
                )
                Text(
                    text = stringResource(R.string.label_apply_default_budget),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentLimit != null) {
                    OutlinedButton(
                        onClick = { onClear(applyAsDefault) },
                        modifier = Modifier
                            .weight(0.45f)
                            .height(50.dp)
                            .testTag("clear_budget_button")
                    ) {
                        Text(text = stringResource(R.string.action_clear_budget))
                    }
                }
                Button(
                    onClick = {
                        val validLimit = parsePositiveIntegerAmount(limitText)
                        if (validLimit == null) {
                            hasError = true
                            return@Button
                        }
                        onSave(validLimit, applyAsDefault)
                    },
                    modifier = Modifier
                        .weight(if (currentLimit != null) 0.55f else 1f)
                        .height(50.dp)
                        .testTag("save_budget_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
