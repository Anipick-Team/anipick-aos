package com.jparkbro.explore.impl.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.component.AniPickLoadMoreIndicator
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.community.CommunityLoungeSeries
import com.jparkbro.core.ui.component.AniPickAnimeCoverImage
import com.jparkbro.core.ui.effect.LoadMoreEffect

/** 커뮤니티 홈 상단 "오늘의 방영작 라운지" - 제목 + 가로 스크롤 시리즈 카드. */
@Composable
internal fun ExploreLoungeSection(
    series: List<CommunityLoungeSeries>,
    isLoadingMore: Boolean,
    onSeriesClick: (CommunityLoungeSeries) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(state = listState, onLoadMore = onLoadMore)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "오늘의 방영작 라운지",
            style = AniPickTheme.typography.h2,
            color = AniPickTheme.colors.black,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(series, key = { it.seriesId }) { item ->
                ExploreLoungeSeriesCard(series = item, onClick = { onSeriesClick(item) })
            }
            if (isLoadingMore) {
                item { AniPickLoadMoreIndicator(modifier = Modifier.width(LOUNGE_CARD_WIDTH)) }
            }
        }
    }
}

/** 라운지 시리즈 카드 - 커버 + 제목(최대 2줄) + "N화 방영 중". */
@Composable
private fun ExploreLoungeSeriesCard(
    series: CommunityLoungeSeries,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(LOUNGE_CARD_WIDTH)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AniPickAnimeCoverImage(
            coverImageUrl = series.coverImageUrl,
            contentDescription = series.title,
            modifier = Modifier.fillMaxWidth(),
        )
        // 1줄 제목이어도 카드 높이가 같도록 2줄 높이를 잡는다.
        Text(
            text = series.title ?: "-",
            style = AniPickTheme.typography.body1,
            color = AniPickTheme.colors.black,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = series.episode?.let { "${it}화 방영 중" } ?: "",
            style = AniPickTheme.typography.caption2,
            color = AniPickTheme.colors.textGray,
            maxLines = 1,
            modifier = Modifier.height(17.dp),
        )
    }
}

private val LOUNGE_CARD_WIDTH = 114.dp

@Preview(showBackground = true)
@Composable
private fun ExploreLoungeSectionPreview() {
    ExploreLoungeSection(
        series = listOf(
            CommunityLoungeSeries(seriesId = 1L, title = "진격의 거인", episode = 5),
            CommunityLoungeSeries(seriesId = 2L, title = "애니제목 애니제목 애니제목 애니제목", episode = 1),
            CommunityLoungeSeries(seriesId = 3L, title = "프리렌: 장송의 프리렌", episode = 12),
            CommunityLoungeSeries(seriesId = 4L, title = "애니제목", episode = null),
        ),
        isLoadingMore = false,
        onSeriesClick = {},
        onLoadMore = {},
    )
}
