package com.hcworks.madhvadvija.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.ui.theme.DvijaText

/**
 * Stand-in for destinations that belong to later milestones (M3 to M6). It shows no practice data and no ritual
 * content, so nothing unverified appears before the feature exists.
 */
@Composable
fun PlaceholderScreen(titleRes: Int) {
    Column(Modifier.fillMaxSize().padding(top = 16.dp)) {
        DvijaText(stringResource(titleRes), style = MaterialTheme.typography.headlineSmall)
        DvijaText(
            stringResource(R.string.placeholder_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
