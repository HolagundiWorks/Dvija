package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/** Primary item action (for example Mark done). 48 dp touch target. The description is read by screen readers. */
@Composable
fun FilledItemIcon(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        shape = Radius.Shape,
        modifier = modifier.size(Size.TouchTarget).let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        Icon(painterResource(icon), contentDescription = description, modifier = Modifier.size(Size.IconAction))
    }
}

/** Secondary item action (for example Undo, Excuse, or a count). 48 dp touch target. */
@Composable
fun OutlinedItemIcon(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier,
) {
    OutlinedIconButton(
        onClick = onClick,
        shape = Radius.Shape,
        modifier = modifier.size(Size.TouchTarget).let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        Icon(painterResource(icon), contentDescription = description, modifier = Modifier.size(Size.IconAction))
    }
}
