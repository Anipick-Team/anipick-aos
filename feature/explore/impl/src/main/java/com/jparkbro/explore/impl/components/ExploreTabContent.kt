package com.jparkbro.explore.impl.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.jparkbro.core.designsystem.component.AniPickEmptyState
import com.jparkbro.core.designsystem.component.AniPickLoadMoreIndicator
import com.jparkbro.core.ui.component.AniPickAnimeGridSkeleton
import com.jparkbro.core.ui.component.AniPickAnimeInfiniteGrid
import com.jparkbro.explore.impl.ExploreAction
import com.jparkbro.explore.impl.ExploreState
import com.jparkbro.explore.impl.ExploreTab

/** 애니/커뮤니티 탭 콘텐츠 - ExploreScreen의 탭 분기. */
@Composable
internal fun ColumnScope.ExploreTabContent(
    state: ExploreState,
    onAction: (ExploreAction) -> Unit,
    nestedScrollConnection: NestedScrollConnection,
    gridContentPadding: PaddingValues,
) {
    when (state.tab) {
        ExploreTab.ANIME -> {
            val animeGridState = rememberLazyGridState()

            // 정렬/필터 바뀌면 내용은 완전히 새로 불러오는데 스크롤 위치는 그대로 남아있어서, 이전 스크롤
            // 위치에 새 목록이 겹쳐 보이는 문제가 있었다 - 조건이 바뀔 때마다 맨 위로 되돌린다.
            LaunchedEffect(state.sort, state.year, state.season, state.genres, state.type) {
                animeGridState.scrollToItem(0)
            }

            if (state.isLoading) {
                AniPickAnimeGridSkeleton(
                    modifier = Modifier.weight(1f),
                    itemCount = 18,
                    contentPadding = gridContentPadding,
                )
            } else if (state.animes.isEmpty()) {
                AniPickEmptyState(
                    message = state.error ?: "검색조건에 맞는 결과가 없어요.\n다른 조건으로 검색해보세요.",
                    onRetryClick = state.error?.let { { onAction(ExploreAction.OnRetryClick) } },
                    modifier = Modifier.weight(1f),
                )
            } else {
                AniPickAnimeInfiniteGrid(
                    animes = state.animes,
                    onAnimeClick = { anime -> anime.animeId?.let { onAction(ExploreAction.OnAnimeClick(it)) } },
                    modifier = Modifier
                        .weight(1f)
                        .nestedScroll(nestedScrollConnection),
                    state = animeGridState,
                    onLoadMore = { onAction(ExploreAction.OnLoadMore) },
                    footer = if (state.isLoadingMore) {
                        { item(span = { GridItemSpan(maxLineSpan) }) { AniPickLoadMoreIndicator() } }
                    } else {
                        null
                    },
                    contentPadding = gridContentPadding,
                )
            }
        }

        ExploreTab.COMMUNITY -> ExploreCommunityHome(
            state = state,
            onAction = onAction,
            modifier = Modifier
                .weight(1f)
                .nestedScroll(nestedScrollConnection),
        )
    }
}
