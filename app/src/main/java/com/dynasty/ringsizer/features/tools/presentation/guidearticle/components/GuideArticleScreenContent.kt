package com.dynasty.ringsizer.features.tools.presentation.guidearticle.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.features.tools.presentation.guidearticle.state.GuideArticleState

@Composable
fun GuideArticleScreenContent(
    state: GuideArticleState,
    onBackClick: () -> Unit,
    onRelatedClick: (String) -> Unit,
    onMeasureNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (!state.isInitialized) return@Scaffold
        val article = state.article ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GuideArticleTopBar(
                title = stringResource(article.titleRes),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Lead
                Text(
                    text = stringResource(article.leadRes),
                    fontSize = 17.sp,
                    lineHeight = 25.5.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sections
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    article.sections.forEach { section ->
                        GuideArticleSection(section = section)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Related article
                state.relatedArticle?.let { related ->
                    GuideArticleRelated(
                        article = related,
                        onClick = onRelatedClick
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            Button(
                onClick = onMeasureNowClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(R.string.guide_article_measure_now),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}