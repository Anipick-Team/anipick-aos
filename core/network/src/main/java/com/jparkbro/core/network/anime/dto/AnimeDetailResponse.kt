package com.jparkbro.core.network.anime.dto

import com.jparkbro.core.model.anime.AnimeDetail
import com.jparkbro.core.model.anime.AnimeOtt
import com.jparkbro.core.model.anime.GlobalRating
import com.jparkbro.core.model.anime.YearSeasonRanking
import com.jparkbro.core.model.metadata.Genre
import com.jparkbro.core.model.studio.Studio
import com.jparkbro.core.network.common.MetadataItemResponse
import kotlinx.serialization.Serializable

@Serializable
data class AnimeDetailResponse(
    val animeId: Long,
    val title: String? = null,
    val coverImageUrl: String? = null,
    val bannerImageUrl: String? = null,
    val description: String? = null,
    val averageRating: String? = null,
    val isLiked: Boolean? = null,
    val watchStatus: String? = null,
    val type: String? = null,
    val reviewCount: Int? = null,
    val genres: List<MetadataItemResponse>? = null,
    val episode: Int? = null,
    val airDate: String? = null,
    val status: String? = null,
    val age: String? = null,
    val studios: List<AnimeDetailStudioResponse>? = null,
    val isAdult: Boolean? = null,
    /** 분기 순위 - 순위가 없으면 키 자체가 빠진다. */
    val yearSeasonRanking: YearSeasonRankingResponse? = null,
    /** 방영 상태 원본 값 - NOT_YET_RELEASED / RELEASING / FINISHED / CANCELLED / HIATUS. */
    val airingStatus: String? = null,
    /** 소셜 지표 단계 - NOT_YET_RELEASED / SEASON_START / RELEASING / FINISHED. 미노출이면 null. */
    val socialPhase: String? = null,
    /** 집계한 시청 상태 - WANT_TO_WATCH / WATCHING / COMPLETED. 미노출이면 null. */
    val metric: String? = null,
    /** [metric] 상태로 체크한 전체 사용자 수 - 미노출이면 null. */
    val count: Long? = null,
    /** OTT 목록 - 고정 순서로 전부 내려오고, 링크가 없는 OTT는 linkUrl만 null. */
    val otts: List<AnimeOttResponse>? = null,
    /** 외부 평점 목록 - 고정 순서로 전부 내려오고, 유효한 점수가 없으면 score·maxScore가 null. */
    val globalRatings: List<GlobalRatingResponse>? = null,
)

@Serializable
data class YearSeasonRankingResponse(
    val year: Int? = null,
    val season: Int? = null,
    val rank: Int? = null,
)

@Serializable
data class AnimeDetailStudioResponse(
    val studioId: Long,
    val name: String? = null,
)

@Serializable
data class AnimeOttResponse(
    val domainKey: String,
    val linkUrl: String? = null,
)

@Serializable
data class GlobalRatingResponse(
    val sourceKey: String,
    val score: Double? = null,
    val maxScore: Double? = null,
)

fun AnimeDetailResponse.toAnimeDetail(): AnimeDetail = AnimeDetail(
    animeId = animeId,
    title = title,
    coverImageUrl = coverImageUrl,
    bannerImageUrl = bannerImageUrl,
    description = description,
    averageRating = averageRating,
    isLiked = isLiked,
    watchStatus = watchStatus,
    type = type,
    reviewCount = reviewCount,
    genres = genres?.map { Genre(id = it.id, name = it.name) },
    episode = episode,
    airDate = airDate,
    status = status,
    age = age,
    studios = studios?.map { Studio(studioId = it.studioId, name = it.name) },
    isAdult = isAdult,
    yearSeasonRanking = yearSeasonRanking?.let { YearSeasonRanking(year = it.year, season = it.season, rank = it.rank) },
    airingStatus = airingStatus,
    socialPhase = socialPhase,
    metric = metric,
    count = count,
    otts = otts?.map { AnimeOtt(domainKey = it.domainKey, linkUrl = it.linkUrl) },
    globalRatings = globalRatings?.map { GlobalRating(sourceKey = it.sourceKey, score = it.score, maxScore = it.maxScore) },
)
