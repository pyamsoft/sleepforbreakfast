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

package com.pyamsoft.sleepforbreakfast.ui.text

import androidx.annotation.CheckResult
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import java.text.DecimalFormat

private val moneyFormatter by lazy {
  DecimalFormat.getCurrencyInstance().apply {
    minimumFractionDigits = 2
    maximumFractionDigits = 2
  }
}

private data class Insertion(
    val index: Int,
    val char: Char,
)

@CheckResult
private fun alignInsertions(original: CharSequence, formatted: String): List<Insertion>? {
  val insertions = mutableListOf<Insertion>()
  var o = original.lastIndex

  for (f in formatted.lastIndex downTo 0) {
    val form = formatted[f]
    val orig = original.getOrNull(o)
    if (orig == form) {
      --o
    } else {
      insertions.add(Insertion(o + 1, form))
    }
  }

  return if (o < 0) insertions else null
}

class MoneyOutputTransformation : OutputTransformation {

  override fun TextFieldBuffer.transformOutput() {
    val original = asCharSequence()
    val money = original.toString().toDoubleOrNull() ?: return
    val formatted = format(money)

    val insertions = alignInsertions(original, formatted)
    if (insertions == null) {
      replace(0, length, formatted)
    } else {
      for ((val index, val char) in insertions) {
        insert(index, char.toString())
      }
    }
  }

  companion object {

    private const val CENTS_TO_DOLLAR = 100

    @JvmStatic
    @CheckResult
    private fun format(amount: Double): String {
      return moneyFormatter.format(amount / CENTS_TO_DOLLAR)
    }

    @JvmStatic
    @CheckResult
    fun format(amount: Long): String {
      return format(amount.toDouble())
    }
  }
}
