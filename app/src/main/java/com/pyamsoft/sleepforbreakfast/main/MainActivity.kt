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

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pyamsoft.pydroid.arch.SaveStateDisposableEffect
import com.pyamsoft.pydroid.core.requireNotNull
import com.pyamsoft.pydroid.ui.app.PYDroidActivityDelegate
import com.pyamsoft.pydroid.ui.app.installPYDroid
import com.pyamsoft.pydroid.ui.changelog.ChangeLogBuilder
import com.pyamsoft.pydroid.ui.changelog.ChangeLogProvider
import com.pyamsoft.pydroid.ui.changelog.buildChangeLog
import com.pyamsoft.pydroid.ui.util.fillUpToPortraitSize
import com.pyamsoft.pydroid.util.AppDispatchers
import com.pyamsoft.sleepforbreakfast.ObjectGraph
import com.pyamsoft.sleepforbreakfast.R
import com.pyamsoft.sleepforbreakfast.SleepForBreakfastTheme
import com.pyamsoft.sleepforbreakfast.ui.InstallPYDroidExtras
import com.pyamsoft.sleepforbreakfast.work.enqueueActivityWork
import com.pyamsoft.sleepforbreakfast.worker.WorkerQueue
import javax.inject.Inject
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  // Set when the launch intent from Settings forces us to scroll to the settings tab
  private val settingsLaunchWantsEmit = mutableStateOf(false)

  @JvmField @Inject internal var dispatchers: AppDispatchers? = null
  @JvmField @Inject internal var themeViewModel: ThemeViewModeler? = null
  @JvmField @Inject internal var workerQueue: WorkerQueue? = null
  @JvmField @Inject internal var mainViewModel: MainViewModeler? = null

  private var pydroid: PYDroidActivityDelegate? = null

  private fun beginWork(
      dispatchers: AppDispatchers,
  ) {
    lifecycleScope.launch(context = dispatchers.default) {
      workerQueue.requireNotNull().enqueueActivityWork()
    }
  }

  private fun initializePYDroid() {
    pydroid =
        installPYDroid(
            provider =
                object : ChangeLogProvider {

                  override val applicationIcon = R.mipmap.ic_launcher_round

                  override val changelog: ChangeLogBuilder = buildChangeLog {}
                },
        )
  }

  private fun setupActivity() {
    // Setup PYDroid first
    initializePYDroid()

    // Create and initialize the ObjectGraph
    val component = ObjectGraph.ApplicationScope.retrieve(this).plusMainComponent().create(this)
    component.inject(this)
    ObjectGraph.ActivityScope.install(this, component)
  }

  private fun handleOpenedWithIntent(intent: Intent) {
    if (intent.action == Intent.ACTION_APPLICATION_PREFERENCES) {
      // Only attempt one launch emit at a time
      settingsLaunchWantsEmit.value = true
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setupActivity()

    val vm = themeViewModel.requireNotNull()
    val dis = dispatchers.requireNotNull()
    val appName = getString(R.string.app_name)

    setContent {
      val theme by vm.theme.collectAsStateWithLifecycle()
      val isMaterialYou by vm.isMaterialYou.collectAsStateWithLifecycle()

      SaveStateDisposableEffect(vm)

      SleepForBreakfastTheme(
          dispatchers = dis,
          theme = theme,
          isMaterialYou = isMaterialYou,
      ) {
        InstallPYDroidExtras(
            modifier = Modifier.fillUpToPortraitSize(),
            appName = appName,
        )

        MainEntry(
            modifier = Modifier.fillMaxSize(),
            appName = appName,
            theme = theme,
            settingsLaunchWantsEmit = settingsLaunchWantsEmit,
        )
      }
    }

    vm.init(this)
    handleOpenedWithIntent(intent)
  }

  override fun onStart() {
    super.onStart()
    beginWork(dispatchers = dispatchers.requireNotNull())
  }

  override fun onResume() {
    super.onResume()
    reportFullyDrawn()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleOpenedWithIntent(intent)
  }

  override fun onDestroy() {
    super.onDestroy()
    pydroid = null
    workerQueue = null

    themeViewModel = null
    mainViewModel = null

    settingsLaunchWantsEmit.value = false

    dispatchers = null
  }
}
