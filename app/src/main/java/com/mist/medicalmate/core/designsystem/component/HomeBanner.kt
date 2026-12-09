package com.mist.medicalmate.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateLogo
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.Red500
import com.mist.medicalmate.core.designsystem.ShadowSpec

/*
 * 홈 맨 위 사진 배너(#312). Figma `Home Banner`(`3317:5085`)와 그 안의 `Link / On Image`(`3313:4925`)다.
 *
 * 배너 한 장([MedicalMateHomeBannerPage])과 헤더([MedicalMateHomeBannerHeader])를 나눠 둔다. 장이 넘어가도
 * 헤더(로고 · 알림 · 아바타)는 그대로 있다(문서의 모션 규칙).
 *
 * 사진 위 글자와 아이콘에는 `Shadow/On Image`를 건다. 사진이 밝아도 흰 글자가 읽혀야 한다.
 */

/** 배너 아래 링크. 없으면 첫 홈의 CTA=None으로 표시한다. */
class MedicalMateBannerLink(val label: String, val page: String, val onClick: () -> Unit)

/** 홈 진입 중 개별 레이어에 적용하는 시각 효과. 정지 화면에서는 모두 비어 있다. */
data class MedicalMateBannerEntrance(
    val photo: Modifier = Modifier,
    val title: Modifier = Modifier,
    val body: Modifier = Modifier,
    val link: Modifier = Modifier,
)

/**
 * 상태 바 뒤까지 그리는 홈 배너. 400dp 사진은 위에 맞추고 첫 홈에서는 아래를 잘라 표시한다.
 * [scrimOpacity]는 Figma에서 배너 사진에 맞춰 정한 오버레이 불투명도다.
 */
@Composable
fun MedicalMateHomeBannerPage(
    @DrawableRes image: Int,
    title: String,
    body: String,
    link: MedicalMateBannerLink?,
    modifier: Modifier = Modifier,
    scrimOpacity: Float = 0f,
    entrance: MedicalMateBannerEntrance = MedicalMateBannerEntrance(),
) {
    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .height(if (link == null) BannerHeightWelcome else MedicalMateHomeBannerHeight)
            .clipToBounds()
            .background(MedicalMateTheme.colors.bgInverse),
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(align = Alignment.Top, unbounded = true)
                .height(MedicalMateHomeBannerHeight)
                .then(entrance.photo),
        )
        Box(
            modifier = Modifier.matchParentSize().background(
                MedicalMateTheme.colors.bgInverse.copy(alpha = scrimOpacity),
            ),
        )
        Column(
            modifier =
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = MedicalMateSize.gutter,
                    end = MedicalMateSize.gutter,
                    bottom = MedicalMateSize.bannerBottom,
                ),
            verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10),
        ) {
            OnImageText(text = title, style = MedicalMateTheme.typography.displayM, modifier = entrance.title)
            OnImageText(text = body, style = MedicalMateTheme.typography.bodyM, modifier = entrance.body)
            if (link != null) {
                MedicalMateLinkOnImage(
                    label = link.label,
                    page = link.page,
                    onClick = link.onClick,
                    modifier = Modifier.padding(top = MedicalMateSpace.s8).then(entrance.link),
                )
            }
        }
    }
}

/**
 * 배너 헤더. 높이 56 · 좌우 20. 로고 락업(Mono Light, 마스터의 0.82배) · 알림 `Icon Button` · 아바타.
 *
 * 아바타는 흰 10% 면과 `border/on-dark` 테두리를 쓴다. 터치 영역은 48dp다.
 */
@Composable
fun MedicalMateHomeBannerHeader(
    userInitial: String,
    notificationLabel: String,
    profileLabel: String,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasUnread: Boolean = false,
) {
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .height(MedicalMateSize.navBarHeight)
            .padding(horizontal = MedicalMateSize.gutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BannerLockup()
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier =
            Modifier
                .size(MedicalMateSize.touchMin)
                .clickable(role = Role.Button, onClick = onNotificationClick)
                .semantics { contentDescription = notificationLabel },
            contentAlignment = Alignment.Center,
        ) {
            OnImageIcon(icon = MedicalMateIcons.Bell, size = MedicalMateSize.iconLg)
            if (hasUnread) {
                Box(
                    Modifier.offset(x = MedicalMateSpace.s6, y = -MedicalMateSpace.s6)
                        .size(MedicalMateSpace.s8)
                        .background(Red500, MedicalMateRadius.full)
                        .border(
                            MedicalMateSize.borderWidth1,
                            MedicalMateTheme.colors.bgSurface,
                            MedicalMateRadius.full,
                        ),
                )
            }
        }
        Box(
            modifier =
            Modifier
                .size(MedicalMateSize.touchMin)
                .clickable(role = Role.Button, onClick = onProfileClick)
                .semantics { contentDescription = profileLabel },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                Modifier
                    .size(AvatarSize)
                    .background(color = MedicalMateTheme.colors.bgOnDark, shape = MedicalMateRadius.full)
                    .border(width = 1.dp, color = MedicalMateTheme.colors.borderOnDark, shape = MedicalMateRadius.full),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = userInitial,
                    style = MedicalMateTheme.typography.bodyMStrong,
                    color = MedicalMateTheme.colors.fgOnPrimary,
                )
            }
        }
    }
}

/** Figma의 Logo Lockup S. 흰 심볼 30dp, 워드마크 18/24, 간격 8dp. */
@Composable
private fun BannerLockup() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LockupGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OnImageIcon(icon = MedicalMateLogo.Mark, size = LockupMark, shadow = MedicalMateEffects.onImageTextWide)
        // 워드마크는 Pretendard Bold다. `Display/M`의 글꼴을 그대로 쓰고 크기만 줄인다.
        OnImageText(
            text = stringResource(R.string.app_name),
            style =
            MedicalMateTheme.typography.displayM.copy(
                fontSize = LockupWordmarkSize,
                lineHeight = LockupWordmarkLine,
                letterSpacing = LOCKUP_TRACKING.em,
            ),
        )
    }
}

/**
 * 사진 위 흰 글자. `Shadow/On Image · Text`의 두 겹을 글자를 두 번 겹쳐 그려 낸다 — `TextStyle`의 그림자가
 * 한 겹만 받는다. 아래 겹은 스크린 리더가 읽지 않는다.
 */
@Composable
private fun OnImageText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val color = MedicalMateTheme.colors.fgOnPrimary
    Box(modifier = modifier) {
        Text(
            text = text,
            style = style.copy(color = color, shadow = MedicalMateEffects.onImageTextWide.toTextShadow(density)),
            modifier = Modifier.clearAndSetSemantics {},
        )
        Text(
            text = text,
            style = style.copy(color = color, shadow = MedicalMateEffects.onImageTextTight.toTextShadow(density)),
        )
    }
}

/**
 * 사진 위 흰 아이콘. 그림자는 같은 아이콘을 그림자 색으로 칠해 내리고 흐린 것이다. 흐림은 API 31부터라 그
 * 아래에서는 내린 그림자만 남는다.
 */
@Composable
private fun OnImageIcon(@DrawableRes icon: Int, size: Dp, shadow: ShadowSpec = MedicalMateEffects.onImageIcon) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = shadow.color,
            modifier = Modifier.size(size).offset(y = shadow.y).blur(shadow.blur / 2),
        )
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MedicalMateTheme.colors.fgOnPrimary,
            modifier = Modifier.size(size),
        )
    }
}

private fun ShadowSpec.toTextShadow(density: Density): Shadow =
    with(density) { Shadow(color = color, offset = Offset(0f, y.toPx()), blurRadius = blur.toPx()) }

/** 사진과 CTA 배너의 높이. 상태 바 영역을 포함한다. */
val MedicalMateHomeBannerHeight = 400.dp

private val BannerHeightWelcome = 358.dp

private val AvatarSize = 36.dp

private val LockupMark = 30.dp
private val LockupGap = MedicalMateSpace.s8
private val LockupWordmarkSize = 18.sp
private val LockupWordmarkLine = 24.sp

/** 워드마크 자간 -3%. 한글 다섯 자가 심볼보다 넓어지지 않게 조인다(마스터 설명). */
private const val LOCKUP_TRACKING = -0.03f
