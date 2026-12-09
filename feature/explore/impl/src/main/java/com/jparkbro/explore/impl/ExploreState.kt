package com.jparkbro.explore.impl

import androidx.compose.foundation.text.input.TextFieldState
import com.jparkbro.core.model.anime.Anime
import com.jparkbro.core.model.community.CommunityBoard
import com.jparkbro.core.model.community.CommunityFeedType
import com.jparkbro.core.model.community.CommunityLoungeSeries
import com.jparkbro.core.model.community.CommunityPost
import com.jparkbro.core.model.metadata.FilterType
import com.jparkbro.core.model.metadata.Genre
import com.jparkbro.core.model.metadata.Metadata
import com.jparkbro.core.model.metadata.Season
import com.jparkbro.core.model.pagination.Cursor

data class ExploreState(
    val tab: ExploreTab = ExploreTab.ANIME,
    val metadata: Metadata = Metadata(),
    val year: Int? = null,
    val season: Season? = null,
    val genres: List<Genre> = emptyList(),
    val genreOp: String = "OR",
    val type: String? = null,
    val sort: ExploreSort = ExploreSort.POPULARITY,
    val communitySort: ExploreSort = ExploreSort.POPULARITY,
    val activeFilterSheet: FilterType? = null,
    val animes: List<Anime> = emptyList(),
    val cursor: Cursor? = null,
    val endReached: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMetadataError: Boolean = false,
    val communitySearchState: TextFieldState = TextFieldState(),
    /** 검색 버튼으로 확정한 검색어 - null이면 커뮤니티 홈(라운지 + 피드), 있으면 게시판 검색 결과([communityBoards])를 보여준다. */
    val communitySearchQuery: String? = null,
    val communityBoards: List<CommunityBoard> = emptyList(),
    val communityCursor: Cursor? = null,
    val communityEndReached: Boolean = false,
    val isCommunityLoadingMore: Boolean = false,
    val isCommunityLoading: Boolean = false,
    val communityError: String? = null,
    val loungeSeries: List<CommunityLoungeSeries> = emptyList(),
    val loungeCursor: Cursor? = null,
    val loungeEndReached: Boolean = false,
    val isLoungeLoading: Boolean = false,
    val isLoungeLoadingMore: Boolean = false,
    val feedType: CommunityFeedType = CommunityFeedType.ALL,
    val feedPosts: List<CommunityPost> = emptyList(),
    val feedCursor: Cursor? = null,
    val feedEndReached: Boolean = false,
    val isFeedLoading: Boolean = false,
    val isFeedLoadingMore: Boolean = false,
    val feedError: String? = null,
)

/** 탐색 화면 상단 탭 - 작품 탐색(애니 그리드) / 커뮤니티(게시글 목록). */
enum class ExploreTab {
    ANIME, COMMUNITY
}

enum class ExploreSort(val apiValue: String) {
    POPULARITY("popularity"),
    RATING("rating"),
    LATEST("latest"),
}

/** 년도/분기/장르/타입 중 하나라도 선택돼 있으면 true */
internal val ExploreState.hasActiveFilters: Boolean
    get() = year != null || season != null || genres.isNotEmpty() || type != null
