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

import androidx.annotation.CheckResult
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.pydroid.ui.util.collectAsStateListWithLifecycle
import com.pyamsoft.pydroid.ui.util.collectAsStateMapWithLifecycle
import com.pyamsoft.sleepforbreakfast.db.category.DbCategory
import com.pyamsoft.sleepforbreakfast.db.transaction.DbTransaction
import com.pyamsoft.sleepforbreakfast.home.HomeViewState
import com.pyamsoft.sleepforbreakfast.ui.LoadingState
import com.pyamsoft.sleepforbreakfast.ui.model.TransactionDateRange
import java.time.Clock

@Composable
@CheckResult
private fun rememberCategories(
    map: SnapshotStateMap<DbCategory.Id, Set<DbTransaction>>,
    id: DbCategory.Id,
): Set<DbTransaction> {
    return remember(map, id) { map.getOrElse(id) { emptySet() } }
}

@Composable
@CheckResult
private fun rememberRange(
    map: SnapshotStateMap<HomeViewState.DayRange, Set<DbTransaction>>,
    range: HomeViewState.DayRange,
): Set<DbTransaction> {
    return remember(map, range) { map.getOrElse(range) { emptySet() } }
}

@Composable
internal fun HomeCategories(
    modifier: Modifier = Modifier,
    state: HomeViewState,
    clock: Clock,
    onOpenAllTransactions: () -> Unit,
    onOpenCategory: (DbCategory) -> Unit,
    onOpenBreakdown: (TransactionDateRange) -> Unit,
) {
    val loading by state.loading.collectAsStateWithLifecycle()
    val categories = state.categories.collectAsStateListWithLifecycle()
    val transactionsByCategory = state.transactionsByCategory.collectAsStateMapWithLifecycle()
    val transactionsByRange = state.transactionsByDateRange.collectAsStateMapWithLifecycle()

    Column(modifier = modifier.padding(MaterialTheme.keylines.content)) {
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.keylines.typography),
            onClick = onOpenAllTransactions,
        ) {
            Text(text = "View All Transactions")
        }

        Crossfade(
            modifier = Modifier.fillMaxWidth(),
            label = "Loading",
            targetState = loading
        ) { load
            ->
            if (load == LoadingState.DONE) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.keylines.baseline),
                    ) {
                        item {
                            DateBreakdown(
                                transactions = rememberRange(
                                    transactionsByRange,
                                    HomeViewState.DayRange.DAY
                                ),
                                clock = clock,
                                type = DateBreakdownType.DAILY,
                                onOpen = onOpenBreakdown,
                            )
                        }

                        item {
                            DateBreakdown(
                                transactions = rememberRange(
                                    transactionsByRange,
                                    HomeViewState.DayRange.WEEK
                                ),
                                clock = clock,
                                type = DateBreakdownType.WEEKLY,
                                onOpen = onOpenBreakdown,
                            )
                        }

                        item {
                            DateBreakdown(
                                transactions = rememberRange(
                                    transactionsByRange,
                                    HomeViewState.DayRange.MONTH
                                ),
                                clock = clock,
                                type = DateBreakdownType.MONTHLY,
                                onOpen = onOpenBreakdown,
                            )
                        }
                    }

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MaterialTheme.keylines.content),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.keylines.baseline),
                    ) {
                        item {
                            val uncategorizedTransactions =
                                rememberCategories(transactionsByCategory, DbCategory.Id.EMPTY)
                            HomeCategory(
                                category = DbCategory.NONE,
                                onOpen = onOpenCategory,
                                transactions = uncategorizedTransactions,
                            )
                        }

                        items(
                            items = categories,
                            key = { it.id.raw },
                        ) { category ->
                            val transactions =
                                rememberCategories(transactionsByCategory, category.id)
                            HomeCategory(
                                category = category,
                                onOpen = onOpenCategory,
                                transactions = transactions
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.keylines.content),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(80.dp))
                }
            }
        }
    }
}
