package com.pebblify.music.ui.components.categories

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import com.pebblify.music.data.local.HomeFeedColumns
import com.pebblify.music.data.model.Video
import com.pebblify.music.innertube.pages.explore.ExploreSectionKind
import com.pebblify.music.innertube.pages.renderer.FeedItem
import com.pebblify.music.innertube.pages.renderer.FeedShelf
import com.pebblify.music.ui.components.FeedGridLayout
import com.pebblify.music.ui.components.shared.FeedGridSkeleton
import com.pebblify.music.ui.components.shared.PebbleErrorState
import com.pebblify.music.ui.screens.categories.CategoriesUiState

/** One category page in whichever of its three shapes [state] holds, or its skeleton or error. */
@Composable
internal fun CategoryPageBody(
    state: CategoriesUiState,
    shelves: List<FeedShelf>,
    pagingItems: LazyPagingItems<FeedItem>,
    shelfState: LazyGridState,
    gridState: LazyGridState,
    feedLayout: FeedGridLayout,
    columnPreference: HomeFeedColumns,
    onRetry: () -> Unit,
    onVideoClick: (Video) -> Unit,
    onShortClick: (String) -> Unit,
    onPlaylistClick: (String) -> Unit,
    onShelfOpen: (FeedShelf) -> Unit,
) {
    val error = state.error
    when {
        state.isLoading -> {
            FeedGridSkeleton(layout = feedLayout, listMode = state.isListView)
        }

        error != null -> {
            PebbleErrorState(error = error, onRetry = onRetry)
        }

        state.sectionKind == ExploreSectionKind.CHART -> {
            CategoryChartGrid(
                entries = state.chartEntries,
                title = state.chartTitle,
                gridState = gridState,
                feedLayout = feedLayout,
                isListView = state.isListView,
                onVideoClick = onVideoClick,
            )
        }

        state.sectionKind == ExploreSectionKind.GRID -> {
            CategoryPagedGrid(
                pagingItems = pagingItems,
                gridState = gridState,
                feedLayout = feedLayout,
                isListView = state.isListView,
                onVideoClick = onVideoClick,
                onPlaylistClick = onPlaylistClick,
            )
        }

        else -> {
            CategoryShelfPage(
                shelves = shelves,
                isLoading = state.isLoading,
                listState = shelfState,
                columnPreference = columnPreference,
                onVideoClick = onVideoClick,
                onShortClick = onShortClick,
                onPlaylistClick = onPlaylistClick,
                onShelfOpen = onShelfOpen,
            )
        }
    }
}
