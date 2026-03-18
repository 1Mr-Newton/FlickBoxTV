package com.scytheralpha.flickboxtv.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Carousel
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.scytheralpha.flickboxtv.data.model.BannerItem
import com.scytheralpha.flickboxtv.data.model.CategoryItem
import com.scytheralpha.flickboxtv.data.model.ContentItem
import com.scytheralpha.flickboxtv.data.model.HomeData
import com.scytheralpha.flickboxtv.data.model.HomeSection
import com.scytheralpha.flickboxtv.data.model.cdnResize

private const val POSTER_WIDTH = 300
private const val BANNER_WIDTH = 1280
private const val CATEGORY_WIDTH = 400

// ─── Root ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is HomeUiState.Loading -> LoadingScreen()
        is HomeUiState.Error -> ErrorScreen(state.message) { viewModel.loadHome() }
        is HomeUiState.Success -> HomeContent(state.data)
    }
}

// ─── Main content ────────────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HomeContent(data: HomeData) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        data.sections.forEachIndexed { idx, section ->
            when (section) {
                is HomeSection.Banner -> item(
                    key = "banner_$idx",
                    contentType = "banner"
                ) {
                    FeaturedCarousel(section.items)
                }

                is HomeSection.Filter -> item(
                    key = "filter_$idx",
                    contentType = "filter"
                ) {
                    CategoryRow(section.title, section.categories)
                }

                is HomeSection.ContentRow -> item(
                    key = "row_$idx",
                    contentType = "content_rail"
                ) {
                    ContentRail(section.title, section.subjects)
                }

                is HomeSection.Upcoming -> item(
                    key = "upcoming_$idx",
                    contentType = "content_rail"
                ) {
                    ContentRail(section.title, section.items)
                }
            }
        }
    }
}

// ─── Featured carousel ──────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FeaturedCarousel(items: List<BannerItem>) {
    if (items.isEmpty()) return

    Carousel(
        itemCount = items.size,
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
    ) { index ->
        val item = items[index]

        Box(modifier = Modifier.fillMaxSize()) {
            CachedImage(
                url = item.imageUrl.cdnResize(BANNER_WIDTH),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                            startY = 250f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 48.dp, bottom = 48.dp, end = 300.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.rating.isNotBlank() && item.rating != "0") {
                        RatingBadge(item.rating)
                    }
                    if (item.year.isNotBlank()) {
                        Text(
                            item.year,
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    if (item.genre.isNotBlank()) {
                        val genreText = remember(item.genre) { item.genre.replace(",", " · ") }
                        Text(
                            genreText,
                            color = Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ─── Category chips row ─────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryRow(title: String, categories: List<CategoryItem>) {
    Column(modifier = Modifier.padding(start = 48.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(end = 48.dp)
        ) {
            items(
                count = categories.size,
                key = { categories[it].title },
                contentType = { "category" }
            ) { index ->
                CategoryCard(categories[index])
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryCard(cat: CategoryItem) {
    Card(
        onClick = { },
        modifier = Modifier
            .width(150.dp)
            .height(90.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CachedImage(
                url = cat.imageUrl.cdnResize(CATEGORY_WIDTH),
                contentDescription = cat.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
            Text(
                cat.title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }
}

// ─── Content rail (horizontal row of posters) ───────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ContentRail(title: String, items: List<ContentItem>) {
    if (items.isEmpty()) return

    Column {
        Text(
            text = title,
            modifier = Modifier.padding(start = 48.dp),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = items,
                key = { it.subjectId },
                contentType = { "poster" }
            ) { item ->
                PosterCard(item)
            }
        }
    }
}

// ─── Single poster card ─────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PosterCard(item: ContentItem) {
    Column(modifier = Modifier.width(155.dp)) {
        Card(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            scale = CardDefaults.scale(focusedScale = 1.08f),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CachedImage(
                    url = item.coverUrl.cdnResize(POSTER_WIDTH),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (item.imdbRating.isNotBlank() && item.imdbRating != "0") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "★ ${item.imdbRating}",
                            color = Color(0xFFFFD700),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (item.corner.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .background(
                                Color(0xFFE21221).copy(alpha = 0.9f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            item.corner,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (item.genre.isNotBlank()) {
            val genreText = remember(item.genre) { item.genre.replace(",", " · ") }
            Text(
                text = genreText,
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─── Cached image helper ────────────────────────────────────────────────────

@Composable
private fun CachedImage(
    url: String,
    contentDescription: String?,
    contentScale: ContentScale,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val model = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .allowHardware(true)
            .build()
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

// ─── Shared widgets ─────────────────────────────────────────────────────────

@Composable
private fun RatingBadge(rating: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            "★ $rating",
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─── Loading ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val transition = rememberInfiniteTransition(label = "loading")
        val alpha by transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        Text(
            text = "FlickBox",
            style = MaterialTheme.typography.displayMedium,
            color = Color(0xFFE21221).copy(alpha = alpha),
            fontWeight = FontWeight.Bold
        )
    }
}

// ─── Error ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Something went wrong",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(28.dp))
            Card(onClick = onRetry) {
                Text(
                    "Retry",
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
