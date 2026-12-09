package com.jparkbro.catalog.impl.anime.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.catalog.impl.anime.CatalogAnimeAction
import com.jparkbro.catalog.impl.anime.CatalogAnimeState
import com.jparkbro.core.designsystem.component.AniPickButton
import com.jparkbro.core.designsystem.component.AniPickSectionDivider
import com.jparkbro.core.designsystem.component.AniPickShimmerBox
import com.jparkbro.core.designsystem.model.ButtonSize
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.anime.AnimeDetail

private val WATCH_STATUSES = listOf(
    "WATCHLIST" to "볼 애니",
    "WATCHING" to "보는 중",
    "FINISHED" to "다 본 애니",
)

/** 히어로 배너 + 타이틀 + 시청상태 버튼 - CatalogAnimeScreen LazyColumn의 첫 item. */
internal fun LazyListScope.animeHeroSection(
    state: CatalogAnimeState,
    onAction: (CatalogAnimeAction) -> Unit,
    onBannerImageClick: () -> Unit,
    onCoverImageClick: () -> Unit,
) {
    item {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (state.isLoading) {
                AnimeHeroBannerSkeleton(
                    onBackClick = { onAction(CatalogAnimeAction.OnBackClick) },
                )
                AnimeTitleSectionSkeleton(
                    onShareClick = { onAction(CatalogAnimeAction.OnShareClick) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                AnimeHeroBanner(
                    title = state.animeDetail.title ?: "-",
                    bannerImageUrl = state.animeDetail.bannerImageUrl,
                    coverImageUrl = state.animeDetail.coverImageUrl,
                    onBackClick = { onAction(CatalogAnimeAction.OnBackClick) },
                    onBannerClick = onBannerImageClick,
                    onCoverClick = onCoverImageClick,
                )
                AnimeTitleSection(
                    title = state.animeDetail.title ?: "-",
                    averageRating = state.animeDetail.averageRating ?: "",
                    isLiked = state.animeDetail.isLiked ?: false,
                    onLikeClick = { onAction(CatalogAnimeAction.OnLikeClick) },
                    onShareClick = { onAction(CatalogAnimeAction.OnShareClick) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    yearSeasonRanking = state.animeDetail.yearSeasonRanking,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WATCH_STATUSES.forEach { (status, label) ->
                        val isSelected = state.animeDetail.watchStatus == status
                        AniPickButton(
                            text = label,
                            onClick = { onAction(CatalogAnimeAction.OnWatchStatusClick(status)) },
                            modifier = Modifier.weight(1f),
                            size = ButtonSize.S,
                            backgroundColor = if (isSelected) AniPickTheme.colors.primary else AniPickTheme.colors.backgroundGray,
                            contentColor = if (isSelected) AniPickTheme.colors.white else AniPickTheme.colors.black,
                        )
                    }
                }
                if (state.isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AniPickShimmerBox(modifier = Modifier.width(180.dp).height(20.dp))
                        AniPickShimmerBox(modifier = Modifier.width(72.dp).height(24.dp))
                    }
                } else {
                    AnimeSocialStatRow(
                        socialPhase = state.animeDetail.socialPhase,
                        metric = state.animeDetail.metric,
                        count = state.animeDetail.count,
                    )
                }
            }
            AniPickSectionDivider(
                modifier = Modifier.padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimeHeroSectionPreview() {
    LazyColumn {
        animeHeroSection(
            state = CatalogAnimeState(
                animeDetail = AnimeDetail(
                    animeId = 1L,
                    title = "장송의 프리렌 2기",
                    averageRating = "4.5",
                    isLiked = true,
                    watchStatus = "WATCHING",
                ),
            ),
            onAction = {},
            onBannerImageClick = {},
            onCoverImageClick = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimeHeroSectionLoadingPreview() {
    LazyColumn {
        animeHeroSection(
            state = CatalogAnimeState(isLoading = true),
            onAction = {},
            onBannerImageClick = {},
            onCoverImageClick = {},
        )
    }
}
