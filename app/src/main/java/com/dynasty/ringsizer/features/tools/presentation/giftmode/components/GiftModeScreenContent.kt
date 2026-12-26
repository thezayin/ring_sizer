package com.dynasty.ringsizer.features.tools.presentation.giftmode.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.features.tools.presentation.giftmode.state.GiftModeState

@Composable
fun GiftModeScreenContent(
    state: GiftModeState,
    onBackClick: () -> Unit,
    onShowForPicker: () -> Unit,
    onHideForPicker: () -> Unit,
    onForSelected: (String?) -> Unit,
    onMeasureRingClick: () -> Unit,
    onSecretGuideClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (!state.isInitialized) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GiftModeTopBar(onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                GiftModeHeader()

                GiftModeForDropdown(
                    selectedName = state.selectedForName,
                    onClick = onShowForPicker
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GiftModeActionCard(
                        title = stringResource(R.string.gift_mode_measure_own_title),
                        description = stringResource(R.string.gift_mode_measure_own_desc),
                        onClick = onMeasureRingClick
                    )
                    GiftModeActionCard(
                        title = stringResource(R.string.gift_mode_find_secret_title),
                        description = stringResource(R.string.gift_mode_find_secret_desc),
                        onClick = onSecretGuideClick
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                GiftModeNote()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (state.showForPicker) {
        GiftModeForPickerDialog(
            people = state.people,
            selectedForId = state.selectedForId,
            onSelect = onForSelected,
            onDismiss = onHideForPicker
        )
    }
}