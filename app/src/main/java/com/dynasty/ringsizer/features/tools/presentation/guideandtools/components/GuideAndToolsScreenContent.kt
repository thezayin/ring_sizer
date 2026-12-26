package com.dynasty.ringsizer.features.tools.presentation.guideandtools.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.features.tools.domain.model.GuideArticles
import com.dynasty.ringsizer.features.tools.presentation.guideandtools.state.GuideAndToolsState

@Composable
fun GuideAndToolsScreenContent(
    state: GuideAndToolsState,
    onBackClick: () -> Unit,
    onGuideClick: (String) -> Unit,
    onConverterClick: () -> Unit,
    onWidthGuideClick: () -> Unit,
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
            GuideAndToolsTopBar(onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                GuideAndToolsSectionHeader(
                    text = stringResource(R.string.guide_and_tools_section_guides)
                )
                GuideArticles.ALL.forEach { article ->
                    GuideAndToolsRow(
                        label = stringResource(article.titleRes),
                        onClick = { onGuideClick(article.id) }
                    )
                }

                GuideAndToolsSectionHeader(
                    text = stringResource(R.string.guide_and_tools_section_tools)
                )
                GuideAndToolsRow(
                    label = stringResource(R.string.converter_title),
                    onClick = onConverterClick
                )
                GuideAndToolsRow(
                    label = stringResource(R.string.width_guide_title),
                    onClick = onWidthGuideClick
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}