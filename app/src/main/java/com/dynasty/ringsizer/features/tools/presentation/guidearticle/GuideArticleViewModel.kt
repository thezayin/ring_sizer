package com.dynasty.ringsizer.features.tools.presentation.guidearticle

import androidx.lifecycle.ViewModel
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.features.tools.domain.model.GuideArticles
import com.dynasty.ringsizer.features.tools.presentation.guidearticle.state.GuideArticleState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GuideArticleViewModel(
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuideArticleState())
    val uiState = _uiState.asStateFlow()

    fun initialize(articleId: String) {
        if (_uiState.value.isInitialized) return

        val article = GuideArticles.byId(articleId)
        if (article == null) {
            _uiState.update { it.copy(isInitialized = true, article = null) }
            return
        }

        _uiState.update {
            it.copy(
                isInitialized = true,
                article = article,
                relatedArticle = GuideArticles.relatedOf(article)
            )
        }

        analytics.logEvent(AnalyticsEvent.ScreenView("guide_article"))
        analytics.logEvent(AnalyticsEvent.GuideArticleOpened(articleId = article.id))
    }
}