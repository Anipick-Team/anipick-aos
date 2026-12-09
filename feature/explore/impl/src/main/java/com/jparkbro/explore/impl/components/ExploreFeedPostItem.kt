package com.jparkbro.explore.impl.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jparkbro.core.designsystem.R
import com.jparkbro.core.designsystem.component.AniPickGenreTag
import com.jparkbro.core.designsystem.component.AniPickPostStat
import com.jparkbro.core.designsystem.icon.Comment
import com.jparkbro.core.designsystem.icon.HeartOutlined
import com.jparkbro.core.designsystem.icon.VisibilityOn
import com.jparkbro.core.designsystem.theme.AniPickTheme
import com.jparkbro.core.model.community.CommunityPost
import com.jparkbro.core.ui.component.AniPickProfileNickname

/** 커뮤니티 피드 게시글 카드 - 작성자/작성일 + 시리즈 제목 + 본문(스포일러면 가림) + 통계.
 *  스포일러 글은 가림 영역을 누르면 그 자리에서 본문을 펼치고, 그 외 영역을 누르면 [onClick]. */
@Composable
internal fun ExploreFeedPostItem(
    post: CommunityPost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSpoilerRevealed by rememberSaveable(post.postId) { mutableStateOf(false) }
    val hideContent = post.isSpoiler == true && !isSpoilerRevealed

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AniPickTheme.colors.white)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AniPickProfileNickname(
                    profileImageUrl = post.profileImageUrl,
                    nickname = post.nickname,
                    modifier = Modifier.weight(1f, fill = false),
                )
                post.createdAt?.let { createdAt ->
                    Text(
                        text = createdAt,
                        style = AniPickTheme.typography.caption2,
                        color = AniPickTheme.colors.textGray,
                    )
                }
            }
            post.seriesTitle?.let { seriesTitle ->
                Text(
                    text = seriesTitle,
                    style = AniPickTheme.typography.body2,
                    color = AniPickTheme.colors.black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AniPickTheme.colors.lightGray)
                        .padding(8.dp),
                )
            }
        }

        if (hideContent) {
            FeedSpoilerCover(onClick = { isSpoilerRevealed = true })
        } else {
            FeedPostBody(post = post)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AniPickPostStat(icon = VisibilityOn, count = post.viewCount)
                AniPickPostStat(icon = HeartOutlined, count = post.likeCount)
                AniPickPostStat(icon = Comment, count = post.commentCount)
            }
            if (post.isSpoiler == true) {
                AniPickGenreTag(genre = "스포일러")
            }
        }
    }
}

/** 스포일러 가림 영역 - "스포일러가 포함된 글입니다." + "클릭하여 내용 보기". */
@Composable
private fun FeedSpoilerCover(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AniPickTheme.colors.lightGray)
            .clickable(onClick = onClick)
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AniPickGenreTag(genre = "스포일러")
            Text(
                text = "가 포함된 글입니다.",
                style = AniPickTheme.typography.body1,
                color = AniPickTheme.colors.black,
            )
        }
        Text(
            text = "클릭하여 내용 보기",
            style = AniPickTheme.typography.caption2,
            color = AniPickTheme.colors.primary,
        )
    }
}

/** 제목·본문 미리보기(각 최대 2줄) + 썸네일(이미지 2장 이상이면 +N). */
@Composable
private fun FeedPostBody(post: CommunityPost) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = post.title ?: "-",
                style = AniPickTheme.typography.body1,
                color = AniPickTheme.colors.black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            post.content?.takeIf { it.isNotBlank() }?.let { content ->
                Text(
                    text = content,
                    style = AniPickTheme.typography.body1,
                    color = AniPickTheme.colors.textGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        post.thumbnailImageUrl?.let { url ->
            Box(
                modifier = Modifier
                    .size(width = 115.dp, height = 105.dp)
                    .clip(RoundedCornerShape(8.dp)),
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = "커뮤니티 게시글 썸네일 이미지",
                    error = painterResource(R.drawable.portrait_default_img),
                    placeholder = painterResource(R.drawable.portrait_default_img),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                val imageCount = post.imageCount
                if (imageCount != null && imageCount > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AniPickTheme.colors.black),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "+$imageCount",
                            style = AniPickTheme.typography.body1,
                            color = AniPickTheme.colors.white,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F9FD)
@Composable
private fun ExploreFeedPostItemPreview() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ExploreFeedPostItem(
            post = CommunityPost(
                postId = 1L,
                seriesTitle = "진격의 거인",
                nickname = "anipick_9fk2",
                title = "이번 화 작화 미쳤다",
                content = "내용내용내용...",
                isSpoiler = true,
                viewCount = 41,
                likeCount = 6,
                commentCount = 3,
                createdAt = "2025. 08. 27",
            ),
            onClick = {},
        )
        ExploreFeedPostItem(
            post = CommunityPost(
                postId = 2L,
                seriesTitle = "길어서 잘리는 애니 제목은 말줄임표 처리합니다 애니제목",
                nickname = "anipick_x2k3",
                title = "한줄",
                content = "글내용 글내용 글내용 글내용 글내용 글내용 글내용 글내용 글내용 글내용 글내용",
                isSpoiler = false,
                viewCount = 102,
                likeCount = 57,
                commentCount = 8,
                createdAt = "2025. 04. 03",
                thumbnailImageUrl = "",
                imageCount = 3,
            ),
            onClick = {},
        )
    }
}
