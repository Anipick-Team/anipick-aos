package com.jparkbro.core.model.anime

/**
 * 애니 상세의 외부 평점 - 서버가 고정 순서(imdb, myanimelist, anilist, ann, laftel)로 전부 내려준다.
 * 유효한 점수가 없으면 [score]와 [maxScore]가 null이다.
 */
data class GlobalRating(
    val sourceKey: String,
    val score: Double? = null,
    val maxScore: Double? = null,
)
