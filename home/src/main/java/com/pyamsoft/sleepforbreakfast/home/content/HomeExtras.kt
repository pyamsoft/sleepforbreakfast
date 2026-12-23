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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.pyamsoft.pydroid.theme.keylines
import com.pyamsoft.pydroid.ui.defaults.ImageDefaults
import com.pyamsoft.sleepforbreakfast.ui.icons.IconPainters

@Composable
private fun IconOption(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    painter: Painter,
    title: String,
) {
    val shape = MaterialTheme.shapes.large

    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(
            modifier = Modifier
                .clickable { onClick() }
                .padding(MaterialTheme.keylines.content),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier =
                    Modifier
                        .size(ImageDefaults.LargeSize)
                        .padding(bottom = MaterialTheme.keylines.content),
                painter = painter,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                text = title,
                style =
                    MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onPrimary),
            )
        }
    }
}

@Composable
internal fun HomeExtras(
    modifier: Modifier = Modifier,
    onOpenCategories: () -> Unit,
    onOpenAutomatics: () -> Unit,
) {
    Row(
        modifier = modifier.padding(MaterialTheme.keylines.content),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconOption(
            modifier = Modifier.weight(1F),
            onClick = onOpenCategories,
            painter = IconPainters.category(),
            title = "Categories",
        )
        Spacer(modifier = Modifier.width(MaterialTheme.keylines.content))

        IconOption(
            modifier = Modifier.weight(1F),
            onClick = onOpenAutomatics,
            painter = IconPainters.wandStars(),
            title = "Automatics",
        )
    }
}
