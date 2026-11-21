package com.hcworks.madhvadvija.ui.resources

import com.hcworks.madhvadvija.designsystem.Space

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.DvijaText

/**
 * Resources (spec section 4 and 6). Only references that have a verified source are listed here. None is verified
 * yet, so this shows the empty state. No procedure or text is invented in its place.
 */
@Composable
fun ResourcesScreen() {
    Column(
        Modifier.fillMaxWidth().testTag("resources"),
        verticalArrangement = Arrangement.spacedBy(Space.S12),
    ) {
        DvijaText(stringResource(R.string.resources_empty_title), style = MaterialTheme.typography.titleMedium)
        DvijaText(
            stringResource(R.string.resources_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
