package com.joaquim.recimechallenge.snapshots

import android.app.Application
import android.os.Build
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.joaquim.recimechallenge.recipes.presentation.detail.RecipeDetailScreenPreview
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
class RecipeDetailSnapshotTest {
    @Test
    fun detail_phone() = capturePreview { RecipeDetailScreenPreview() }

    @Test
    @Config(qualifiers = NIGHT_QUALIFIER)
    fun detail_phone_saved_dark() = capturePreview { RecipeDetailScreenPreview() }
}
