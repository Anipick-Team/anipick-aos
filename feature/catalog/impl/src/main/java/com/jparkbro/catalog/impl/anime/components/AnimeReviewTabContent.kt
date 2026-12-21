package com.jparkbro.catalog.impl.anime.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.component.AniPickButton
import com.jparkbro.core.designsystem.component.AniPickEmptyState
import com.jparkbro.core.designsystem.component.AniPickLoadMoreIndicator
import com.jparkbro.core.designsystem.component.AniPickRatingBox
import com.jparkbro.core.designsystem.component.AniPickSectionDivider
import com.jparkbro.core.designsystem.component.AniPickSwitch
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.anime.GlobalRating
import com.jparkbro.core.model.review.Review
import com.jparkbro.core.model.review.ReviewSort
import com.jparkbro.core.ui.component.AniPickReviewCard
import com.jparkbro.core.ui.component.AniPickReviewSortDropdown

/** "리뷰" 탭 콘텐츠 - 글로벌 평점 + 내 리뷰 + 필터(스포일러 포함 여부)/정렬 헤더 + 목록. */
internal fun LazyListScope.animeReviewTabContent(
    globalRatings: List<GlobalRating>,
    myReview: Review,
    myReviewDraftRating: Float?,
    isMyReviewRatingSubmitting: Boolean,
    reviewCount: Int,
    reviews: List<Review>,
    isReviewsLoading: Boolean,
    isLoadingMoreReviews: Boolean,
    reviewSort: ReviewSort,
    onReviewSortChanged: (ReviewSort) -> Unit,
    showSpoilerReviews: Boolean,
    onSpoilerToggle: (Boolean) -> Unit,
    onWriteReviewClick: () -> Unit,
    onMyReviewRatingChange: (Float) -> Unit,
    onMyReviewRatingSubmitClick: () -> Unit,
    onReviewLikeClick: (Long) -> Unit,
    onReviewEditClick: () -> Unit,
    onReviewDeleteClick: (Long) -> Unit,
    onReviewReportClick: (Long) -> Unit,
    onReviewBlockClick: (Long) -> Unit,
) {
    item {
        AnimeGlobalRatingSection(
            ratings = globalRatings,
            modifier = Modifier.padding(top = 20.dp),
        )
    }
    item {
        MyRatingSummary(
            review = myReview,
            draftRating = myReviewDraftRating,
            isSubmitting = isMyReviewRatingSubmitting,
            onRatingChange = onMyReviewRatingChange,
            onSubmitClick = onMyReviewRatingSubmitClick,
            onWriteReviewClick = onWriteReviewClick,
        )
    }
    // 구분선은 패딩 없는 별도 item으로 분리
    item {
        AniPickSectionDivider(modifier = Modifier.fillMaxWidth())
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AniPickTheme.colors.white)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "리뷰",
                    style = AniPickTheme.typography.h1,
                    color = AniPickTheme.colors.black,
                )
                Text(
                    text = "${reviewCount}개",
                    style = AniPickTheme.typography.caption1,
                    color = AniPickTheme.colors.textGray,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "스포일러",
                    style = AniPickTheme.typography.body2,
                    color = AniPickTheme.colors.primary,
                )
                AniPickSwitch(
                    checked = showSpoilerReviews,
                    onCheckedChange = onSpoilerToggle,
                )
            }
        }
    }

    // 상세 리뷰를 썼으면 목록 맨 위에 내 리뷰를 한 번 더 보여준다.
    if (myReview.content != null) {
        item {
            AniPickReviewCard(
                review = myReview,
                showAnimeHeader = false,
                title = "내 리뷰",
                onLikeClick = { myReview.reviewId?.let(onReviewLikeClick) },
                onEditClick = onReviewEditClick,
                onDeleteClick = { myReview.reviewId?.let(onReviewDeleteClick) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AniPickTheme.colors.white)
                    .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                    .border(width = 2.dp, color = AniPickTheme.colors.lightGray, shape = RoundedCornerShape(8.dp)),
            )
        }
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AniPickTheme.colors.backgroundGray)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            AniPickReviewSortDropdown(
                selected = reviewSort,
                onSortSelected = onReviewSortChanged,
            )
        }
    }

    when {
        isReviewsLoading -> item {
            AniPickLoadMoreIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AniPickTheme.colors.backgroundGray),
            )
        }
        reviews.isEmpty() -> item {
            AniPickEmptyState(
                message = "아직 작성된 리뷰가 없습니다.",
                modifier = Modifier
                    .fillParentMaxHeight(0.6f)
                    .background(AniPickTheme.colors.backgroundGray),
            )
        }
        else -> {
            itemsIndexed(reviews, key = { index, item -> "$index-${item.reviewId}" }) { _, review ->
                AniPickReviewCard(
                    review = review,
                    showAnimeHeader = false,
                    onLikeClick = { review.reviewId?.let(onReviewLikeClick) },
                    onEditClick = onReviewEditClick,
                    onDeleteClick = { review.reviewId?.let(onReviewDeleteClick) },
                    onReportClick = { review.reviewId?.let(onReviewReportClick) },
                    onBlockClick = { review.userId?.let(onReviewBlockClick) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AniPickTheme.colors.backgroundGray)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            if (isLoadingMoreReviews) {
                item {
                    AniPickLoadMoreIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AniPickTheme.colors.backgroundGray),
                    )
                }
            }
            item {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(AniPickTheme.colors.backgroundGray),
                )
            }
        }
    }
}

/** 내 별점 입력 - 별점 박스 아래 "별점 남기기"(누를 때만 저장 API 호출) + 상세 리뷰 작성/수정 버튼.
 *  상세 리뷰를 이미 썼어도 이 영역은 그대로 두고, 리뷰 카드는 아래 리뷰 목록 맨 위에 따로 보여준다. */
@Composable
private fun MyRatingSummary(
    review: Review,
    draftRating: Float?,
    isSubmitting: Boolean,
    onRatingChange: (Float) -> Unit,
    onSubmitClick: () -> Unit,
    onWriteReviewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val savedRating = review.rating ?: 0f
    // 저장된 값과 달라야 남길 수 있다. 리뷰가 없는데 0점이면 부를 API가 없어 막는다.
    val canSubmit = draftRating != null &&
        draftRating != savedRating &&
        !(review.reviewId == null && draftRating <= 0f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        AniPickRatingBox(
            rating = draftRating ?: review.rating,
            onRatingChange = onRatingChange,
            horizontal = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AniPickButton(
                text = "별점 남기기",
                onClick = onSubmitClick,
                modifier = Modifier.weight(1f),
                enabled = canSubmit,
                isLoading = isSubmitting,
            )
            AniPickButton(
                text = if (review.content != null) "수정하기" else "상세 리뷰 작성하기",
                onClick = onWriteReviewClick,
                modifier = Modifier.weight(1f),
                enabled = savedRating > 0f,
            )
        }
    }
}

private val PREVIEW_MY_REVIEW = Review(
    reviewId = 100L,
    userId = 1L,
    content = "작화와 연출이 정말 좋았어요. 1기보다 더 몰입해서 봤습니다.",
    nickname = "나",
    createdAt = "2026-08-01",
    rating = 4.5f,
    likeCount = 3,
    isLiked = false,
    isMine = true,
    isSpoiler = false,
)

private val PREVIEW_REVIEWS = listOf(
    Review(
        reviewId = 1L,
        userId = 2L,
        content = "잔잔하지만 여운이 오래 남는 작품. 음악도 좋아요.",
        nickname = "프리렌덕후",
        createdAt = "2026-08-01",
        rating = 5f,
        likeCount = 12,
        isLiked = true,
        isMine = false,
        isSpoiler = false,
    ),
    Review(
        reviewId = 2L,
        userId = 3L,
        content = "마지막 화에서 힘멜의 회상 장면이 나올 때 울었습니다.",
        nickname = "애니러버",
        createdAt = "2026-07-28",
        rating = 4f,
        likeCount = 4,
        isLiked = false,
        isMine = false,
        isSpoiler = true,
    ),
)

@Composable
private fun AnimeReviewTabContentPreviewTemplate(
    myReview: Review,
    reviews: List<Review>,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        animeReviewTabContent(
            globalRatings = listOf(
                GlobalRating(sourceKey = "imdb", score = 8.6, maxScore = 10.0),
                GlobalRating(sourceKey = "myanimelist", score = 8.55, maxScore = 10.0),
                GlobalRating(sourceKey = "anilist", score = 8.4, maxScore = 10.0),
                GlobalRating(sourceKey = "ann", score = null, maxScore = null),
                GlobalRating(sourceKey = "laftel", score = null, maxScore = null),
            ),
            myReview = myReview,
            myReviewDraftRating = null,
            isMyReviewRatingSubmitting = false,
            reviewCount = reviews.size,
            reviews = reviews,
            isReviewsLoading = false,
            isLoadingMoreReviews = false,
            reviewSort = ReviewSort.LATEST,
            onReviewSortChanged = {},
            showSpoilerReviews = true,
            onSpoilerToggle = {},
            onWriteReviewClick = {},
            onMyReviewRatingChange = {},
            onMyReviewRatingSubmitClick = {},
            onReviewLikeClick = {},
            onReviewEditClick = {},
            onReviewDeleteClick = {},
            onReviewReportClick = {},
            onReviewBlockClick = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimeReviewTabContentPreview() {
    AnimeReviewTabContentPreviewTemplate(
        myReview = PREVIEW_MY_REVIEW,
        reviews = PREVIEW_REVIEWS,
    )
}

@Composable
@Preview(showBackground = true)
private fun AnimeReviewTabContentNoMyReviewPreview() {
    AnimeReviewTabContentPreviewTemplate(
        myReview = Review(rating = 3.5f),
        reviews = PREVIEW_REVIEWS,
    )
}

@Composable
@Preview(showBackground = true)
private fun AnimeReviewTabContentEmptyPreview() {
    AnimeReviewTabContentPreviewTemplate(
        myReview = Review(),
        reviews = emptyList(),
    )
}
