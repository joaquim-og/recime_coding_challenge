package com.joaquim.recimechallenge.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_ACTION_LABEL
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_LABEL

@Composable
fun RemovableChip(
    label: String,
    removeLabel: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AssistChip(
        onClick = onRemove,
        label = { Text(text = label) },
        modifier = modifier.semantics { contentDescription = removeLabel },
        trailingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(AssistChipDefaults.IconSize),
            )
        },
    )
}

@ComponentPreviews
@Composable
private fun RemovableChipPreview() {
    RemovableChip(
        label = PREVIEW_LABEL,
        removeLabel = PREVIEW_ACTION_LABEL,
        onRemove = {},
    )
}
