package com.joaquim.recimechallenge.core.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import com.joaquim.recimechallenge.R
import com.joaquim.recimechallenge.core.designsystem.preview.ComponentPreviews
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_ACTION_LABEL
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_PLACEHOLDER
import com.joaquim.recimechallenge.core.designsystem.preview.PREVIEW_TEXT

@Composable
fun SearchField(
    text: String,
    placeholder: String,
    clearLabel: String,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder) },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = clearLabel,
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        singleLine = true,
        shape = CircleShape,
    )
}

@ComponentPreviews
@Composable
private fun SearchFieldEmptyPreview() {
    SearchField(
        text = "",
        placeholder = PREVIEW_PLACEHOLDER,
        clearLabel = PREVIEW_ACTION_LABEL,
        onTextChange = {},
        onClear = {},
    )
}

@ComponentPreviews
@Composable
private fun SearchFieldWithTextPreview() {
    SearchField(
        text = PREVIEW_TEXT,
        placeholder = PREVIEW_PLACEHOLDER,
        clearLabel = PREVIEW_ACTION_LABEL,
        onTextChange = {},
        onClear = {},
    )
}
