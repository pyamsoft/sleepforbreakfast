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

package com.pyamsoft.sleepforbreakfast.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.pyamsoft.sleepforbreakfast.ui.icons.IconPainters

@Composable
fun ScreenTopBar(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    onDismiss: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    CompositionLocalProvider(
        LocalContentColor provides MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(
            modifier = modifier,
        ) {
            val contentColor = LocalContentColor.current

            TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        actionIconContentColor = contentColor,
                        navigationIconContentColor = contentColor,
                        titleContentColor = contentColor,
                    ),
                navigationIcon = {
                    if (onDismiss != null) {
                        IconButton(
                            onClick = onDismiss,
                        ) {
                            Icon(
                                painter = IconPainters.arrowBack(),
                                contentDescription = "Back",
                            )
                        }
                    }
                },
                title = title,
                actions = actions,
            )

            content()
        }
    }
}
