/*
 * Copyright 2026 pyamsoft
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at:
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pyamsoft.sleepforbreakfast.home.content

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.pydroid.ui.defaults.TypographyDefaults
import com.pyamsoft.sleepforbreakfast.db.transaction.DbTransaction
import com.pyamsoft.sleepforbreakfast.db.transaction.SpendDirection
import com.pyamsoft.sleepforbreakfast.money.calculateTotalTransactionAmount
import com.pyamsoft.sleepforbreakfast.money.calculateTotalTransactionDirection
import com.pyamsoft.sleepforbreakfast.ui.COLOR_EARN
import com.pyamsoft.sleepforbreakfast.ui.COLOR_SPEND
import com.pyamsoft.sleepforbreakfast.ui.model.TransactionDateRange
import com.pyamsoft.sleepforbreakfast.ui.model.toDateRange
import com.pyamsoft.sleepforbreakfast.ui.text.MoneyOutputTransformation
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.abs

internal enum class DateBreakdownType {
    DAILY,
    WEEKLY,
    MONTHLY,
}

@Composable
internal fun DateBreakdown(
    modifier: Modifier = Modifier,
    transactions: Set<DbTransaction>,
    clock: Clock,
    type: DateBreakdownType,
    onOpen: (TransactionDateRange) -> Unit,
) {
    val totalAmount = remember(transactions) { transactions.calculateTotalTransactionAmount() }
    val totalDirection = remember(totalAmount) { totalAmount.calculateTotalTransactionDirection() }
    val totalPrice =
        remember(transactions, totalAmount) {
            if (transactions.isEmpty()) "$0.00" else MoneyOutputTransformation.format(
                abs(
                    totalAmount
                )
            )
        }

    val zeroPriceColor = MaterialTheme.colorScheme.onPrimary
    val priceColor =
        remember(totalDirection, zeroPriceColor) {
            when (totalDirection) {
                SpendDirection.NONE -> zeroPriceColor
                SpendDirection.SPEND -> COLOR_SPEND
                SpendDirection.EARN -> COLOR_EARN
            }
        }

    val today = remember(clock) { LocalDate.now(clock) }

    val rangeName =
        remember(type) {
            when (type) {
                DateBreakdownType.DAILY -> "Last 24h"
                DateBreakdownType.WEEKLY -> "Last 7 Days"
                DateBreakdownType.MONTHLY -> "Last 30 Days"
            }
        }

    val startOfRange =
        remember(type, today) {
            when (type) {
                DateBreakdownType.DAILY -> today.minusDays(1)
                DateBreakdownType.WEEKLY -> today.minusDays(7)
                DateBreakdownType.MONTHLY -> today.minusDays(30)
            }
        }

    val dateRange = remember(startOfRange, today) { startOfRange.toDateRange(today) }

    val dateRangeFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT) }

    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(),
        colors = CardDefaults.elevatedCardColors(),
    ) {
        Column(
            modifier = Modifier
                .clickable { onOpen(dateRange) }
                .padding(MaterialTheme.keylines.content),
        ) {
            Text(style = MaterialTheme.typography.headlineSmall, text = rangeName)

            Text(
                style = MaterialTheme.typography.bodySmall,
                text =
                    remember(today, type, dateRange, dateRangeFormatter) {
                        if (dateRange.from == dateRange.to) {
                            return@remember dateRangeFormatter.format(today)
                        }

                        val start = dateRangeFormatter.format(dateRange.from)
                        val end = dateRangeFormatter.format(dateRange.to)
                        return@remember "$start - $end"
                    },
            )

            Text(
                modifier = Modifier.padding(top = MaterialTheme.keylines.baseline),
                style =
                    MaterialTheme.typography.bodyLarge.copy(
                        color = priceColor.copy(alpha = TypographyDefaults.ALPHA_DISABLED),
                    ),
                text = totalPrice,
            )
        }
    }
}
