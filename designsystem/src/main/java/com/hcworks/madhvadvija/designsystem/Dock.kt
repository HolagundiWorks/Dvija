package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role

/** One destination in the dock. */
data class DockItem(val label: Int, val icon: Int, val selected: Boolean, val onClick: () -> Unit)

/**
 * The floating dock: a translucent bar that floats above the content at the bottom of the screen. The selected
 * item has a filled pill. Each item shows its pictogram and its word.
 */
@Composable
fun FloatingDock(items: List<DockItem>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(Space.S16)
            .height(Size.DockHeight)
            .glassSurface(scheme.surface, scheme.outlineVariant)
            .padding(Space.S4),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item -> DockEntry(item, Modifier.weight(Grid.Equal)) }
    }
}

@Composable
private fun DockEntry(item: DockItem, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val tint = if (item.selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxHeight()
            .then(if (item.selected) Modifier.selectedFill(scheme.primaryContainer) else Modifier)
            .clickable(role = Role.Tab, onClick = item.onClick)
            .padding(Space.S4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Pictogram(item.icon, size = Size.IconAction, tint = tint)
        DvijaText(
            stringResource(item.label),
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = Lines.Single,
        )
    }
}
