package com.joaquim.recimechallenge.snapshots

import android.app.Application
import android.os.Build
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.joaquim.recimechallenge.recipes.presentation.components.FilterSheetContentPreview
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListScreenFiltersActivePreview
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListScreenNoConnectionPreview
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListScreenNoResultsPreview
import com.joaquim.recimechallenge.recipes.presentation.list.RecipeListScreenResultsPreview
import com.joaquim.recimechallenge.testutil.NIGHT_QUALIFIER
import com.joaquim.recimechallenge.testutil.capturePreview
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [Build.VERSION_CODES.BAKLAVA], application = Application::class, qualifiers = RobolectricDeviceQualifiers.MediumPhone)
class RecipeListSnapshotTest {
    @Test
    fun list_phone_results() = capturePreview { RecipeListScreenResultsPreview() }

    @Test
    @Config(qualifiers = NIGHT_QUALIFIER)
    fun list_phone_results_dark() = capturePreview { RecipeListScreenResultsPreview() }

    @Test
    fun list_phone_filters_active() = capturePreview { RecipeListScreenFiltersActivePreview() }

    @Test
    fun list_phone_no_results() = capturePreview { RecipeListScreenNoResultsPreview() }

    @Test
    fun list_phone_no_connection() = capturePreview { RecipeListScreenNoConnectionPreview() }

    @Test
    fun filter_sheet_content() = capturePreview { FilterSheetContentPreview() }
}
