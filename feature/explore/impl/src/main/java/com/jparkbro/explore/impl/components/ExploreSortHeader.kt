package com.jparkbro.explore.impl.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.jparkbro.core.designsystem.component.AniPickSortDropdown
import com.jparkbro.explore.impl.ExploreSort

/** 작품 탐색 탭 정렬 기준 표시 문구. */
private val animeSortOptions = listOf(
    ExploreSort.POPULARITY to "인기순",
    ExploreSort.RATING to "평점순",
)

/** 작품 탐색 탭 정렬 헤더 - 오른쪽 끝에 현재 정렬 기준을 보여주는 드롭다운 트리거를 둔다. */
@Composable
internal fun ExploreSortHeader(
    sort: ExploreSort,
    onSortSelected: (ExploreSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    AniPickSortDropdown(
        options = animeSortOptions,
        selected = sort,
        onSortSelected = onSortSelected,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun ExploreSortHeaderPreview() {
    ExploreSortHeader(
        sort = ExploreSort.POPULARITY,
        onSortSelected = {},
    )
}
