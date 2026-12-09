package com.jparkbro.core.network.home.dto

import com.jparkbro.core.model.anime.Anime
import kotlinx.serialization.Serializable

@Serializable
data class TrendingAnimeResponse(
    val animeId: Long? = null,
    val title: String? = null,
    val rank: Int? = null,
    val coverImageUrl: String? = null,
    val isAdult: Boolean? = null,
    val averageRating: Float? = null,
    val genres: List<String>? = null,
    val nextEpisode: Int? = null,
)

fun TrendingAnimeResponse.toAnime(): Anime = Anime(
    animeId = animeId,
    title = title,
    rank = rank,
    coverImageUrl = coverImageUrl,
    isAdult = isAdult,
    averageRating = averageRating,
    genres = genres,
    nextEpisode = nextEpisode,
)