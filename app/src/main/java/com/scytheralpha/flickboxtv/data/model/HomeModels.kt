package com.scytheralpha.flickboxtv.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class HomeData(
    val sections: List<HomeSection>
)

@Immutable
sealed class HomeSection {
    abstract val title: String
    abstract val position: Int

    @Immutable
    data class Banner(
        override val title: String,
        override val position: Int,
        val items: List<BannerItem>
    ) : HomeSection()

    @Immutable
    data class Filter(
        override val title: String,
        override val position: Int,
        val categories: List<CategoryItem>
    ) : HomeSection()

    @Immutable
    data class ContentRow(
        override val title: String,
        override val position: Int,
        val subjects: List<ContentItem>,
        val detailPath: String
    ) : HomeSection()

    @Immutable
    data class Upcoming(
        override val title: String,
        override val position: Int,
        val items: List<ContentItem>
    ) : HomeSection()
}

@Immutable
data class BannerItem(
    val title: String,
    val imageUrl: String,
    val subjectId: String,
    val subjectType: Int,
    val detailPath: String,
    val genre: String,
    val rating: String,
    val year: String
)

@Immutable
data class ContentItem(
    val subjectId: String,
    val subjectType: Int,
    val title: String,
    val releaseDate: String,
    val duration: Int,
    val genre: String,
    val coverUrl: String,
    val countryName: String,
    val imdbRating: String,
    val hasResource: Boolean,
    val detailPath: String,
    val season: Int,
    val corner: String
)

@Immutable
data class CategoryItem(
    val title: String,
    val query: String,
    val imageUrl: String
)

/** Append CDN resize parameter to keep bandwidth low. */
fun String.cdnResize(width: Int): String =
    if (isBlank()) this else "$this?x-oss-process=image/resize,w_$width"
