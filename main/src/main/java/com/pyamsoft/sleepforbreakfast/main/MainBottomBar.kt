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

import androidx.annotation.CheckResult
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pyamsoft.pydroid.theme.keylines

@Composable
@CheckResult
private fun rememberAllDestinations(): List<MainView> {
  return remember { MainView.entries.toMutableStateList() }
}

@Composable
private fun MainNavigationBar(
    currentView: MainView,
    allDestinations: List<MainView>,
    onDestinationChanged: (MainView) -> Unit,
) {
  for (tab in allDestinations) {
    val isSelected =
        remember(
            tab,
            currentView,
        ) {
          tab == currentView
        }

    MainDestination(
        destination = tab,
        isSelected = isSelected,
        onSelected = { onDestinationChanged(tab) },
    )
  }
}

@Composable
private fun MainDestination(
    modifier: Modifier = Modifier,
    destination: MainView,
    isSelected: Boolean,
    onSelected: () -> Unit,
) {
  val destinationName = stringResource(destination.displayNameRes)
  val tint = LocalContentColor.current

  Row(
      modifier =
          modifier
              .padding(
                  vertical = MaterialTheme.keylines.baseline,
                  horizontal = MaterialTheme.keylines.typography,
              )
              .clip(MaterialTheme.shapes.small)
              .clickable { onSelected() }
              .padding(all = MaterialTheme.keylines.typography),
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
        contentDescription = destinationName,
        painter = painterResource(destination.icon),
        tint = tint,
    )
    CapturedAnimatedVisibility(
        modifier = Modifier.padding(start = MaterialTheme.keylines.typography),
        visible = isSelected,
    ) {
      Text(
          text = destinationName,
          style = MaterialTheme.typography.labelSmall,
          color = tint,
          maxLines = 1,
          softWrap = false,
      )
    }
  }
}

@Composable
fun MainBottomBar(
    modifier: Modifier = Modifier,
    isDarkNavigationIcons: Boolean,
    currentView: MainView,
    allDestinations: List<MainView>,
    onDestinationChanged: (MainView) -> Unit,
) {
  val darkContentColor = MaterialTheme.colorScheme.onPrimary
  val contentColor =
      remember(
          isDarkNavigationIcons,
          darkContentColor,
      ) {
        if (isDarkNavigationIcons) {
          darkContentColor
        } else {
          Color.White
        }
      }

  Column(
      modifier = modifier,
  ) {
    FlexibleBottomAppBar(
        modifier =
            modifier.clip(
                MaterialTheme.shapes.large.copy(
                    bottomEnd = ZeroCornerSize,
                    bottomStart = ZeroCornerSize,
                ),
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = contentColor,
    ) {
      MainNavigationBar(
          currentView = currentView,
          allDestinations = allDestinations,
          onDestinationChanged = onDestinationChanged,
      )
    }
  }
}

@Preview
@Composable
private fun PreviewMainBottomBar() {
  val allDestinations = rememberAllDestinations()
  MainBottomBar(
      isDarkNavigationIcons = true,
      currentView = MainView.LIST,
      allDestinations = allDestinations,
      onDestinationChanged = {},
  )
}
