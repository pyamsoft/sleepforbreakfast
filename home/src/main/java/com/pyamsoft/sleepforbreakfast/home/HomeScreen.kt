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

package com.pyamsoft.sleepforbreakfast.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import com.pyamsoft.sleepforbreakfast.db.category.DbCategory
import com.pyamsoft.sleepforbreakfast.home.content.HomeContent
import com.pyamsoft.sleepforbreakfast.ui.model.TransactionDateRange
import java.time.Clock

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    clock: Clock,
    state: HomeViewState,
    appName: String,
    onToggleExpanded: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    onOpenAllTransactions: (TransactionDateRange?) -> Unit,
    onOpenTransactions: (DbCategory, TransactionDateRange?) -> Unit,
    onOpenHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAutomatics: () -> Unit,
) {
    // TODO clean up this shit lol
    val [currentView, setCurrentPage] = rememberSaveable { mutableStateOf(HomeView.LIST) }
    val allDestinations = remember { HomeView.entries }

    Scaffold(modifier = modifier,
        topBar = {
            HomeTopBar(
                modifier = Modifier.fillMaxWidth(),
                appName = appName,
            )
        },
        bottomBar = {
            HomeBottomBar(
                modifier = Modifier.fillMaxWidth(),
                currentView = currentView,
                allDestinations = allDestinations,
                onDestinationChanged = {destination ->
                        when (destination) {
                            HomeView.LIST -> {
                                onOpenHome()
                            }

                            HomeView.CATEGORIES -> {
                                onOpenCategories()
                            }

                            HomeView.AUTOMATIC -> {
                                onOpenAutomatics()
                            }

                            HomeView.SETTINGS -> {
                                onOpenSettings()
                            }
                    }
                },
            )
        },
        ) { pv ->
        val layoutDirection = LocalLayoutDirection.current
        Box(
            modifier =
                Modifier.padding(
                    // Do NOT use bottom padding so that we can "full bleed" into the nav bar
                    start = remember(
                        pv,
                        layoutDirection
                    ) { pv.calculateStartPadding(layoutDirection) },
                    end = remember(pv, layoutDirection) { pv.calculateEndPadding(layoutDirection) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            HomeContent(
                modifier = Modifier.fillMaxSize(),
                clock = clock,
                state = state,
                appName = appName,
                onOpenSettings = onOpenSettings,
                onOpenAllTransactions = onOpenAllTransactions,
                onOpenTransactions = onOpenTransactions,
                onOpenCategories = onOpenCategories,
                onOpenAutomatics = onOpenAutomatics,
                onToggleExpanded = onToggleExpanded,
                onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
            )
        }
    }
}
