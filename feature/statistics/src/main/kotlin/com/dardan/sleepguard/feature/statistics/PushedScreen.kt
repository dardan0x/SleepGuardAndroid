package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dardan.sleepguard.core.designsystem.BackBar
import com.dardan.sleepguard.core.designsystem.Spacing

/**
 * The frame of a screen opened from the dashboard: Back and [title], then a
 * spinner while [loading], else [content] in a scrolling column.
 */
@Composable
internal fun PushedScreen(
    title: String,
    onBack: () -> Unit,
    loading: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        BackBar(title, onBack)
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
                content = content
            )
        }
    }
}
