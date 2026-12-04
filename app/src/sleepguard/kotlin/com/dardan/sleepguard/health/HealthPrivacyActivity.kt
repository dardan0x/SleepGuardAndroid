package com.dardan.sleepguard.health

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.Brand
import com.dardan.sleepguard.R
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/**
 * What the app does with health data, opened by Health Connect from its permission screen and
 * its app settings (it requires one: ADR 0015). Static text; exported for Health Connect only.
 */
class HealthPrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            SleepGuardTheme(Brand.configuration.palette) {
                val palette = SleepGuardTheme.palette
                val appName = stringResource(R.string.app_name)
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(palette.bgPrimary)
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.health_privacy_title, appName),
                        Modifier.semantics { heading() },
                        color = palette.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.health_privacy_body, appName), color = palette.textSecondary)
                    TextButton(onClick = ::finish) {
                        Text(stringResource(R.string.health_privacy_close), color = palette.accent)
                    }
                }
            }
        }
    }
}
