package com.example.akseskita.screen.place

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.components.CategoryFilterRow
import com.example.akseskita.components.EmptyState
import com.example.akseskita.components.ErrorState
import com.example.akseskita.components.FacilityFilterSheet
import com.example.akseskita.components.LoadingState
import com.example.akseskita.components.PlaceCard
import com.example.akseskita.components.PlaceFilterActions
import com.example.akseskita.components.PlaceSearchField
import com.example.akseskita.components.SecondaryButton
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.PlaceSortOption
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.PlaceListUiState
import com.example.akseskita.viewmodel.PlaceListViewModel

/** Halaman Jelajahi / Direktori Tempat (tab "Jelajahi" pada bottom navigation). */
@Composable
fun PlaceListScreen(
    onPlaceClick: (String) -> Unit,
    onAddPlaceClick: () -> Unit,
    viewModel: PlaceListViewModel = viewModel(factory = PlaceListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlaceListContent(
        state = state,
        actions = PlaceListActions(
            onPlaceClick = onPlaceClick,
            onAddPlaceClick = onAddPlaceClick,
            onSearchTextChange = viewModel::onSearchTextChange,
            onSearchSubmit = viewModel::onSearchSubmit,
            onClearSearch = viewModel::clearSearch,
            onCategorySelected = viewModel::onCategorySelected,
            onFacilitiesApplied = viewModel::onFacilitiesApplied,
            onSortSelected = viewModel::onSortSelected,
            onClearAllCriteria = viewModel::clearAllCriteria,
            onRefresh = viewModel::refresh,
            onRetry = viewModel::retry,
            onLoadMore = viewModel::loadNextPage,
            onRetryLoadMore = viewModel::retryLoadMore,
            onTransientMessageShown = viewModel::onTransientMessageShown
        )
    )
}

data class PlaceListActions(
    val onPlaceClick: (String) -> Unit,
    val onAddPlaceClick: () -> Unit,
    val onSearchTextChange: (String) -> Unit,
    val onSearchSubmit: () -> Unit,
    val onClearSearch: () -> Unit,
    val onCategorySelected: (PlaceCategory?) -> Unit,
    val onFacilitiesApplied: (Set<FacilityType>) -> Unit,
    val onSortSelected: (PlaceSortOption) -> Unit,
    val onClearAllCriteria: () -> Unit,
    val onRefresh: () -> Unit,
    val onRetry: () -> Unit,
    val onLoadMore: () -> Unit,
    val onRetryLoadMore: () -> Unit,
    val onTransientMessageShown: () -> Unit
)

/** Versi tanpa ViewModel (dipakai juga oleh @Preview). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceListContent(state: PlaceListUiState, actions: PlaceListActions) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var showFacilitySheet by rememberSaveable { mutableStateOf(false) }
    val currentOnLoadMore by rememberUpdatedState(actions.onLoadMore)

    LaunchedEffect(state.transientMessage) {
        val message = state.transientMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        actions.onTransientMessageShown()
    }

    // Pagination: minta halaman berikutnya saat item terakhir hampir terlihat.
    // ViewModel mengabaikan panggilan ganda sehingga tidak ada request berulang.
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: -1) to info.totalItemsCount
        }.collect { (lastVisible, total) ->
            if (total > 0 && lastVisible >= total - LOAD_MORE_THRESHOLD) currentOnLoadMore()
        }
    }

    Scaffold(
        containerColor = AkBackground,
        // Inset sistem sudah ditangani Scaffold utama di AppNavigation.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = actions.onAddPlaceClick,
                containerColor = AkPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Tambah Tempat", style = MaterialTheme.typography.labelLarge) }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = actions.onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = Dimens.SpaceLg, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
            ) {
                item(key = "header", contentType = "header") { ListHeader() }
                item(key = "search", contentType = "search") {
                    PlaceSearchField(
                        value = state.searchText,
                        onValueChange = actions.onSearchTextChange,
                        onSearch = actions.onSearchSubmit,
                        onClear = actions.onClearSearch,
                        modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)
                    )
                }
                item(key = "filters", contentType = "filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                        CategoryFilterRow(
                            selected = state.selectedCategory,
                            onSelected = actions.onCategorySelected
                        )
                        PlaceFilterActions(
                            selectedFacilities = state.selectedFacilities,
                            sort = state.sort,
                            onOpenFacilityFilter = { showFacilitySheet = true },
                            onSortSelected = actions.onSortSelected,
                            modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)
                        )
                    }
                }
                item(key = "summary", contentType = "summary") {
                    ResultSummary(state = state, onClearAll = actions.onClearAllCriteria)
                }

                when {
                    state.isInitialLoading -> item(key = "loading", contentType = "state") {
                        LoadingState(
                            message = "Memuat daftar tempat…",
                            modifier = Modifier.fillParentMaxHeight(0.5f)
                        )
                    }
                    state.errorMessage != null -> item(key = "error", contentType = "state") {
                        ErrorState(
                            title = "Daftar tempat gagal dimuat",
                            message = state.errorMessage,
                            onRetry = actions.onRetry,
                            modifier = Modifier.fillParentMaxHeight(0.55f)
                        )
                    }
                    state.places.isEmpty() -> item(key = "empty", contentType = "state") {
                        if (state.hasActiveCriteria) {
                            EmptyState(
                                title = "Tempat tidak ditemukan",
                                message = "Coba kata kunci lain atau kurangi filter yang dipilih.",
                                icon = Icons.Outlined.SearchOff,
                                actionLabel = "Reset pencarian dan filter",
                                onAction = actions.onClearAllCriteria,
                                modifier = Modifier.fillParentMaxHeight(0.55f)
                            )
                        } else {
                            EmptyState(
                                title = "Belum ada tempat",
                                message = "Jadilah yang pertama membagikan informasi aksesibilitas tempat di sekitarmu.",
                                icon = Icons.Outlined.AddLocationAlt,
                                actionLabel = "Tambah tempat",
                                onAction = actions.onAddPlaceClick,
                                modifier = Modifier.fillParentMaxHeight(0.55f)
                            )
                        }
                    }
                    else -> {
                        items(items = state.places, key = { it.id }, contentType = { "place" }) { place ->
                            PlaceCard(
                                place = place,
                                onClick = { actions.onPlaceClick(place.id) },
                                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)
                            )
                        }
                        item(key = "footer", contentType = "footer") {
                            ListFooter(state = state, onRetry = actions.onRetryLoadMore)
                        }
                    }
                }
            }
        }
    }

    if (showFacilitySheet) {
        FacilityFilterSheet(
            initialSelection = state.selectedFacilities,
            onApply = {
                showFacilitySheet = false
                actions.onFacilitiesApplied(it)
            },
            onDismiss = { showFacilitySheet = false }
        )
    }
}

@Composable
private fun ListHeader() {
    Column(modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)) {
        Text(
            text = "Jelajahi Tempat",
            style = MaterialTheme.typography.headlineMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.size(Dimens.SpaceXs))
        Text(
            text = "Temukan tempat umum beserta informasi fasilitas aksesibilitasnya, atau bagikan tempat yang kamu ketahui.",
            style = MaterialTheme.typography.bodyMedium,
            color = AkTextSecondary
        )
    }
}

@Composable
private fun ResultSummary(state: PlaceListUiState, onClearAll: () -> Unit) {
    val total = state.totalCount
    val text = when {
        state.isInitialLoading || state.errorMessage != null -> ""
        total == null -> "${state.places.size} tempat ditampilkan"
        state.hasActiveCriteria -> "$total tempat ditemukan"
        else -> "$total tempat tersedia"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.MinTouchTarget)
            .padding(horizontal = Dimens.ScreenPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = AkTextSecondary,
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (state.hasActiveCriteria) {
            TextButton(onClick = onClearAll) { Text("Reset filter") }
        }
    }
}

@Composable
private fun ListFooter(state: PlaceListUiState, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceSm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        when {
            state.isLoadingMore -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(color = AkPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Dimens.SpaceSm))
                Text("Memuat tempat lainnya…", style = MaterialTheme.typography.bodyMedium, color = AkTextSecondary)
            }
            state.loadMoreError != null -> {
                Text(
                    text = state.loadMoreError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AkTextSecondary,
                    textAlign = TextAlign.Center
                )
                SecondaryButton(text = "Coba lagi", onClick = onRetry)
            }
            state.endReached -> Text(
                text = "Semua tempat sudah ditampilkan.",
                style = MaterialTheme.typography.bodySmall,
                color = AkTextSecondary
            )
        }
    }
}

private const val LOAD_MORE_THRESHOLD = 3

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun PlaceListEmptyPreview() {
    AksesKitaTheme {
        PlaceListContent(
            state = PlaceListUiState(isInitialLoading = false, totalCount = 0),
            actions = PlaceListActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
        )
    }
}
