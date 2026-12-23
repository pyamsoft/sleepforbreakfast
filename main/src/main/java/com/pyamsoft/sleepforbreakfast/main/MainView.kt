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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.pyamsoft.sleepforbreakfast.ui.R as R2

enum class MainView(
    @param:StringRes val displayNameRes: Int,
    @param:DrawableRes val icon: Int,
) {
  LIST(R.string.main_tab_name_list, R.drawable.list_alt_check),
  CATEGORIES(R.string.main_tab_name_catgories, R2.drawable.category_24px),
  AUTOMATIC(R.string.main_tab_name_automatic, R2.drawable.wand_stars_24px),
  SETTINGS(R.string.main_tab_name_settings, R2.drawable.settings_24px),
}
