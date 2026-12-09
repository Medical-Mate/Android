package com.mist.medicalmate.core.designsystem

import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * DESIGN.md의 고도.
 *
 * 이 시스템은 모든 요소에 테두리를 두르지 않는다. 선은 목록 구분, 선택, 포커스,
 * 접근성 경계에만 쓰고 나머지는 그림자로 층을 표현한다. 그림자는 순수 검정이 아니라
 * 브랜드 틴트 [ShadowTint]를 쓴다.
 *
 * Figma 원본 값(2026-09-07 확인):
 *
 * ```
 * Elevation/Card   #1B255A14 (0, 3)  blur 10  +  #1B255A0D (0, 1) blur 2
 * Elevation/Float  #1B255A17 (0, 4)  blur 14  +  #1B255A0F (0, 1) blur 3
 * Elevation/Sheet  #1B255A1A (0, -4) blur 24  +  #1B255A0D (0, 0) blur 2
 * ```
 *
 * **Compose로 이 값을 그대로 옮길 수 없다.** `Modifier.shadow`는 elevation dp와 shape만
 * 받는다. offset과 blur를 따로 지정할 수 없고, 2단 그림자도 표현하지 못한다. Sheet의
 * 위쪽(-4) 방향은 특히 재현할 수 없다.
 *
 * 아래 값은 각 단계의 주 레이어 y-offset을 그대로 옮긴 출발점이다. 컴포넌트를 만들 때
 * 눈으로 맞추고, 어긋나면 이 파일에서 조정한다. 정확히 맞춰야 하는 자리는 직접 그리는
 * 쪽을 검토한다.
 *
 * 브랜드 틴트는 API 28부터 적용된다(`View.setOutlineSpotShadowColor` since 28).
 * minSdk 24라서 API 24~27에서는 그림자가 검정으로 나온다.
 */
object MedicalMateElevation {
    /** Card, 선택 행 */
    val card: Dp = 3.dp

    /** 하단 고정 바, Toast, 플로팅 */
    val float: Dp = 4.dp

    /** Bottom Sheet, Dialog */
    val sheet: Dp = 8.dp
}

/** 그림자 틴트. `Modifier.shadow`의 `ambientColor`와 `spotColor`에 함께 넘긴다. */
val ShadowTint = Color(0xFF1B255A)

/**
 * DESIGN.md의 Glass surface.
 *
 * 콘텐츠 위에 떠 있다는 의미가 있을 때만 쓴다. 본문 Card와 Button에는 쓰지 않는다.
 * Glass에는 테두리를 추가하지 않는다. 한 화면에서 떠 있는 층은 최대 두 단계다.
 *
 * **Android에서 블러는 API 31부터다.** `android.graphics.RenderEffect`가 API 31에
 * 추가됐고 Compose의 `Modifier.blur`도 그 위에서만 동작한다. minSdk 24라서 Android
 * 7.0~11에서는 블러가 걸리지 않는다. 문서가 말하는 Opaque 변형은 선택이 아니라 필수
 * 경로다. 저사양 기기와 절전 모드에서도 Opaque로 내린다.
 *
 * Opaque 변형은 같은 레이아웃과 대비를 유지해야 한다. 알파를 1로 올리는 것으로 끝내지
 * 말고 뒤에 `bg/surface`를 깐다.
 */
object MedicalMateGlass {
    val blurRadius: Dp = 24.dp

    const val BOTTOM_CTA_ALPHA: Float = 0.78f
    const val NAV_BAR_ALPHA: Float = 0.82f
    const val TAB_BAR_ALPHA: Float = 0.86f

    /** 블러가 걸리는 최소 SDK. 아래에서는 Opaque 변형을 쓴다. */
    const val MIN_BLUR_SDK: Int = Build.VERSION_CODES.S

    val isBlurSupported: Boolean
        get() = Build.VERSION.SDK_INT >= MIN_BLUR_SDK
}

/**
 * 2026-10-15 게시로 늘어난 효과 스타일.
 *
 * 앞의 세 고도와 달리 Figma 값을 그대로 옮긴다. Compose UI 1.9부터 `Modifier.dropShadow`가 offset ·
 * blur · spread · 색을 따로 받아서 근사할 필요가 없다. 글자 그림자는 `TextStyle.shadow`가 한 겹만 받아
 * 두 겹을 [onImageTextTight]·[onImageTextWide]로 나눠 둔다. 그리는 쪽이 글자를 두 번 겹쳐 그린다.
 *
 * ```
 * Elevation/Primary         #3B4FC0 28%  (0, 8)  blur 30  spread -18
 * Shadow/On Image · Text    #131722 50%  (0, 1)  blur 2  +  #131722 40%  (0, 2)  blur 16
 * Shadow/On Image · Icon    #131722 50%  (0, 1)  blur 3
 * ```
 */
object MedicalMateEffects {
    /** `bg/primary` 채움 카드·큰 버튼. 홈의 `Card / Action`. */
    val elevationPrimary: Shadow =
        Shadow(radius = 30.dp, color = PrimaryShadowColor, spread = (-18).dp, offset = DpOffset(0.dp, 8.dp))

    /** 사진 위 흰 글자의 가까운 겹. */
    val onImageTextTight: ShadowSpec = ShadowSpec(OnImageShadowColor.copy(alpha = 0.5f), y = 1.dp, blur = 2.dp)

    /** 사진 위 흰 글자의 넓은 겹. */
    val onImageTextWide: ShadowSpec = ShadowSpec(OnImageShadowColor.copy(alpha = 0.4f), y = 2.dp, blur = 16.dp)

    /** 사진 위 흰 아이콘. */
    val onImageIcon: ShadowSpec = ShadowSpec(OnImageShadowColor.copy(alpha = 0.5f), y = 1.dp, blur = 3.dp)

    /**
     * `Elevation/Float`의 두 겹. [MedicalMateElevation.float]은 한 겹 근사라 그대로 두고, Figma 값을 그대로
     * 그려야 하는 10-15 컴포넌트(`Mate Card`)가 이것을 쓴다.
     */
    val floatWide: Shadow = Shadow(radius = 14.dp, color = Color(0x171B255A), offset = DpOffset(0.dp, 4.dp))

    val floatTight: Shadow = Shadow(radius = 3.dp, color = Color(0x0F1B255A), offset = DpOffset(0.dp, 1.dp))

    /** `Elevation/Sheet` 넓은 겹. 위로 4 · blur 24 · `#1B255A` 10%. 홈의 흰 시트가 배너 위로 올라온다. */
    val sheetWide: Shadow =
        Shadow(radius = 24.dp, color = ShadowTint.copy(alpha = 0.10f), offset = DpOffset(0.dp, (-4).dp))

    /** `Elevation/Sheet` 좁은 겹. 제자리 blur 2 · 5%. */
    val sheetTight: Shadow = Shadow(radius = 2.dp, color = ShadowTint.copy(alpha = 0.05f))

    /** `Elevation/Card`의 두 겹. 내보내기 미리보기의 축소 카드(`Card Thumbnail / Long Image`)가 쓴다. */
    val cardWide: Shadow = Shadow(radius = 10.dp, color = Color(0x141B255A), offset = DpOffset(0.dp, 3.dp))

    val cardTight: Shadow = Shadow(radius = 2.dp, color = Color(0x0D1B255A), offset = DpOffset(0.dp, 1.dp))
}

/** Figma Elevation/Card의 두 레이어를 순서대로 그린다. */
internal fun Modifier.medicalMateCardShadow(shape: Shape): Modifier =
    dropShadow(shape, MedicalMateEffects.cardWide).dropShadow(shape, MedicalMateEffects.cardTight)

/** 아래로 [y]만큼 내리고 [blur]만큼 흐린 한 겹. 글자·아이콘처럼 모양을 따라가는 그림자에 쓴다. */
@Immutable
data class ShadowSpec(val color: Color, val y: Dp, val blur: Dp)

/** `Elevation/Primary`의 색. `primary/600`에 28%다. */
private val PrimaryShadowColor = Color(0x473B4FC0)

/** 사진 위 그림자의 색. 브랜드 틴트가 아니라 `neutral/900`이다 — 사진 위에서는 어둡게 눌러야 글자가 산다. */
private val OnImageShadowColor = Color(0xFF131722)
