package com.jparkbro.catalog.impl.anime.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.icon.StarFilled
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.anime.GlobalRating

/** 출처 키별 표시 이름과 보조 설명 - 여기 없는 키는 키 값을 그대로 이름으로 쓴다. */
private val SOURCE_LABELS = mapOf(
    "imdb" to ("IMDB" to null),
    "myanimelist" to ("MyAnimeList" to null),
    "anilist" to ("AniList" to null),
    "ann" to ("ANN" to "(Anime News Network)"),
    "laftel" to ("라프텔" to null),
)

/**
 * "리뷰" 탭 상단 글로벌 평점 - 서버가 내려준 출처 전부를 순서대로 가로로 나열한다.
 * 점수가 없는 출처도 카드를 그리고 점수 자리에 "-"를 보여준다. 목록이 비면 섹션째 그리지 않는다.
 */
@Composable
internal fun AnimeGlobalRatingSection(
    ratings: List<GlobalRating>,
    modifier: Modifier = Modifier,
) {
    if (ratings.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "글로벌 평점",
            style = AniPickTheme.typography.h2,
            color = AniPickTheme.colors.black,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ratings, key = { it.sourceKey }) { rating ->
                GlobalRatingCard(rating = rating)
            }
        }
    }
}

@Composable
private fun GlobalRatingCard(rating: GlobalRating) {
    val (name, subtitle) = SOURCE_LABELS[rating.sourceKey] ?: (rating.sourceKey to null)
    Column(
        modifier = Modifier
            .widthIn(min = 128.dp)
            .height(88.dp)
            .border(width = 1.dp, color = AniPickTheme.colors.gray, shape = RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = name,
                style = AniPickTheme.typography.body1,
                color = AniPickTheme.colors.black,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = AniPickTheme.typography.caption2,
                    color = AniPickTheme.colors.black,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = StarFilled,
                contentDescription = null,
                tint = AniPickTheme.colors.point,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = rating.score?.let { score -> "${score.toScoreText()}/${rating.maxScore?.toScoreText() ?: "10"}" } ?: "-",
                style = AniPickTheme.typography.caption1,
                color = AniPickTheme.colors.point,
            )
        }
    }
}

/** 8.0 → "8", 8.55 → "8.55" - 서버 값을 반올림하지 않고 불필요한 ".0"만 뗀다. */
private fun Double.toScoreText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()

@Preview(showBackground = true)
@Composable
private fun AnimeGlobalRatingSectionPreview() {
    AnimeGlobalRatingSection(
        ratings = listOf(
            GlobalRating(sourceKey = "imdb", score = 7.8, maxScore = 10.0),
            GlobalRating(sourceKey = "myanimelist", score = 8.7, maxScore = 10.0),
            GlobalRating(sourceKey = "anilist", score = 8.8, maxScore = 10.0),
            GlobalRating(sourceKey = "ann", score = 8.8, maxScore = 10.0),
            GlobalRating(sourceKey = "laftel", score = 8.8, maxScore = 10.0),
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun AnimeGlobalRatingSectionPartialPreview() {
    AnimeGlobalRatingSection(
        ratings = listOf(
            GlobalRating(sourceKey = "imdb", score = 8.6, maxScore = 10.0),
            GlobalRating(sourceKey = "myanimelist", score = 8.55, maxScore = 10.0),
            GlobalRating(sourceKey = "anilist", score = 8.4, maxScore = 10.0),
            GlobalRating(sourceKey = "ann", score = null, maxScore = null),
            GlobalRating(sourceKey = "laftel", score = null, maxScore = null),
        ),
    )
}
