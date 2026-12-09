package com.jparkbro.catalog.impl.anime.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.component.AniPickGenreTag
import com.jparkbro.core.designsystem.theme.AniPickTheme
import java.text.NumberFormat
import java.util.Locale

/** 시청 상태 버튼 아래 소셜 지표 한 줄 - "N명이 보기 시작했어요!" 등.
 *  노출 판단은 서버가 한다 - [socialPhase]/[metric]/[count] 중 하나라도 null이면 아무것도 그리지 않는다. */
@Composable
internal fun AnimeSocialStatRow(
    socialPhase: String?,
    metric: String?,
    count: Long?,
    modifier: Modifier = Modifier,
) {
    if (socialPhase == null || metric == null || count == null) return
    val copy = socialStatCopy(socialPhase, metric) ?: return

    val primaryColor = AniPickTheme.colors.primary
    val formattedCount = NumberFormat.getNumberInstance(Locale.KOREA).format(count)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildAnnotatedString {
                append(copy.prefix)
                withStyle(SpanStyle(color = primaryColor)) { append(formattedCount) }
                append(copy.suffix)
            },
            style = AniPickTheme.typography.body2,
            color = AniPickTheme.colors.black,
        )
        // 현재 회차가 응답에 없어 "N화 방영중" 대신 "방영중"으로 고정한다.
        if (copy.showAiringBadge) {
            AniPickGenreTag(genre = "방영중")
        }
    }
}

private data class SocialStatCopy(
    val prefix: String,
    val suffix: String,
    val showAiringBadge: Boolean,
)

/** [metric]으로 문구를 고르고, WATCHING만 방영 시작 7일 이내([socialPhase] == SEASON_START)를 따로 본다. 모르는 값이면 null. */
private fun socialStatCopy(socialPhase: String, metric: String): SocialStatCopy? = when (metric) {
    "WANT_TO_WATCH" -> SocialStatCopy(prefix = "", suffix = "명이 보고 싶어 해요", showAiringBadge = false)
    "COMPLETED" -> SocialStatCopy(prefix = "", suffix = "명이 완주한 애니", showAiringBadge = false)
    "WATCHING" -> if (socialPhase == "SEASON_START") {
        SocialStatCopy(prefix = "", suffix = "명이 보기 시작했어요!", showAiringBadge = true)
    } else {
        SocialStatCopy(prefix = "지금 ", suffix = "명이 보고 있어요", showAiringBadge = true)
    }
    else -> null
}

@Composable
@Preview(showBackground = true)
private fun AnimeSocialStatRowPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AnimeSocialStatRow(socialPhase = "SEASON_START", metric = "WATCHING", count = 8)
        AnimeSocialStatRow(socialPhase = "RELEASING", metric = "WATCHING", count = 1234)
        AnimeSocialStatRow(socialPhase = "FINISHED", metric = "COMPLETED", count = 532)
        AnimeSocialStatRow(socialPhase = "NOT_YET_RELEASED", metric = "WANT_TO_WATCH", count = 47)
    }
}
