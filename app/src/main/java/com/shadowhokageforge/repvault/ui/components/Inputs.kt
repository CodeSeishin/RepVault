package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/** Compact centered numeric/text field for set tables. Not OutlinedTextField. */
@Composable
fun SetValueField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    textColor: androidx.compose.ui.graphics.Color = RepVaultTheme.colors.textPrimary,
    /** Gates each keystroke - a rejected edit simply doesn't apply (issue #4b). */
    accept: ((String) -> Boolean)? = null,
) {
    val colors = RepVaultTheme.colors
    val bg = if (highlighted) colors.accentTintStrong else colors.inputSurface
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RepVaultTheme.shapes.smallControl)
            .background(bg)
            .border(BorderStroke(1.dp, colors.borderSubtle), RepVaultTheme.shapes.smallControl),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            value = value,
            onValueChange = { new -> if (accept == null || accept(new)) onValueChange(new) },
            singleLine = true,
            textStyle = RepVaultTheme.typography.monoValue.copy(color = textColor, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = RepVaultTheme.typography.monoValue,
                        color = colors.textVeryDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                inner()
            },
        )
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search exercises",
) {
    val colors = RepVaultTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RepVaultTheme.shapes.buttonSmall)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.borderDefault), RepVaultTheme.shapes.buttonSmall)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = RepVaultTheme.typography.body.fontFamily,
                fontSize = 14.sp,
                color = colors.textPrimary,
            ),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = RepVaultTheme.typography.body, color = colors.textVeryDim)
                }
                inner()
            },
        )
    }
}

@Composable
fun NameInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RepVaultTheme.shapes.previewPanel)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.borderControl), RepVaultTheme.shapes.previewPanel)
            .padding(14.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = RepVaultTheme.typography.nameInput.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = RepVaultTheme.typography.nameInput, color = colors.textVeryDim)
                }
                inner()
            },
        )
    }
}

/** Multi-line variant of [NoteInputField] - used for the Finish Workout description (issue #6). */
@Composable
fun DescriptionInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Add a description…",
) {
    val colors = RepVaultTheme.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.inputSurface)
            .border(BorderStroke(1.dp, colors.borderSubtle), shape)
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = 3,
            textStyle = RepVaultTheme.typography.body.copy(color = colors.textValue),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = RepVaultTheme.typography.body, color = colors.textVeryDim)
                }
                inner()
            },
        )
    }
}

@Composable
fun NoteInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Add a note…",
) {
    val colors = RepVaultTheme.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.inputSurface)
            .border(BorderStroke(1.dp, colors.borderSubtle), shape)
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = RepVaultTheme.typography.body.copy(color = colors.textValue),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = RepVaultTheme.typography.body, color = colors.textVeryDim)
                }
                inner()
            },
        )
    }
}
