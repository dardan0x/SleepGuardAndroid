package com.dardan.sleepguard.feature.briefing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.briefing.BriefingStat

/**
 * One of the recap's numbers, as iOS's compact `StatCard`: its icon, the value on one line, the
 * label in small capitals under it. Read as one element: "7h 30m, Sleep".
 */
@Composable
internal fun BriefingStatCard(stat: BriefingStat, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Column(
        modifier
            .background(palette.bgCard, Radii.card)
            .padding(12.dp)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(painterResource(icon(stat.label)), contentDescription = null, Modifier.size(12.dp), tint = palette.accent)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                valueLine(stat.value).text(),
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
            Text(
                stringResource(label(stat.label)).uppercase(),
                color = palette.textTertiary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
