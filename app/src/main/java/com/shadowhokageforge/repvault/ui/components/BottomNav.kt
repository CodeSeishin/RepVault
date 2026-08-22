package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

private data class NavItem(val tab: RootTab, val label: String, val shape: Shape, val size: androidx.compose.ui.unit.DpSize)

private val navItems = listOf(
    NavItem(RootTab.HISTORY, "HISTORY", RoundedCornerShape(4.dp), androidx.compose.ui.unit.DpSize(18.dp, 14.dp)),
    NavItem(RootTab.WORKOUT, "WORKOUT", RoundedCornerShape(3.dp), androidx.compose.ui.unit.DpSize(20.dp, 8.dp)),
    NavItem(RootTab.PROFILE, "PROFILE", CircleShape, androidx.compose.ui.unit.DpSize(17.dp, 17.dp)),
)

@Composable
fun RepVaultBottomNav(selected: RootTab, onSelect: (RootTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.navigationSurface),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderDefault))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp)
                .padding(top = 8.dp, bottom = 22.dp),
        ) {
            navItems.forEach { item ->
                val isSelected = item.tab == selected
                val color = if (isSelected) colors.accent else colors.textVeryDim
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            contentDescription = item.label
                            this.selected = isSelected
                        }
                        .clickable { onSelect(item.tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(item.size.width, item.size.height)
                                .clip(item.shape)
                                .background(color),
                        )
                    }
                    Text(
                        text = item.label,
                        style = RepVaultTheme.typography.monoTab,
                        color = color,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                }
            }
        }
    }
}
