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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.sleepforbreakfast.db.category.DbCategory
import com.pyamsoft.sleepforbreakfast.home.HomeViewState
import com.pyamsoft.sleepforbreakfast.ui.model.TransactionDateRange
import com.pyamsoft.sleepforbreakfast.ui.renderPYDroidExtras
import java.time.Clock

private enum class HomeContentTypes {
    HEADER,
    OPTIONS,
    TRANSACTIONS,
    EXTRAS,
    BOTTOM_SPACER,
}

@Composable
internal fun HomeContent(
    modifier: Modifier = Modifier,
    clock: Clock,
    state: HomeViewState,
    appName: String,
    onOpenSettings: () -> Unit,
    onToggleExpanded: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    onOpenAllTransactions: (TransactionDateRange?) -> Unit,
    onOpenTransactions: (DbCategory, TransactionDateRange?) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAutomatics: () -> Unit,
) {
    Column(
        modifier =
            modifier,
    ) {
        Spacer(modifier = Modifier.statusBarsPadding())
        HomeHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.keylines.content),
            appName = appName,
            onOpenSettings = onOpenSettings,
        )

        LazyColumn {
            renderPYDroidExtras()

            item(contentType = HomeContentTypes.OPTIONS) {
                HomeOptions(
                    modifier = Modifier.fillMaxWidth(),
                    state = state,
                    appName = appName,
                    onToggleExpanded = onToggleExpanded,
                    onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                )
            }

            item(contentType = HomeContentTypes.TRANSACTIONS) {
                HomeCategories(
                    modifier = Modifier.fillMaxWidth(),
                    clock = clock,
                    state = state,
                    onOpenAllTransactions = { onOpenAllTransactions(null) },
                    onOpenCategory = { onOpenTransactions(it, null) },
                    onOpenBreakdown = onOpenAllTransactions,
                )
            }

            item(contentType = HomeContentTypes.EXTRAS) {
                HomeExtras(
                    modifier = Modifier.fillMaxWidth(),
                    onOpenCategories = onOpenCategories,
                    onOpenAutomatics = onOpenAutomatics,
                )
            }

            item(contentType = HomeContentTypes.BOTTOM_SPACER) {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}
