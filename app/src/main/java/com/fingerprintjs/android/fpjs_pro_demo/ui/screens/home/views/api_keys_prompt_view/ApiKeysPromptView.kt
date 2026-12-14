package com.fingerprintjs.android.fpjs_pro_demo.ui.screens.home.views.api_keys_prompt_view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fingerprintjs.android.fpjs_pro_demo.constants.StringConstants
import com.fingerprintjs.android.fpjs_pro_demo.ui.theme.AppTheme
import com.fingerprintjs.android.fpjs_pro_demo.utils.PreviewMultipleConfigurations
import com.fingerprintjs.android.fpjs_pro_demo.utils.ShowPreview

@Composable
fun ApiKeysPromptView(
    modifier: Modifier = Modifier,
    description: String,
    onGoToApiKeysClicked: () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = AppTheme.materialTheme.shapes.medium,
        color = AppTheme.materialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                style = AppTheme.materialTheme.typography.titleLarge,
                text = "Failed to fetch Smart Signals",
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                style = AppTheme.materialTheme.typography.bodyMedium,
                text = description,
                color = AppTheme.materialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.materialTheme.colorScheme.inverseSurface,
                    contentColor = AppTheme.materialTheme.colorScheme.inverseOnSurface,
                ),
                onClick = onGoToApiKeysClicked,
            ) {
                Text(text = "Go to API Keys")
            }
        }
    }
}

@PreviewMultipleConfigurations
@Composable
private fun Preview() {
    ShowPreview {
        ApiKeysPromptView(
            description = StringConstants.INVALID_SECRET_KEY_DESCRIPTION,
            onGoToApiKeysClicked = {},
        )
    }
}
