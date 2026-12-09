package com.jparkbro.core.model.mypage

/** 마이페이지 "다 본 애니" 정렬 기준 - `GET /mypage/animes/finished`의 `sort`. */
enum class FinishedAnimeSort(val apiValue: String) {
    LATEST("latest"),
    START_DATE("startDate"),
    MY_RATING_DESC("ratingDesc"),
    MY_RATING_ASC("ratingAsc"),
}
