package com.jparkbro.core.model.community

/** 오늘의 라운지 시리즈 - `GET /community/lounge/today`. */
data class CommunityLoungeSeries(
    val seriesId: Long,
    val title: String? = null,
    val coverImageUrl: String? = null,
    val episode: Int? = null,
)
