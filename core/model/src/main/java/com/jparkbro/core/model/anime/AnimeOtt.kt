package com.jparkbro.core.model.anime

/**
 * 애니 상세의 OTT 항목 - 서버가 고정 순서(netflix, laftel, disneyplus, crunchyroll, coupangplay, watcha, wavve, tving)로 전부 내려준다.
 * 해당 OTT에 링크가 없으면 [linkUrl]만 null이다.
 */
data class AnimeOtt(
    val domainKey: String,
    val linkUrl: String? = null,
)
