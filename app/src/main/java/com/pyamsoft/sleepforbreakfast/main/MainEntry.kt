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

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyamsoft.pydroid.arch.SaveStateDisposableEffect
import com.pyamsoft.pydroid.ui.inject.rememberComposableInjector
import com.pyamsoft.pydroid.ui.theme.Theming
import com.pyamsoft.pydroid.ui.util.rememberNotNull
import com.pyamsoft.sleepforbreakfast.getSystemDarkMode
import com.pyamsoft.sleepforbreakfast.money.LocalCategoryContainerColor
import com.pyamsoft.sleepforbreakfast.money.LocalCategoryContentColor
import com.pyamsoft.sleepforbreakfast.money.LocalCategoryObserver
import com.pyamsoft.sleepforbreakfast.money.LocalTransactionObserver
import com.pyamsoft.sleepforbreakfast.money.observer.CategoryObserver
import com.pyamsoft.sleepforbreakfast.money.observer.TransactionObserver

@Composable
private fun ForcedSettingsScrollEvent(
    settingsLaunchWantsEmit: MutableState<Boolean>,
    onOpenSettingsPage: () -> Unit,
) {
  val forceScrollToSettings = settingsLaunchWantsEmit.value
  if (forceScrollToSettings) {
    // Use this so we don't constantly force re-renders in the effect
    val handleResetSettingsEmit by rememberUpdatedState {
      settingsLaunchWantsEmit.value = false
    }

    val handleOpenSettingsPage by rememberUpdatedState(onOpenSettingsPage)

    LaunchedEffect(Unit) {
      handleOpenSettingsPage()

      // Reset assuming we have scrolled.
      // No-op if we have not scrolled
      handleResetSettingsEmit()
    }
  }
}

@Composable
private fun MountHooks(
    viewModel: MainViewModeler,
    settingsLaunchWantsEmit: MutableState<Boolean>,
    categoryObserver: CategoryObserver,
    transactionObserver: TransactionObserver,
    onOpenSettingsPage: () -> Unit,
) {
  SaveStateDisposableEffect(viewModel)
  ForcedSettingsScrollEvent(
      settingsLaunchWantsEmit = settingsLaunchWantsEmit,
      onOpenSettingsPage = onOpenSettingsPage,
  )

  LaunchedEffect(categoryObserver) { categoryObserver.bind(scope = this) }
  LaunchedEffect(transactionObserver) { transactionObserver.bind(scope = this) }
}

@Composable
internal fun ComponentActivity.MainEntry(
    modifier: Modifier = Modifier,
    appName: String,
    theme: Theming.Mode,

    // Settings navigation
    settingsLaunchWantsEmit: MutableState<Boolean>,
) {
  val component = rememberComposableInjector { MainInjector() }
  val viewModel = rememberNotNull(component.viewModel)
  val categoryObserver = rememberNotNull(component.categoryObserver)
  val transactionObserver = rememberNotNull(component.transactionObserver)
  val clock = rememberNotNull(component.clock)

  val page by viewModel.page.collectAsStateWithLifecycle()
  val isDarkMode = theme.getSystemDarkMode()
  val isDarkNavigationIcons =
      remember(
          page,
          isDarkMode,
      ) {
        val isTransactions = page is MainPage.Transactions
        // Dark on transactions, "theme color" everywhere else
        return@remember isTransactions && !isDarkMode
      }

  val isDarkStatusIcons =
      remember(
          page,
          isDarkMode,
      ) {
        val isHome = page is MainPage.Home

        // Home screen has "flipped" icons, "theme color" everywhere else
        if (isHome) {
          return@remember !isDarkMode
        } else {
          return@remember isDarkMode
        }
      }

  SystemBars(
      isDarkMode = isDarkMode,
      isDarkStatusIcons = isDarkStatusIcons,
      isDarkNavigationIcons = isDarkNavigationIcons,
  )

  MountHooks(
      viewModel = viewModel,
      categoryObserver = categoryObserver,
      transactionObserver = transactionObserver,
      settingsLaunchWantsEmit = settingsLaunchWantsEmit,
      onOpenSettingsPage = {
        viewModel.handleOpenPage(MainPage.Settings)
      },
  )

  CompositionLocalProvider(
      LocalCategoryObserver provides categoryObserver,
      LocalTransactionObserver provides transactionObserver,

      // Category coloring
      LocalCategoryContainerColor provides MaterialTheme.colorScheme.primary,
      LocalCategoryContentColor provides MaterialTheme.colorScheme.onPrimary,
  ) {
    MainScreen(
        modifier = modifier,
        clock = clock,
        isDarkNavigationIcons = isDarkNavigationIcons,
        appName = appName,
        state = viewModel,
        onClosePage = { viewModel.handleClosePage() },
        onOpenTransactions = { category, range ->
          viewModel.handleOpenTransactions(category, range)
        },
        onOpenAllTransactions = { viewModel.handleOpenAllTransactions(it) },
        onOpenPage = { viewModel.handleOpenPage(it) },
    )
  }
}
