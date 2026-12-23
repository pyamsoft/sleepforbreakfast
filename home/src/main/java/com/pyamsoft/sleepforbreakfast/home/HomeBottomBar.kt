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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.sleepforbreakfast.ui.surfaceAlpha


@Composable
@CheckResult
private fun rememberAllDestinations(): List<HomeView> {
  return remember { HomeView.entries.toMutableStateList() }
}

@Composable
private fun HomeNavigationBar(
    currentView: HomeView,
    allDestinations: List<HomeView>,
    onDestinationChanged: (HomeView) -> Unit,
) {
  for (tab in allDestinations) {
    val isSelected =
      remember(
        tab,
        currentView,
      ) {
        tab == currentView
      }

    HomeDestination(
      destination = tab,
      isSelected = isSelected,
      onSelected = { onDestinationChanged(tab) },
    )
  }
}

@Composable
private fun HomeDestination(
  modifier: Modifier = Modifier,
  destination: HomeView,
  isSelected: Boolean,
  onSelected: () -> Unit,
) {
  val destinationName = stringResource(destination.displayNameRes)
  val tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = surfaceAlpha(isSelected))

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
fun HomeBottomBar(
    modifier: Modifier = Modifier,
    currentView: HomeView,
    allDestinations: List<HomeView>,
    onDestinationChanged: (HomeView) -> Unit,
) {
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
    ) {
      HomeNavigationBar(
          currentView = currentView,
          allDestinations = allDestinations,
          onDestinationChanged = onDestinationChanged,
      )
    }
  }
}

@Preview
@Composable
private fun PreviewHomeBottomBar() {
  val allDestinations = rememberAllDestinations()
  HomeBottomBar(
      currentView = HomeView.LIST,
      allDestinations = allDestinations,
      onDestinationChanged = {},
  )
}
