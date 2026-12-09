package com.jparkbro.core.network.anime.dto

import com.jparkbro.core.model.anime.Anime
import kotlinx.serialization.Serializable

/** 홈 추천/방영예정 목록의 애니 카드 (순위 정보 없음).
 *  [averageRating]/[nextEpisode]는 추천, [genres]는 추천·방영예정에서만 채워진다. */
@Serializable
data class AnimeSummaryResponse(
    val animeId: Long? = null,
    val title: String? = null,
    val coverImageUrl: String? = null,
    val isAdult: Boolean? = null,
    val averageRating: Float? = null,
    val genres: List<String>? = null,
    val nextEpisode: Int? = null,
)

fun AnimeSummaryResponse.toAnime(): Anime = Anime(
    animeId = animeId,
    title = title,
    coverImageUrl = coverImageUrl,
    isAdult = isAdult,
    averageRating = averageRating,
    genres = genres,
    nextEpisode = nextEpisode,
)
