package com.shadowhokageforge.hevyclone.ui.components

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
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme

/** Compact centered numeric/text field for set tables. Not OutlinedTextField. */
@Composable
fun SetValueField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    textColor: androidx.compose.ui.graphics.Color = HevyTheme.colors.textPrimary,
) {
    val colors = HevyTheme.colors
    val bg = if (highlighted) colors.accentTintStrong else colors.inputSurface
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(HevyTheme.shapes.smallControl)
            .background(bg)
            .border(BorderStroke(1.dp, colors.borderSubtle), HevyTheme.shapes.smallControl),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = HevyTheme.typography.monoValue.copy(color = textColor, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = HevyTheme.typography.monoValue,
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
    val colors = HevyTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HevyTheme.shapes.buttonSmall)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.borderDefault), HevyTheme.shapes.buttonSmall)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = HevyTheme.typography.body.fontFamily,
                fontSize = 14.sp,
                color = colors.textPrimary,
            ),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = HevyTheme.typography.body, color = colors.textVeryDim)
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
    val colors = HevyTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HevyTheme.shapes.previewPanel)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.borderControl), HevyTheme.shapes.previewPanel)
            .padding(14.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = HevyTheme.typography.nameInput.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = HevyTheme.typography.nameInput, color = colors.textVeryDim)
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
    val colors = HevyTheme.colors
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
            textStyle = HevyTheme.typography.body.copy(color = colors.textValue),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(text = placeholder, style = HevyTheme.typography.body, color = colors.textVeryDim)
                }
                inner()
            },
        )
    }
}
