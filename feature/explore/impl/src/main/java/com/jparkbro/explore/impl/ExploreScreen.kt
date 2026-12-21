package com.jparkbro.explore.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jparkbro.core.designsystem.component.AniPickShellTopAppBar
import com.jparkbro.core.designsystem.extension.modifier.BottomEdgeShadowClearance
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.community.CommunityBoard
import com.jparkbro.core.model.community.CommunityLoungeSeries
import com.jparkbro.core.model.community.CommunityPost
import com.jparkbro.core.model.metadata.FilterType
import com.jparkbro.core.ui.component.AniPickAnimeFilterBottomSheet
import com.jparkbro.core.ui.component.toAnimeFilterTab
import com.jparkbro.core.ui.effect.CollapsibleHeader
import com.jparkbro.core.ui.effect.rememberCollapsibleHeaderState
import com.jparkbro.explore.impl.components.ExploreFilterHeader
import com.jparkbro.explore.impl.components.ExploreTabContent
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ExploreRoot(
    bottomNavigation: @Composable () -> Unit,
    onNavigateToAnimeDetail: (Long) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCommunity: (CommunityBoard) -> Unit,
    onNavigateToCommunityPost: (Long) -> Unit,
    viewModel: ExploreViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ExploreScreen(
        state = state,
        bottomNavigation = bottomNavigation,
        onAction = { action ->
            when (action) {
                is ExploreAction.Navigation -> when (action) {
                    ExploreAction.OnSearchClick -> onNavigateToSearch()
                    is ExploreAction.OnAnimeClick -> onNavigateToAnimeDetail(action.animeId)
                    is ExploreAction.OnLoungeSeriesClick -> onNavigateToCommunity(
                        CommunityBoard(
                            seriesId = action.series.seriesId,
                            hasBoard = true,
                            title = action.series.title,
                            coverImageUrl = action.series.coverImageUrl,
                        )
                    )
                    is ExploreAction.OnFeedPostClick -> onNavigateToCommunityPost(action.postId)
                }
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
private fun ExploreScreen(
    state: ExploreState,
    bottomNavigation: @Composable () -> Unit,
    onAction: (ExploreAction) -> Unit,
) {
    val filterHeaderState = rememberCollapsibleHeaderState()
    val gridContentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp)

    Scaffold(
        topBar = {
            AniPickShellTopAppBar(
                onSearchClick = { onAction(ExploreAction.OnSearchClick) }
            )
        },
        bottomBar = bottomNavigation,
        containerColor = AniPickTheme.colors.white
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(top = BottomEdgeShadowClearance),
        ) {
            CollapsibleHeader(state = filterHeaderState) {
                ExploreFilterHeader(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier.background(AniPickTheme.colors.white)
                )
            }

            ExploreTabContent(
                state = state,
                onAction = onAction,
                nestedScrollConnection = filterHeaderState.nestedScrollConnection,
                gridContentPadding = gridContentPadding,
            )
        }
    }

    state.activeFilterSheet?.let { filterType ->
        AniPickAnimeFilterBottomSheet(
            years = state.metadata.seasonYears ?: emptyList(),
            seasons = state.metadata.seasons ?: emptyList(),
            genres = state.metadata.genres ?: emptyList(),
            types = state.metadata.types ?: emptyList(),
            initialYear = state.year,
            initialSeason = state.season,
            initialGenre = null,
            initialType = state.type,
            initialTab = filterType.toAnimeFilterTab(),
            showYearSeasonTab = true,
            showGenreTab = true,
            showTypeTab = true,
            isMetadataError = state.isMetadataError,
            onMetadataRetryClick = { onAction(ExploreAction.OnMetadataRetryClick) },
            allowMultipleGenres = true,
            initialGenres = state.genres,
            initialGenreMatchType = state.genreOp,
            onConfirm = { year, season, _, type, genres, genreMatchType ->
                onAction(ExploreAction.OnFilterConfirm(year, season, genres, genreMatchType, type))
            },
            onDismissRequest = { onAction(ExploreAction.OnFilterSheetDismiss) },
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun ExploreScreenPreview() {
    ExploreScreen(
        state = ExploreState(),
        bottomNavigation = {},
        onAction = {},
    )
}

@Composable
@Preview(showBackground = true)
private fun ExploreScreenMetadataErrorPreview() {
    ExploreScreen(
        state = ExploreState(isMetadataError = true, activeFilterSheet = FilterType.GENRE),
        bottomNavigation = {},
        onAction = {},
    )
}

@Composable
@Preview(showBackground = true)
private fun ExploreScreenCommunityTabPreview() {
    ExploreScreen(
        state = ExploreState(
            tab = ExploreTab.COMMUNITY,
            loungeSeries = listOf(
                CommunityLoungeSeries(seriesId = 1L, title = "진격의 거인", episode = 5),
                CommunityLoungeSeries(seriesId = 2L, title = "프리렌: 장송의 여행", episode = 3),
            ),
            feedPosts = listOf(
                CommunityPost(
                    postId = 1L,
                    seriesTitle = "진격의 거인",
                    nickname = "anipick_9fk2",
                    title = "이번 화 작화 미쳤다",
                    content = "내용내용내용...",
                    createdAt = "2025. 08. 27",
                ),
            ),
        ),
        bottomNavigation = {},
        onAction = {},
    )
}

@Composable
@Preview(showBackground = true)
private fun ExploreScreenCommunityTabErrorPreview() {
    ExploreScreen(
        state = ExploreState(tab = ExploreTab.COMMUNITY, feedError = "네트워크 연결을 확인해주세요."),
        bottomNavigation = {},
        onAction = {},
    )
}
