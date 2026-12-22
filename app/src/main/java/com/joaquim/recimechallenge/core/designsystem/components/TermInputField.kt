package com.joaquim.recimechallenge.core.designsystem.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_ACTION_LABEL
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_LABEL
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_PLACEHOLDER
import com.joaquim.recimechallenge.core.designsystem.preview.previewTerms
import com.joaquim.recimechallenge.core.designsystem.theme.MOTION_DURATION_SHORT_MILLIS
import com.joaquim.recimechallenge.core.designsystem.theme.SpacingSmall
import com.joaquim.recimechallenge.core.designsystem.theme.standardTween

@Composable
fun TermInputField(
    label: String,
    placeholder: String,
    addLabel: String,
    removeLabel: @Composable (String) -> String,
    draft: String,
    terms: List<String>,
    onDraftChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemoveTerm: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.animateContentSize(standardTween(MOTION_DURATION_SHORT_MILLIS)),
        verticalArrangement = Arrangement.spacedBy(SpacingSmall),
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = label) },
            placeholder = { Text(text = placeholder) },
            trailingIcon = {
                IconButton(onClick = onAdd) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = addLabel,
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onAdd() }),
            singleLine = true,
        )
        if (terms.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(SpacingSmall)) {
                terms.forEach { term ->
                    key(term) {
                        RemovableChip(
                            label = term,
                            removeLabel = removeLabel(term),
                            onRemove = { onRemoveTerm(term) },
                        )
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun TermInputFieldPreview() {
    TermInputField(
        label = PREVIEW_LABEL,
        placeholder = PREVIEW_PLACEHOLDER,
        addLabel = PREVIEW_ACTION_LABEL,
        removeLabel = { PREVIEW_ACTION_LABEL },
        draft = "",
        terms = previewTerms,
        onDraftChange = {},
        onAdd = {},
        onRemoveTerm = {},
    )
}
