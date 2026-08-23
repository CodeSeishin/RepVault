package com.shadowhokageforge.repvault.ui.editprofile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun EditProfileRoute(onDone: () -> Unit, onCancel: () -> Unit) {
    val viewModel = appViewModel { it.editProfileViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    EditProfileScreen(
        state = state,
        onNameChange = viewModel::setName,
        onAgeChange = viewModel::setAge,
        onHeightChange = viewModel::setHeight,
        onCancel = onCancel,
        onSave = { scope.launch { viewModel.save(); onDone() } },
    )
}

@Composable
fun EditProfileScreen(
    state: EditProfileUiState,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = "Edit Profile",
            onLeftClick = onCancel,
            leftText = "Cancel",
            onRightClick = onSave,
            rightText = "Save",
            rightEnabled = state.canSave,
        )
        if (!state.loaded) return@Column
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item { ProfileField(label = "Name", value = state.name, onValueChange = onNameChange, placeholder = "Your name") }
            item {
                ProfileField(
                    label = "Age", value = state.age, onValueChange = onAgeChange,
                    placeholder = "Years", keyboardType = KeyboardType.Number,
                )
            }
            item {
                ProfileField(
                    label = "Height", value = state.height, onValueChange = onHeightChange,
                    placeholder = "cm", keyboardType = KeyboardType.Decimal,
                )
            }
        }
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val colors = RepVaultTheme.colors
    Column {
        SectionLabel(text = label, modifier = Modifier.padding(bottom = 8.dp))
        Box(
            modifier = Modifier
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
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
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
}
