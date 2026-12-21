package com.jparkbro.catalog.impl.anime.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jparkbro.core.designsystem.R
import com.jparkbro.core.designsystem.component.AniPickAnimatedChevronIcon
import com.jparkbro.core.designsystem.component.AniPickGenreTag
import com.jparkbro.core.designsystem.component.AniPickSectionDivider
import com.jparkbro.core.designsystem.component.AniPickShimmerBox
import com.jparkbro.core.designsystem.component.AniPickUnderlinedText
import com.jparkbro.core.designsystem.icon.ChevronDown
import com.jparkbro.core.designsystem.icon.ChevronUp
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.actor.Actor
import com.jparkbro.core.model.anime.Anime
import com.jparkbro.core.model.anime.AnimeDetail
import com.jparkbro.core.model.anime.AnimeOtt
import com.jparkbro.core.model.character.AnimeCharacter
import com.jparkbro.core.model.character.Character
import com.jparkbro.core.model.metadata.Genre
import com.jparkbro.core.ui.component.AniPickAnimeCard
import com.jparkbro.core.ui.component.AniPickAnimeCardSkeleton
import com.jparkbro.core.ui.component.AniPickCardBackground
import com.jparkbro.core.ui.component.AniPickCastPairCard
import com.jparkbro.core.ui.component.AniPickCastPairCardSkeleton
import com.jparkbro.core.ui.component.AniPickSectionHeader
import com.jparkbro.core.ui.component.CARD_ASPECT_RATIO
import com.jparkbro.core.ui.util.orNullIfDefaultCover

/** "작품 정보" 탭 콘텐츠. 더보기 버튼은 description이 3줄 넘겨 잘릴 때만 노출된다. */
internal fun LazyListScope.animeInfoTabContent(
    detail: AnimeDetail,
    cast: List<AnimeCharacter>,
    series: List<Anime>,
    recommendations: List<Anime>,
    isDescriptionExpanded: Boolean,
    onToggleDescriptionExpanded: () -> Unit,
    onCastMoreClick: () -> Unit,
    onCastClick: (Long) -> Unit,
    onSeriesMoreClick: () -> Unit,
    onRecommendationMoreClick: () -> Unit,
    onAnimeClick: (Long) -> Unit,
    onStudioClick: (Long) -> Unit,
    onOttWatchClick: (String) -> Unit,
    onOttErrorReportClick: () -> Unit,
) {
    if (!detail.description.isNullOrBlank()) {
        item {
            var isOverflowing by remember(detail.description) { mutableStateOf(false) }

            Column {
                Text(
                    text = detail.description ?: "",
                    style = AniPickTheme.typography.caption1,
                    color = AniPickTheme.colors.black,
                    maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result ->
                        if (!isDescriptionExpanded) isOverflowing = result.hasVisualOverflow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp),
                )

                if (isOverflowing) {
                    Row(
                        modifier = Modifier
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp)
                            .clickable(onClick = onToggleDescriptionExpanded),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isDescriptionExpanded) "접기" else "더보기",
                            style = AniPickTheme.typography.body1,
                            color = AniPickTheme.colors.primary,
                        )
                        AniPickAnimatedChevronIcon(
                            isExpanded = isDescriptionExpanded,
                            contentDescription = "더보기/접기",
                            tint = AniPickTheme.colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }

    item {
        AniPickSectionDivider(modifier = Modifier.padding(top = 20.dp))
    }

    item {
        Column(
            modifier = Modifier.padding(top = 40.dp),
            verticalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimeInfoRow(label = "타입", value = detail.type?.ifBlank { "-" } ?: "-")
                AnimeInfoRow(label = "장르") {
                    val genres = detail.genres
                    if (genres.isNullOrEmpty()) {
                        Text(
                            text = "-",
                            style = AniPickTheme.typography.caption1,
                            color = AniPickTheme.colors.textGray,
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            genres.forEach { genre -> AniPickGenreTag(genre = genre.name ?: "-") }
                        }
                    }
                }
                AnimeInfoRow(label = "방영 시기") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!detail.status.isNullOrEmpty()) {
                            Text(
                                text = detail.status ?: "",
                                style = AniPickTheme.typography.caption1,
                                color = AniPickTheme.colors.black,
                                modifier = Modifier
                                    .background(AniPickTheme.colors.lightGray, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = detail.airDate?.ifBlank { "-" } ?: "-",
                            style = AniPickTheme.typography.caption1,
                            color = AniPickTheme.colors.textGray,
                        )
                    }
                }
                AnimeInfoRow(label = "에피소드", value = detail.episode?.let { "${it}개" } ?: "-")
                AnimeInfoRow(label = "연령 등급", value = detail.age?.ifBlank { "-" } ?: "-")
                AnimeInfoRow(label = "제작사") {
                    val studios = detail.studios
                    if (studios.isNullOrEmpty()) {
                        Text(
                            text = "-",
                            style = AniPickTheme.typography.caption1,
                            color = AniPickTheme.colors.textGray,
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            studios.forEach { studio ->
                                AniPickUnderlinedText(
                                    text = studio.name ?: "-",
                                    onClick = { onStudioClick(studio.studioId) },
                                )
                            }
                        }
                    }
                }
            }

            // 응답에 otts 키가 없으면(구버전 서버) 섹션째 숨긴다.
            detail.otts?.let { otts ->
                AnimeOttSection(
                    otts = otts,
                    onWatchClick = onOttWatchClick,
                    onErrorReportClick = onOttErrorReportClick,
                )
            }

            if (cast.isNotEmpty()) {
                AnimeInfoSection(title = "캐릭터 / 성우진", onMoreClick = onCastMoreClick) {
                    itemsIndexed(cast, key = { index, item -> "$index-${item.character?.characterId}" }) { _, animeCharacter ->
                        AniPickCastPairCard(
                            animeCharacter = animeCharacter,
                            cardWidth = 100.dp,
                            onClick = { animeCharacter.voiceActor?.personId?.let(onCastClick) },
                        )
                    }
                }
            }

            if (series.isNotEmpty()) {
                AnimeInfoSection(title = "시리즈 정보", onMoreClick = onSeriesMoreClick) {
                    itemsIndexed(series, key = { index, item -> "$index-${item.animeId}" }) { _, anime ->
                        AniPickAnimeCard(
                            anime = anime,
                            cardWidth = 114.dp,
                            background = AniPickCardBackground.GRAY,
                            onClick = { anime.animeId?.let(onAnimeClick) },
                        )
                    }
                }
            }

            if (recommendations.isNotEmpty()) {
                AnimeInfoSection(title = "함께 볼만한 작품", onMoreClick = onRecommendationMoreClick) {
                    itemsIndexed(recommendations, key = { index, item -> "$index-${item.animeId}" }) { _, anime ->
                        AniPickAnimeCard(
                            anime = anime,
                            cardWidth = 114.dp,
                            background = AniPickCardBackground.GRAY,
                            onClick = { anime.animeId?.let(onAnimeClick) },
                        )
                    }
                }
            }
        }
    }
    item {
        Spacer(modifier = Modifier.height(40.dp))
    }
}

private const val ANIME_INFO_SKELETON_ITEM_COUNT = 3

/** [animeInfoTabContent]와 동일 레이아웃의 로딩 스켈레톤. 라벨/섹션 제목은 고정값 그대로, 나머지는 셰이머로 대체 */
internal fun LazyListScope.animeInfoTabSkeleton() {
    item {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AniPickShimmerBox(modifier = Modifier.fillMaxWidth().height(16.dp))
            AniPickShimmerBox(modifier = Modifier.fillMaxWidth().height(16.dp))
            AniPickShimmerBox(modifier = Modifier.fillMaxWidth(0.6f).height(16.dp))
        }
    }

    item {
        AniPickSectionDivider(modifier = Modifier.padding(top = 20.dp))
    }

    item {
        Column(
            modifier = Modifier.padding(top = 40.dp),
            verticalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimeInfoRowSkeleton(label = "타입", valueWidth = 60.dp)
                AnimeInfoRowSkeleton(label = "장르", valueWidth = 120.dp)
                AnimeInfoRowSkeleton(label = "방영 시기", valueWidth = 140.dp)
                AnimeInfoRowSkeleton(label = "에피소드", valueWidth = 60.dp)
                AnimeInfoRowSkeleton(label = "연령 등급", valueWidth = 60.dp)
                AnimeInfoRowSkeleton(label = "제작사", valueWidth = 100.dp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AnimeOttSectionHeader(onErrorReportClick = {}, enabled = false)
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(OTT_ROW_SPACING),
                ) {
                    repeat(ANIME_INFO_SKELETON_ITEM_COUNT) {
                        AniPickShimmerBox(modifier = Modifier.fillMaxWidth().height(OTT_ROW_HEIGHT))
                    }
                }
            }

            AnimeInfoSection(title = "캐릭터 / 성우진", onMoreClick = {}, enabled = false) {
                items(ANIME_INFO_SKELETON_ITEM_COUNT) {
                    AniPickCastPairCardSkeleton(cardWidth = 100.dp)
                }
            }
            AnimeInfoSection(title = "시리즈 정보", onMoreClick = {}, enabled = false) {
                items(ANIME_INFO_SKELETON_ITEM_COUNT) {
                    AniPickAnimeCardSkeleton(cardWidth = 114.dp)
                }
            }
            AnimeInfoSection(title = "함께 볼만한 작품", onMoreClick = {}, enabled = false) {
                items(ANIME_INFO_SKELETON_ITEM_COUNT) {
                    AniPickAnimeCardSkeleton(cardWidth = 114.dp)
                }
            }
        }
    }
    item {
        Spacer(modifier = Modifier.height(40.dp))
    }
}

/** 라벨 1 : 값 4 비율의 정보 행. */
@Composable
private fun AnimeInfoRow(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AniPickTheme.typography.caption1,
            color = AniPickTheme.colors.black,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier.weight(4f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            value()
        }
    }
}

@Composable
private fun AnimeInfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    AnimeInfoRow(label = label, modifier = modifier) {
        Text(
            text = value,
            style = AniPickTheme.typography.caption1,
            color = AniPickTheme.colors.textGray,
        )
    }
}

/** [AnimeInfoRow]와 같은 라벨 1 : 값 4 비율에서, 값 자리만 [valueWidth] 너비의 셰이머로 채운다. */
@Composable
private fun AnimeInfoRowSkeleton(label: String, valueWidth: Dp, modifier: Modifier = Modifier) {
    AnimeInfoRow(label = label, modifier = modifier) {
        AniPickShimmerBox(modifier = Modifier.width(valueWidth).height(14.dp))
    }
}

/** OTT 표시 이름과 로고 - [domainKey]는 서버 `otts[].domainKey` 값. 여기 없는 키는 그리지 않는다. */
private enum class OttPlatform(val domainKey: String, val displayName: String, @DrawableRes val iconRes: Int) {
    NETFLIX("netflix", "넷플릭스", R.drawable.ic_ott_netflix),
    LAFTEL("laftel", "라프텔", R.drawable.ic_ott_laftel),
    DISNEY_PLUS("disneyplus", "디즈니+", R.drawable.ic_ott_disney_plus),
    CRUNCHYROLL("crunchyroll", "크런치롤", R.drawable.ic_ott_crunchyroll),
    COUPANG_PLAY("coupangplay", "쿠팡플레이", R.drawable.ic_ott_coupang_play),
    WATCHA("watcha", "왓챠", R.drawable.ic_ott_watcha),
    WAVVE("wavve", "웨이브", R.drawable.ic_ott_wavve),
    TVING("tving", "티빙", R.drawable.ic_ott_tving);

    companion object {
        fun fromKey(domainKey: String): OttPlatform? = entries.find { it.domainKey == domainKey }
    }
}

/** 화면에 그릴 OTT 한 줄 - 링크가 있는 것만 만든다. */
private data class WatchableOtt(val platform: OttPlatform, val linkUrl: String)

private val OTT_ROW_SPACING = 8.dp
private val OTT_ROW_HEIGHT = 38.dp

/** "시청 가능한 OTT" 섹션 - 제목 오른쪽에 화살표 대신 "오류 제보하기"를 둔다. */
@Composable
private fun AnimeOttSection(
    otts: List<AnimeOtt>,
    onWatchClick: (String) -> Unit,
    onErrorReportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 서버는 8개 OTT를 고정 순서로 전부 내려주고 링크가 없으면 linkUrl만 null이다 - 링크가 있는 것만 서버 순서대로 보여준다.
    val watchableOtts = otts.mapNotNull { ott ->
        val platform = OttPlatform.fromKey(ott.domainKey) ?: return@mapNotNull null
        val linkUrl = ott.linkUrl?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        WatchableOtt(platform = platform, linkUrl = linkUrl)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AnimeOttSectionHeader(onErrorReportClick = onErrorReportClick)
        if (watchableOtts.isEmpty()) {
            Text(
                text = "시청 가능한 OTT가 없어요.",
                style = AniPickTheme.typography.body2,
                color = AniPickTheme.colors.black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(AniPickTheme.colors.lightGray, RoundedCornerShape(12.dp))
                    .padding(vertical = 20.dp),
            )
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(OTT_ROW_SPACING),
            ) {
                watchableOtts.forEach { ott ->
                    AnimeOttRow(platform = ott.platform, onWatchClick = { onWatchClick(ott.linkUrl) })
                }
            }
        }
    }
}

/** OTT 한 줄 - 왼쪽 로고+이름, 오른쪽 끝 "보러가기". */
@Composable
private fun AnimeOttRow(
    platform: OttPlatform,
    onWatchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AniPickTheme.colors.backgroundGray, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(platform.iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = platform.displayName,
                style = AniPickTheme.typography.body2,
                color = AniPickTheme.colors.black,
            )
        }
        AniPickUnderlinedText(text = "보러가기", onClick = onWatchClick)
    }
}

@Composable
private fun AnimeOttSectionHeader(
    onErrorReportClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "시청 가능한 OTT",
            style = AniPickTheme.typography.h3,
            color = AniPickTheme.colors.black,
        )
        Text(
            text = "오류 제보하기",
            style = AniPickTheme.typography.caption2,
            color = AniPickTheme.colors.textGray,
            modifier = Modifier.clickable(enabled = enabled, onClick = onErrorReportClick),
        )
    }
}

/** 캐릭터/성우진, 시리즈, 추천 섹션이 공통으로 쓰는 "제목+더보기 아이콘" + 가로 스크롤 카드 목록. HomeMain 섹션과 동일한 규격. */
@Composable
private fun AnimeInfoSection(
    title: String,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AniPickSectionHeader(
            title = title,
            onMoreClick = onMoreClick,
            enabled = enabled,
            titlePadding = PaddingValues(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

private val PREVIEW_DETAIL = AnimeDetail(
    animeId = 1L,
    title = "장송의 프리렌 2기",
    description = "다솜 산들림 달볕 비나리 예그리나 아름드리 별빛 도담도담 소록소록 미리내 아라리 온새미로.",
    type = "TVA",
    episode = 12,
    airDate = "2025년 3분기",
    status = "방영 중",
    genres = listOf(Genre(id = 1, name = "판타지"), Genre(id = 2, name = "모험")),
    otts = listOf(
        AnimeOtt(domainKey = "netflix", linkUrl = "https://www.netflix.com/title/12345678"),
        AnimeOtt(domainKey = "laftel", linkUrl = "https://laftel.net/item/12345"),
        AnimeOtt(domainKey = "disneyplus", linkUrl = null),
        AnimeOtt(domainKey = "tving", linkUrl = null),
    ),
)

private val PREVIEW_CAST = listOf(
    AnimeCharacter(
        character = Character(characterId = 1L, name = "프리렌", imageUrl = ""),
        voiceActor = Actor(personId = 1L, name = "타네자키 아츠미", profileImage = ""),
    ),
    AnimeCharacter(
        character = Character(characterId = 2L, name = "페른", imageUrl = ""),
        voiceActor = Actor(personId = 2L, name = "이토 아사미", profileImage = ""),
    ),
)

private val PREVIEW_SERIES = listOf(
    Anime(animeId = 1L, title = "장송의 프리렌 1기", coverImageUrl = ""),
    Anime(animeId = 2L, title = "장송의 프리렌 극장판", coverImageUrl = ""),
)

private val PREVIEW_RECOMMENDATIONS = listOf(
    Anime(animeId = 3L, title = "빙과", coverImageUrl = ""),
    Anime(animeId = 4L, title = "모브사이코 100", coverImageUrl = ""),
)

@Composable
@Preview(showBackground = true)
private fun AnimeInfoTabContentPreview() {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        animeInfoTabContent(
            detail = PREVIEW_DETAIL,
            cast = PREVIEW_CAST,
            series = PREVIEW_SERIES,
            recommendations = PREVIEW_RECOMMENDATIONS,
            isDescriptionExpanded = false,
            onToggleDescriptionExpanded = {},
            onCastMoreClick = {},
            onCastClick = {},
            onSeriesMoreClick = {},
            onRecommendationMoreClick = {},
            onAnimeClick = {},
            onStudioClick = {},
            onOttWatchClick = {},
            onOttErrorReportClick = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimeInfoTabSkeletonPreview() {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        animeInfoTabSkeleton()
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimeOttSectionEmptyPreview() {
    AnimeOttSection(otts = emptyList(), onWatchClick = {}, onErrorReportClick = {})
}
