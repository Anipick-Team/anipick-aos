package com.jparkbro.explore.impl.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.component.AniPickEmptyState
import com.jparkbro.core.designsystem.component.AniPickLoadMoreIndicator
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.community.CommunityFeedType
import com.jparkbro.core.model.community.CommunityLoungeSeries
import com.jparkbro.core.model.community.CommunityPost
import com.jparkbro.core.ui.effect.LoadMoreEffect
import com.jparkbro.explore.impl.ExploreAction
import com.jparkbro.explore.impl.ExploreState

private val FEED_TYPE_OPTIONS = listOf(
    CommunityFeedType.ALL to "전체",
    CommunityFeedType.WATCHING to "시청중인 애니",
    CommunityFeedType.POPULAR to "실시간 인기",
)

/** 커뮤니티 탭 홈(검색어 없음) - 오늘의 방영작 라운지 + 피드 종류 칩 + 피드 게시글 목록. */
@Composable
internal fun ExploreCommunityHome(
    state: ExploreState,
    onAction: (ExploreAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(state = listState, onLoadMore = { onAction(ExploreAction.OnFeedLoadMore) })
    val sectionBackground = AniPickTheme.colors.backgroundGray
    val sectionModifier = Modifier
        .fillMaxWidth()
        .background(sectionBackground)
        .padding(horizontal = 20.dp)

    LazyColumn(
        state = listState,
        modifier = modifier,
    ) {
        // 라운지는 비었거나 실패하면 섹션째 숨긴다.
        if (state.loungeSeries.isNotEmpty()) {
            item(key = "lounge") {
                ExploreLoungeSection(
                    series = state.loungeSeries,
                    isLoadingMore = state.isLoungeLoadingMore,
                    onSeriesClick = { onAction(ExploreAction.OnLoungeSeriesClick(it)) },
                    onLoadMore = { onAction(ExploreAction.OnLoungeLoadMore) },
                )
                Spacer(modifier = Modifier.height(50.dp))
            }
        }

        item(key = "feedTypes") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AniPickTheme.colors.backgroundGray)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FEED_TYPE_OPTIONS.forEach { (type, label) ->
                    FeedTypeChip(
                        text = label,
                        isSelected = state.feedType == type,
                        onClick = { onAction(ExploreAction.OnFeedTypeSelected(type)) },
                    )
                }
            }
        }

        when {
            state.isFeedLoading -> item(key = "feedLoading") {
                AniPickLoadMoreIndicator(modifier = sectionModifier.padding(vertical = 40.dp))
            }

            state.feedPosts.isEmpty() -> item(key = "feedEmpty") {
                AniPickEmptyState(
                    message = state.feedError ?: "아직 게시글이 없어요.",
                    onRetryClick = state.feedError?.let { { onAction(ExploreAction.OnFeedRetryClick) } },
                    modifier = sectionModifier.padding(vertical = 40.dp),
                )
            }

            else -> {
                items(state.feedPosts, key = { it.postId }) { post ->
                    ExploreFeedPostItem(
                        post = post,
                        onClick = { onAction(ExploreAction.OnFeedPostClick(post.postId)) },
                        modifier = sectionModifier.padding(bottom = 16.dp),
                    )
                }
                if (state.isFeedLoadingMore) {
                    item(key = "feedLoadingMore") { AniPickLoadMoreIndicator(modifier = sectionModifier) }
                }
            }
        }
    }
}

/** 피드 종류 칩 - 선택되면 primary 배경/흰 글자, 아니면 회색 배경/검은 글자. */
@Composable
private fun FeedTypeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = AniPickTheme.typography.body2,
        color = if (isSelected) AniPickTheme.colors.white else AniPickTheme.colors.black,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) AniPickTheme.colors.primary else AniPickTheme.colors.backgroundGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ExploreCommunityHomePreview() {
    ExploreCommunityHome(
        state = ExploreState(
            loungeSeries = listOf(
                CommunityLoungeSeries(seriesId = 1L, title = "진격의 거인", episode = 5),
                CommunityLoungeSeries(seriesId = 2L, title = "애니제목 애니제목 애니제목", episode = 1),
                CommunityLoungeSeries(seriesId = 3L, title = "애니제목", episode = 3),
            ),
            feedPosts = listOf(
                CommunityPost(
                    postId = 1L,
                    seriesTitle = "진격의 거인",
                    nickname = "anipick_9fk2",
                    title = "이번 화 작화 미쳤다",
                    content = "내용내용내용...",
                    isSpoiler = true,
                    createdAt = "2025. 08. 27",
                ),
                CommunityPost(
                    postId = 2L,
                    seriesTitle = "그럭저럭 긴 애니제목",
                    nickname = "anipick_x2k3",
                    title = "제목",
                    content = "내용내용내용내용내용내용...",
                    thumbnailImageUrl = "",
                    imageCount = 3,
                    createdAt = "2025. 04. 03",
                ),
            ),
        ),
        onAction = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun ExploreCommunityHomeErrorPreview() {
    ExploreCommunityHome(
        state = ExploreState(feedError = "네트워크 연결을 확인해주세요."),
        onAction = {},
    )
}
