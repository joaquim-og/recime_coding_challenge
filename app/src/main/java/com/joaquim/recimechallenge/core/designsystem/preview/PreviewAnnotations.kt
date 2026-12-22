package com.joaquim.recimechallenge.core.designsystem.preview

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.content.res.Configuration.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper

private const val LARGE_FONT_SCALE = 2f
private const val PIXEL_9_PRO_FOLD_FOLDED = "spec:width=1080px,height=2424px,dpi=390"

@PreviewWrapper(AppPreviewWrapper::class)
@PreviewLightDark
@Preview(name = "Large font", fontScale = LARGE_FONT_SCALE)
annotation class ComponentPreviews

@PreviewWrapper(AppPreviewWrapper::class)
@Preview(name = "Phone", device = Devices.PHONE)
@Preview(name = "Phone dark", device = Devices.PHONE, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Preview(name = "Foldable folded", device = PIXEL_9_PRO_FOLD_FOLDED)
@Preview(name = "Foldable unfolded", device = Devices.PIXEL_9_PRO_FOLD)
@Preview(name = "Tablet", device = Devices.TABLET)
@Preview(name = "Large font", device = Devices.PHONE, fontScale = LARGE_FONT_SCALE)
annotation class ScreenPreviews
