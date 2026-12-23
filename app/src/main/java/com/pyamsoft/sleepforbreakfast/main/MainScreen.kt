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

package com.pyamsoft.sleepforbreakfast.main

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyamsoft.pydroid.ui.util.fillUpToPortraitSize
import com.pyamsoft.sleepforbreakfast.automatic.AutomaticEntry
import com.pyamsoft.sleepforbreakfast.category.CategoryEntry
import com.pyamsoft.sleepforbreakfast.db.category.DbCategory
import com.pyamsoft.sleepforbreakfast.home.HomeEntry
import com.pyamsoft.sleepforbreakfast.main.settings.SettingsDialog
import com.pyamsoft.sleepforbreakfast.transaction.TransactionEntry
import com.pyamsoft.sleepforbreakfast.ui.model.TransactionDateRange
import java.time.Clock

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    clock: Clock,
    appName: String,
    state: MainViewState,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onClosePage: () -> Unit,
    onOpenTransactions: (DbCategory, TransactionDateRange?) -> Unit,
    onOpenAllTransactions: (TransactionDateRange?) -> Unit,
    onOpenPage: (MainPage) -> Unit,
) {
    val isSettingsOpen by state.isSettingsOpen.collectAsStateWithLifecycle()
    val page by state.page.collectAsStateWithLifecycle()

    // TODO clean up this shit lol
    val [currentView, setCurrentPage] = rememberSaveable { mutableStateOf(MainView.LIST) }
    val allDestinations = remember { MainView.entries }

    val isTransactions = page is MainPage.Transactions

    Scaffold(
        modifier = modifier,
        topBar = {
            if (!isTransactions) {
                MainTopBar(
                    modifier = Modifier.fillMaxWidth(),
                    appName = appName,
                )
            }
        },
        bottomBar = {
            if (!isTransactions) {
                MainBottomBar(
                    modifier = Modifier.fillMaxWidth(),
                    currentView = currentView,
                    allDestinations = allDestinations,
                    onDestinationChanged = { destination ->
                        setCurrentPage(destination)
                        when (destination) {
                            MainView.LIST -> {
                                onClosePage()
                            }

                            MainView.CATEGORIES -> {
                                onOpenPage(MainPage.Category)
                            }

                            MainView.AUTOMATIC -> {
                                onOpenPage(MainPage.Automatic)
                            }

                            MainView.SETTINGS -> {
                                onOpenSettings()
                            }
                        }
                    },
                )
            }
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
                    bottom = pv.calculateBottomPadding(),
                    // TODO once the bars are migrated we move this into the Entry specifics
                    top = pv.calculateTopPadding(),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                label = "Main",
                targetState = page,
            ) { p ->
                when (p) {
                    is MainPage.Home -> {
                        HomeEntry(
                            modifier = Modifier.fillMaxSize(),
                            clock = clock,
                            appName = appName,
                            onOpenTransactions = onOpenTransactions,
                            onOpenAllTransactions = onOpenAllTransactions,
                            onOpenSettings = onOpenSettings,
                            onOpenPage = onOpenPage,
                        )
                    }

                    is MainPage.Transactions -> {
                        TransactionEntry(
                            modifier = Modifier.fillMaxSize(),
                            page = p,
                            onDismiss = onClosePage,
                        )
                    }

                    is MainPage.Category -> {
                        CategoryEntry(
                            modifier = Modifier.fillMaxSize(),
                            onDismiss = onClosePage,
                        )
                    }

                    is MainPage.Automatic -> {
                        AutomaticEntry(
                            modifier = Modifier.fillMaxSize(),
                            onDismiss = onClosePage,
                        )
                    }
                }
            }
        }
    }


    if (isSettingsOpen) {
    SettingsDialog(
        modifier = Modifier.fillUpToPortraitSize(),
        onDismiss = onCloseSettings,
    )
  }
}
