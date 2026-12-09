package com.jparkbro.core.network.community.dto

import com.jparkbro.core.model.community.CommunityLoungeSeries
import com.jparkbro.core.network.common.CursorResponse
import kotlinx.serialization.Serializable

/** 오늘의 라운지 시리즈 목록 응답 - 목록 끝이면 빈 [series]와 lastId=null 커서가 온다. */
@Serializable
data class CommunityLoungeTodayResponse(
    val count: Int? = null,
    val cursor: CursorResponse? = null,
    val series: List<CommunityLoungeSeriesResponse>? = null,
)

@Serializable
data class CommunityLoungeSeriesResponse(
    val seriesId: Long,
    val title: String? = null,
    val coverImageUrl: String? = null,
    val episode: Int? = null,
)

fun CommunityLoungeSeriesResponse.toCommunityLoungeSeries(): CommunityLoungeSeries = CommunityLoungeSeries(
    seriesId = seriesId,
    title = title,
    coverImageUrl = coverImageUrl,
    episode = episode,
)
