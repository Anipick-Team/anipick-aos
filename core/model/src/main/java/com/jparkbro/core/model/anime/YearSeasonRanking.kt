package com.jparkbro.core.model.anime

/** 애니 상세의 분기 순위 - [year]년 [season]분기 [rank]위. */
data class YearSeasonRanking(
    val year: Int? = null,
    val season: Int? = null,
    val rank: Int? = null,
)
