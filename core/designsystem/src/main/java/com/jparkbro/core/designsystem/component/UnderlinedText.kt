package com.jparkbro.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jparkbro.core.designsystem.theme.AniPickTheme

/** 글자 아래 1dp 밑줄이 붙은 텍스트 링크 - 애니 상세의 제작사, OTT "보러가기" 등에서 쓴다. */
@Composable
fun AniPickUnderlinedText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = AniPickTheme.typography.caption1,
    color: Color = AniPickTheme.colors.primary,
) {
    Text(
        text = text,
        style = style,
        color = color,
        modifier = modifier
            .clickable(onClick = onClick)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2
                drawLine(
                    color = color,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth,
                )
            },
    )
}

@Preview(showBackground = true)
@Composable
private fun AniPickUnderlinedTextPreview() {
    AniPickUnderlinedText(text = "보러가기", onClick = {})
}
