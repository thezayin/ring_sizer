package com.dynasty.ringsizer.features.tools.presentation.guidearticle.state

import com.dynasty.ringsizer.features.tools.domain.model.GuideArticle

data class GuideArticleState(
    val isInitialized: Boolean = false,
    val article: GuideArticle? = null,
    val relatedArticle: GuideArticle? = null
)