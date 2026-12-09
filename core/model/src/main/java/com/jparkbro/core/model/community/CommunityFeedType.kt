package com.jparkbro.core.model.community

/** 커뮤니티 피드 종류 - `GET /community/feed/{apiValue}`. [POPULAR]만 다음 페이지에 lastValue(최근 7일 좋아요 수)를 함께 보낸다. */
enum class CommunityFeedType(val apiValue: String) {
    ALL("all"),
    WATCHING("watching"),
    POPULAR("popular"),
}
