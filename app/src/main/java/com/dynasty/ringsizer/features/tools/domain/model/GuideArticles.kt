package com.dynasty.ringsizer.features.tools.domain.model

import androidx.annotation.StringRes
import com.dynasty.ringsizer.R

data class GuideSection(
    @StringRes val headingRes: Int,
    @StringRes val bodyRes: Int
)

data class GuideArticle(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val leadRes: Int,
    val sections: List<GuideSection>,
    val relatedId: String?
)

object GuideArticles {

    const val ID_ACCURATE_SIZE = "getting_accurate_size"
    const val ID_KNUCKLE_FIT = "knuckle_size_fit"
    const val ID_WIDE_BANDS = "wide_bands"
    const val ID_SECRET_SIZE = "secret_size"
    const val ID_RESIZING = "resizing_expect"

    val ALL: List<GuideArticle> = listOf(
        GuideArticle(
            id = ID_ACCURATE_SIZE,
            titleRes = R.string.guide_accurate_size_title,
            leadRes = R.string.guide_accurate_size_lead,
            sections = listOf(
                GuideSection(R.string.guide_accurate_size_1_h, R.string.guide_accurate_size_1_b),
                GuideSection(R.string.guide_accurate_size_2_h, R.string.guide_accurate_size_2_b),
                GuideSection(R.string.guide_accurate_size_3_h, R.string.guide_accurate_size_3_b),
                GuideSection(R.string.guide_accurate_size_4_h, R.string.guide_accurate_size_4_b)
            ),
            relatedId = ID_KNUCKLE_FIT
        ),
        GuideArticle(
            id = ID_KNUCKLE_FIT,
            titleRes = R.string.guide_knuckle_fit_title,
            leadRes = R.string.guide_knuckle_fit_lead,
            sections = listOf(
                GuideSection(R.string.guide_knuckle_fit_1_h, R.string.guide_knuckle_fit_1_b),
                GuideSection(R.string.guide_knuckle_fit_2_h, R.string.guide_knuckle_fit_2_b),
                GuideSection(R.string.guide_knuckle_fit_3_h, R.string.guide_knuckle_fit_3_b),
                GuideSection(R.string.guide_knuckle_fit_4_h, R.string.guide_knuckle_fit_4_b)
            ),
            relatedId = ID_ACCURATE_SIZE
        ),
        GuideArticle(
            id = ID_WIDE_BANDS,
            titleRes = R.string.guide_wide_bands_title,
            leadRes = R.string.guide_wide_bands_lead,
            sections = listOf(
                GuideSection(R.string.guide_wide_bands_1_h, R.string.guide_wide_bands_1_b),
                GuideSection(R.string.guide_wide_bands_2_h, R.string.guide_wide_bands_2_b),
                GuideSection(R.string.guide_wide_bands_3_h, R.string.guide_wide_bands_3_b),
                GuideSection(R.string.guide_wide_bands_4_h, R.string.guide_wide_bands_4_b)
            ),
            relatedId = null
        ),
        GuideArticle(
            id = ID_SECRET_SIZE,
            titleRes = R.string.guide_secret_size_title,
            leadRes = R.string.guide_secret_size_lead,
            sections = listOf(
                GuideSection(R.string.guide_secret_size_1_h, R.string.guide_secret_size_1_b),
                GuideSection(R.string.guide_secret_size_2_h, R.string.guide_secret_size_2_b),
                GuideSection(R.string.guide_secret_size_3_h, R.string.guide_secret_size_3_b),
                GuideSection(R.string.guide_secret_size_4_h, R.string.guide_secret_size_4_b)
            ),
            relatedId = null
        ),
        GuideArticle(
            id = ID_RESIZING,
            titleRes = R.string.guide_resizing_title,
            leadRes = R.string.guide_resizing_lead,
            sections = listOf(
                GuideSection(R.string.guide_resizing_1_h, R.string.guide_resizing_1_b),
                GuideSection(R.string.guide_resizing_2_h, R.string.guide_resizing_2_b),
                GuideSection(R.string.guide_resizing_3_h, R.string.guide_resizing_3_b),
                GuideSection(R.string.guide_resizing_4_h, R.string.guide_resizing_4_b)
            ),
            relatedId = null
        )
    )

    fun byId(id: String): GuideArticle? = ALL.firstOrNull { it.id == id }

    fun relatedOf(article: GuideArticle): GuideArticle? =
        article.relatedId?.let { byId(it) }
}