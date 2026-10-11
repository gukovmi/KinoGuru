package com.shellwoo.kinoguru.feature.movie.search.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideSubcomposition
import com.bumptech.glide.integration.compose.RequestState
import com.shellwoo.kinoguru.core.ui.ext.getScreenOffset
import com.shellwoo.kinoguru.design.resource.AppTheme
import com.shellwoo.kinoguru.design.resource.permanentLight
import com.shellwoo.kinoguru.design.resource.permanentNegative
import com.shellwoo.kinoguru.design.resource.permanentNeutral
import com.shellwoo.kinoguru.design.resource.permanentPositive
import com.shellwoo.kinoguru.design.uikit.AppBar
import com.shellwoo.kinoguru.feature.movie.search.R
import com.shellwoo.kinoguru.feature.movie.search.domain.entity.MovieSearch
import com.shellwoo.kinoguru.feature.movie.search.presentation.MovieSearchItem
import com.shellwoo.kinoguru.feature.movie.search.presentation.ScreenState
import com.shellwoo.kinoguru.feature.movie.search.presentation.SearchState
import com.shellwoo.kinoguru.shared.movie.BaseUrls.THE_MOVIE_DB_IMAGE
import com.shellwoo.kinoguru.shared.onboarding.ui.TargetRect
import com.valentinilk.shimmer.shimmer

private val PosterWidth = 67.dp
private val PosterHeight = 100.dp
private val MicroSize = 56.dp

@Composable
internal fun MovieSearchScreen(
    state: ScreenState,
    ratingFormatter: (Double?) -> String,
    onQueryChange: (String) -> Unit,
    onMovieClick: (MovieSearchItem.Success) -> Unit,
    onMicroPress: () -> Unit,
    onMicroRelease: () -> Unit,
    onListDrag: () -> Unit,
    onSearchInputBoundsChange: (TargetRect) -> Unit,
) {
    when (state) {
        ScreenState.Initial -> Unit

        is ScreenState.Content -> ContentState(
            query = state.query,
            searchState = state.searchState,
            microAvailable = state.microAvailable,
            ratingFormatter = ratingFormatter,
            onQueryChange = onQueryChange,
            onMovieClick = onMovieClick,
            onMicroPress = onMicroPress,
            onMicroRelease = onMicroRelease,
            onListDrag = onListDrag,
            onSearchInputBoundsChange = { onSearchInputBoundsChange(TargetRect.fromRect(it)) },
        )
    }
}

@Composable
private fun ContentState(
    query: String,
    searchState: SearchState,
    microAvailable: Boolean,
    ratingFormatter: (Double?) -> String,
    onQueryChange: (String) -> Unit,
    onMovieClick: (MovieSearchItem.Success) -> Unit,
    onMicroPress: () -> Unit,
    onMicroRelease: () -> Unit,
    onListDrag: () -> Unit,
    onSearchInputBoundsChange: (Rect) -> Unit,
) {
    val view = LocalView.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppBar(
                text = stringResource(R.string.movie_search_title),
                navigationIconParams = null,
            )

            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .onGloballyPositioned { coordinates ->
                        val bounds = coordinates.boundsInRoot().translate(view.getScreenOffset())
                        onSearchInputBoundsChange(bounds)
                    },
                placeholder = {
                    Text(text = stringResource(R.string.movie_search_input_hint))
                },
            )

            Box(modifier = Modifier.weight(1f)) {
                when (val searchState = searchState) {
                    SearchState.None -> Unit

                    is SearchState.Items -> MovieSearchItems(
                        items = searchState.value,
                        ratingFormatter = ratingFormatter,
                        onMovieClick = onMovieClick,
                        onListDrag = onListDrag,
                    )

                    SearchState.NotFound -> MovieSearchNotFound()
                }
            }
        }

        MicroState(
            available = microAvailable,
            onMicroPress = onMicroPress,
            onMicroRelease = onMicroRelease,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 48.dp, bottom = 48.dp),
        )
    }
}

@Composable
private fun MovieSearchItems(
    items: List<MovieSearchItem>,
    ratingFormatter: (Double?) -> String,
    onMovieClick: (MovieSearchItem.Success) -> Unit,
    onListDrag: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { scrolled ->
            if (scrolled) onListDrag()
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 8.dp),
    ) {
        itemsIndexed(items = items, key = ::itemKey) { _, item ->
            when (item) {
                MovieSearchItem.Loading -> LoadingItem()

                is MovieSearchItem.Success -> SuccessItem(
                    item = item,
                    ratingFormatter = ratingFormatter,
                    onClick = onMovieClick,
                )
            }
        }
    }
}

private fun itemKey(index: Int, item: MovieSearchItem): Any =
    when (item) {
        MovieSearchItem.Loading -> "loading_$index"

        is MovieSearchItem.Success -> item.value.id
    }

@Composable
private fun LoadingItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shimmer()
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .size(PosterWidth, PosterHeight)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            )

            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            )
        }
    }
}

@Composable
private fun SuccessItem(
    item: MovieSearchItem.Success,
    ratingFormatter: (Double?) -> String,
    onClick: (MovieSearchItem.Success) -> Unit,
) {
    val movie = item.value

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(item) }
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .size(PosterWidth, PosterHeight)
        ) {
            Poster(posterPath = movie.posterPath)

            Text(
                text = ratingFormatter(movie.voteAverage),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = permanentLight,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(getRatingBackgroundColor(movie.voteAverage))
                    .padding(horizontal = 4.dp),
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f)
        ) {
            Text(
                text = movie.title.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp),
            )

            Text(
                text = movie.overview.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun Poster(posterPath: String?) {
    if (posterPath == null) {
        PosterPlaceholder()
        return
    }

    GlideSubcomposition(
        modifier = Modifier.fillMaxSize(),
        model = THE_MOVIE_DB_IMAGE + posterPath,
        requestBuilderTransform = { it.thumbnail() },
    ) {
        when (state) {
            RequestState.Failure -> PosterPlaceholder()

            RequestState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shimmer()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            )

            is RequestState.Success -> Image(
                modifier = Modifier.fillMaxSize(),
                contentDescription = null,
                painter = painter,
            )
        }
    }
}

@Composable
private fun PosterPlaceholder() {
    Image(
        painter = painterResource(android.R.drawable.ic_menu_camera),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
    )
}

private fun getRatingBackgroundColor(value: Double?): Color =
    when (value) {
        null -> permanentNeutral
        in 0.1..5.0 -> permanentNegative
        in 7.0..10.0 -> permanentPositive
        else -> permanentNeutral
    }

@Composable
private fun MovieSearchNotFound() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.movie_search_not_found),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )

        Image(
            painter = painterResource(R.drawable.not_found),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun MicroState(
    available: Boolean,
    onMicroPress: () -> Unit,
    onMicroRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .size(MicroSize)
            .clip(CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onMicroPress()
                        tryAwaitRelease()
                        onMicroRelease()
                    },
                )
            },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Icon(
            modifier = Modifier.padding(12.dp),
            painter = painterResource(if (available) R.drawable.micro_on else R.drawable.micro_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@PreviewLightDark
@Composable
private fun MovieSearchScreenPreview() {
    AppTheme {
        Surface {
            MovieSearchScreen(
                state = ScreenState.Content(
                    query = "Batman",
                    microAvailable = true,
                    searchState = SearchState.Items(
                        listOf(
                            MovieSearchItem.Success(
                                MovieSearch(
                                    posterPath = null,
                                    adult = null,
                                    overview = "In his second year of fighting crime, Batman uncovers corruption in Gotham City.",
                                    releaseDate = null,
                                    genreIds = arrayListOf(),
                                    id = 1,
                                    originalTitle = null,
                                    originalLanguage = null,
                                    title = "Batman",
                                    backdropPath = null,
                                    popularity = null,
                                    voteCount = null,
                                    video = null,
                                    voteAverage = 7.8,
                                )
                            ),
                            MovieSearchItem.Loading,
                        )
                    ),
                ),
                ratingFormatter = { it?.toString() ?: "" },
                onQueryChange = {},
                onMovieClick = {},
                onMicroPress = {},
                onMicroRelease = {},
                onListDrag = {},
                onSearchInputBoundsChange = {},
            )
        }
    }
}