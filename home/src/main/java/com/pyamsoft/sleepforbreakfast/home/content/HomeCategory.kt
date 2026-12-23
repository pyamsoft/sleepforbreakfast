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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.pydroid.ui.defaults.TypographyDefaults
import com.pyamsoft.sleepforbreakfast.db.category.DbCategory
import com.pyamsoft.sleepforbreakfast.db.transaction.DbTransaction
import com.pyamsoft.sleepforbreakfast.db.transaction.SpendDirection
import com.pyamsoft.sleepforbreakfast.money.calculateTotalTransactionAmount
import com.pyamsoft.sleepforbreakfast.money.calculateTotalTransactionDirection
import com.pyamsoft.sleepforbreakfast.ui.COLOR_EARN
import com.pyamsoft.sleepforbreakfast.ui.COLOR_SPEND
import com.pyamsoft.sleepforbreakfast.ui.complement
import com.pyamsoft.sleepforbreakfast.ui.text.MoneyOutputTransformation
import kotlin.math.abs

@Composable
internal fun HomeCategory(
    modifier: Modifier = Modifier,
    category: DbCategory,
    transactions: Set<DbTransaction>,
    onOpen: (DbCategory) -> Unit,
) {
    val defaultContainerColor = MaterialTheme.colorScheme.surface
    val defaultContentColor = MaterialTheme.colorScheme.onSurface
    val containerColor =
        remember(category, defaultContainerColor) {
            if (category.color == 0L) defaultContainerColor else Color(category.color.toULong())
        }
    val contentColor =
        remember(category, defaultContentColor) {
            if (category.color == 0L) defaultContentColor
            else Color(category.color.toULong()).complement
        }

    val fontStyle = remember(category) { if (category.id.isEmpty) FontStyle.Italic else null }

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

    Card(
        modifier = modifier,
        elevation = CardDefaults.elevatedCardElevation(),
        colors =
            CardDefaults.elevatedCardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
    ) {
        Column(
            modifier = Modifier
                .clickable { onOpen(category) }
                .padding(MaterialTheme.keylines.content),
        ) {
            Text(
                style = MaterialTheme.typography.headlineSmall,
                text = category.name,
                fontStyle = fontStyle,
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
