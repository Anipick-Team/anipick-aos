package com.jparkbro.mypage.impl.detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.jparkbro.core.designsystem.component.AniPickSortDropdown
import com.jparkbro.core.model.mypage.FinishedAnimeSort

private val finishedAnimeSortOptions = listOf(
    FinishedAnimeSort.LATEST to "최신순",
    FinishedAnimeSort.START_DATE to "방영일 순",
    FinishedAnimeSort.MY_RATING_DESC to "내 평가 높은 순",
    FinishedAnimeSort.MY_RATING_ASC to "내 평가 낮은 순",
)

/** 마이페이지 "다 본 애니" 정렬 드롭다운. */
@Composable
internal fun FinishedAnimeSortDropdown(
    selected: FinishedAnimeSort,
    onSortSelected: (FinishedAnimeSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    AniPickSortDropdown(
        options = finishedAnimeSortOptions,
        selected = selected,
        onSortSelected = onSortSelected,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun FinishedAnimeSortDropdownPreview() {
    FinishedAnimeSortDropdown(selected = FinishedAnimeSort.LATEST, onSortSelected = {})
}
