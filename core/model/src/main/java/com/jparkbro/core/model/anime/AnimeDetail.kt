package com.jparkbro.core.model.anime

import com.jparkbro.core.model.metadata.Genre
import com.jparkbro.core.model.studio.Studio

/** 애니 상세 "정보" 탭 - `GET /animes/{animeId}/detail/info`. */
data class AnimeDetail(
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
    val genres: List<Genre>? = null,
    val episode: Int? = null,
    val airDate: String? = null,
    val status: String? = null,
    val age: String? = null,
    val studios: List<Studio>? = null,
    val isAdult: Boolean? = null,
    /** 분기 순위 - 순위가 없으면 null. */
    val yearSeasonRanking: YearSeasonRanking? = null,
    /** 방영 상태 원본 값 - NOT_YET_RELEASED / RELEASING / FINISHED / CANCELLED / HIATUS. */
    val airingStatus: String? = null,
    /** 소셜 지표 단계 - NOT_YET_RELEASED / SEASON_START / RELEASING / FINISHED. 노출 판단은 서버가 하고, 미노출이면 null. */
    val socialPhase: String? = null,
    /** 집계한 시청 상태 - WANT_TO_WATCH(볼 애니) / WATCHING(보는 중) / COMPLETED(다 본 애니). 미노출이면 null.
     *  앱의 [AnimeWatchStatus]와 값 이름이 다르다(WANT_TO_WATCH ↔ WATCHLIST). */
    val metric: String? = null,
    /** [metric] 상태로 체크한 전체 사용자 수 - 미노출이면 null. */
    val count: Long? = null,
    /** OTT 목록 - 고정 순서, 링크 없는 OTT도 포함된다. */
    val otts: List<AnimeOtt>? = null,
    /** 외부 평점 목록 - 고정 순서, 점수 없는 출처도 포함된다. */
    val globalRatings: List<GlobalRating>? = null,
)
