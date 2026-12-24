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

import androidx.annotation.CheckResult
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density

@CheckResult
private fun CornerSize.scaledBy(fraction: Float): CornerSize {
  val self = this

  return object : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float {
      return self.toPx(shapeSize, density) * fraction
    }
  }
}

@Composable
fun rememberTopBarShape(isContentOpen: Boolean): Shape {
  val fraction by
      animateFloatAsState(
          targetValue = if (isContentOpen) 0F else 1F,
          label = "Top Bar Corners",
      )

  val baseShape = MaterialTheme.shapes.large
  return remember(
      baseShape,
      fraction,
  ) {
    baseShape.copy(
        topStart = ZeroCornerSize,
        topEnd = ZeroCornerSize,
        bottomStart = baseShape.bottomStart.scaledBy(fraction),
        bottomEnd = baseShape.bottomEnd.scaledBy(fraction),
    )
  }
}
