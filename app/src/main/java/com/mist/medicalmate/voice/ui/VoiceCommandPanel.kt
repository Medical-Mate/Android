package com.mist.medicalmate.voice.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.FigmaEaseInAndOut
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MateCardWave
import com.mist.medicalmate.core.designsystem.component.MedicalMateDivider
import com.mist.medicalmate.core.designsystem.component.MedicalMateIconButton
import com.mist.medicalmate.core.designsystem.component.MedicalMateIconButtonSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateVoiceState
import com.mist.medicalmate.core.voice.VoiceSuggestion
import com.mist.medicalmate.core.voice.rememberVoiceScrollState

/**
 * "헤이 메이트"로 부르면 뜨는 `Mate Card`(Figma `3532:5543`, #273·#282·#312).
 *
 * 딤 없이 기준 폭 320dp로 뜬다. 화면 왼쪽 20dp와 탭 바 위 16dp 위치는 그래프에서 정한다.
 *
 * 카드는 반경 24 · `Elevation/Float` 두 겹 · 왼쪽 16 오른쪽 10 위아래 16이다. 아랫줄(`Main`)은 파형 · 글 · 닫기를
 * 12 간격으로 둔다. 마스터의 상태를 이렇게 옮긴다.
 *
 * - **듣는 중 · 가이드**: 추천 말이 있으면(#292) "이렇게 말해도 돼요" 목록과 `Divider`가 위에 선다.
 * - **말하는 중**: 들리는 글이 제목 자리에 서고 파형이 커진다.
 * - **화면 이동**: 방금 한 일이 제목이고, 이어서 할 말(물음)이 `fg/primary` 작은 글로 아래에 선다.
 *
 * **고를 것은 위 가이드 자리에 선다**(#320, 사용자 결정). 물음에 고를 것(부위 · 강도 · 추천 질문 · 후보)이 딸려 있으면
 * 추천 말 대신 그 목록을 가이드 줄 모양으로 위에 세우고, 아랫줄에는 물음만 남긴다. 전에는 아랫줄에 한 줄에
 * 하나씩 붙여 패널이 화면 절반을 덮었다. 줄은 세 줄까지 보이고 넘치면 그 안에서 굴린다.
 *
 * 물음은 말하는 동안에도 남긴다(#284) — 목록을 보며 답하는 중에 목록이 사라지면 안 된다. 그래서 말하는 중에
 * 물음이 있으면 "듣고 있어요" 대신 물음을 적는다.
 *
 * **물은 것에 답하면 `답` 상태다**(1n-1-M3) — "다음 진료 언제야"에 가장 가까운 진료를 답한다. 위 목록도 아래 줄도
 * 없이 파형 · 본문(`Body/L` `fg/default`) · 닫기 한 줄이고 사이가 12다. 다시 말하기 시작하면 말하는 중으로 돌아간다.
 */
@Composable
internal fun VoiceCommandPanel(panel: VoicePanel, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val shape = MedicalMateRadius.xl
    val question = panel.question?.resolve()?.sentencePerLine()?.let(::splitChoices)
    val answer = panel.message.answer && panel.heard.isBlank() && question == null
    Column(
        modifier =
        modifier
            .widthIn(max = MedicalMateSize.contentWidth)
            .fillMaxWidth()
            .dropShadow(shape, MedicalMateEffects.floatWide)
            .dropShadow(shape, MedicalMateEffects.floatTight)
            .clip(shape)
            .background(MedicalMateTheme.colors.bgSurface)
            .padding(
                start = MedicalMateSpace.s16,
                end = MedicalMateSpace.s10,
                top = MedicalMateSpace.s16,
                bottom = MedicalMateSpace.s16,
            ),
    ) {
        Guide(
            when {
                answer -> PanelGuide.None
                question != null && question.items.isNotEmpty() -> PanelGuide.Choices(question)
                panel.suggestions.isNotEmpty() -> PanelGuide.Suggest(panel.suggestions)
                else -> PanelGuide.None
            },
        )
        Main(panel = panel, question = question?.rest, answer = answer, onDismiss = onDismiss)
    }
}

/** 아랫줄 위에 서는 것. 고를 것, 추천 말, 또는 없음이다. */
private sealed interface PanelGuide {
    data object None : PanelGuide

    data class Choices(val choices: VoiceChoices) : PanelGuide

    data class Suggest(val suggestions: List<VoiceSuggestion>) : PanelGuide
}

/**
 * 아랫줄 위의 목록. 서고 걷힐 때 카드 높이가 0.3초에 걸쳐 바뀐다(1n-1-M → M2-1, 높이 253 → 80). 카드가 아래에 붙어
 * 있어 아랫줄은 제자리에 있고 위쪽만 줄어든다.
 */
@Composable
private fun Guide(guide: PanelGuide) {
    AnimatedContent(
        targetState = guide,
        transitionSpec = {
            fadeIn(panelMove()) togetherWith fadeOut(panelMove()) using SizeTransform { _, _ -> panelMove() }
        },
        contentAlignment = Alignment.BottomStart,
        // 같은 목록에서 "담음"만 바뀔 때는 굴린 자리를 지킨다.
        contentKey = { it::class },
        label = "mateGuide",
    ) { shown ->
        if (shown == PanelGuide.None) {
            Spacer(modifier = Modifier.fillMaxWidth())
        } else {
            Column(
                modifier = Modifier.padding(bottom = MedicalMateSpace.s12),
                verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
            ) {
                when (shown) {
                    is PanelGuide.Choices -> ChoiceGuide(shown.choices)
                    is PanelGuide.Suggest -> Suggestions(shown.suggestions)
                    PanelGuide.None -> Unit
                }
                MedicalMateDivider()
            }
        }
    }
}

/** 카드 안이 바뀌는 길이와 곡선. 말하는 동안 글이 늘어나는 것은 [PANEL_SPEAKING_MILLIS]다. */
private fun <T> panelMove(millis: Int = PANEL_MOVE_MILLIS) = tween<T>(millis, easing = FigmaEaseInAndOut)

private const val PANEL_MOVE_MILLIS = 300

private const val PANEL_SPEAKING_MILLIS = 250

/**
 * 추천 말 목록(#292). 마스터의 `Guide`다 — `Label/M` 머리 아래 줄마다 28 원 아이콘 · 따옴표로 감싼 말 ·
 * 오른쪽의 하는 일이다.
 *
 * 누르는 줄이 아니다. 무엇을 말하면 되는지 읽히는 것이 목적이라 버튼 역할을 얹지 않는다. 손으로 할
 * 사람은 화면의 버튼을 누르면 된다.
 */
@Composable
private fun Suggestions(suggestions: List<VoiceSuggestion>) {
    val colors = MedicalMateTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(end = MedicalMateSpace.s6),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s2),
    ) {
        Text(
            text = stringResource(R.string.voice_suggest_title),
            style = MedicalMateTheme.typography.labelM,
            color = colors.fgSubtle,
        )
        Spacer(modifier = Modifier.height(MedicalMateSpace.s4))
        suggestions.forEach { suggestion ->
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = GuideRowMinHeight),
                horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(GuideIconCircle).background(colors.bgSubtle, MedicalMateRadius.full),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(suggestion.icon),
                        contentDescription = null,
                        tint = colors.fgSubtle,
                        modifier = Modifier.size(MedicalMateSize.iconMd),
                    )
                }
                Text(
                    text = stringResource(R.string.voice_suggest_quote, stringResource(suggestion.phrase)),
                    style = MedicalMateTheme.typography.bodyMStrong,
                    color = colors.fgDefault,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(suggestion.action),
                    style = MedicalMateTheme.typography.bodyS,
                    color = colors.fgSubtle,
                )
            }
        }
        Spacer(modifier = Modifier.height(MedicalMateSpace.s8))
    }
}

/**
 * 고를 것(#320). 가이드와 같은 줄 모양이고 원 안에 몇 번째인지를 적는다 — "세 번째"로도 고르게. 이미 담은 것은
 * 오른쪽에 그렇게 적는다. 세 줄까지 보이고 넘치면 굴린다.
 */
@Composable
private fun ChoiceGuide(choices: VoiceChoices) {
    val colors = MedicalMateTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(end = MedicalMateSpace.s6),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s2),
    ) {
        Text(
            text = choices.title ?: stringResource(R.string.voice_choice_title),
            style = MedicalMateTheme.typography.labelM,
            color = colors.fgSubtle,
        )
        Spacer(modifier = Modifier.height(MedicalMateSpace.s4))
        Column(
            modifier =
            Modifier
                .heightIn(max = GuideRowMinHeight * MAX_CHOICE_ROWS + MedicalMateSpace.s2 * (MAX_CHOICE_ROWS - 1))
                // 넘칠 때는 "아래로" · "위로"가 이 목록을 굴린다(#336, 사용자 결정). 뒤의 화면보다 나중에 등록돼 먼저 받는다.
                .verticalScroll(rememberVoiceScrollState(register = choices.items.size > MAX_CHOICE_ROWS)),
            verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s2),
        ) {
            choices.items.forEachIndexed { index, choice -> ChoiceRow(number = index + 1, choice = choice) }
        }
        Spacer(modifier = Modifier.height(MedicalMateSpace.s8))
    }
}

@Composable
private fun ChoiceRow(number: Int, choice: VoiceChoice) {
    val colors = MedicalMateTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = GuideRowMinHeight),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(GuideIconCircle).background(colors.bgSubtle, MedicalMateRadius.full),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = number.toString(), style = MedicalMateTheme.typography.labelS, color = colors.fgSubtle)
        }
        Text(
            text = choice.text,
            style = MedicalMateTheme.typography.bodyMStrong,
            color = colors.fgDefault,
            modifier = Modifier.weight(1f),
        )
        choice.note?.let { Text(text = it, style = MedicalMateTheme.typography.bodyS, color = colors.fgSubtle) }
    }
}

/**
 * 아랫줄. 파형 · 지금 할 말과 그 아래 한 줄 · 닫기다. [question]은 고를 것을 떼어 낸 물음이다.
 *
 * [answer]면 마스터의 `State=Answer`다 — 사이 12에 본문(`Body/L` `fg/default`) 한 덩이이고 아래 줄이 없다.
 */
@Composable
private fun Main(panel: VoicePanel, question: String?, answer: Boolean, onDismiss: () -> Unit) {
    val colors = MedicalMateTheme.colors
    val speaking = panel.heard.isNotBlank()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MateCardWave(speaking = speaking, modifier = Modifier.clearAndSetSemantics { })
        Column(
            modifier =
            Modifier
                .weight(1f)
                .animateContentSize(
                    animationSpec = panelMove(if (speaking) PANEL_SPEAKING_MILLIS else PANEL_MOVE_MILLIS),
                    alignment = Alignment.CenterStart,
                ),
            verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
        ) {
            Text(
                text = if (speaking) panel.heard else panel.message.resolve().sentencePerLine(),
                style = if (answer) MedicalMateTheme.typography.bodyL else MedicalMateTheme.typography.headingS,
                color = colors.fgDefault,
                maxLines = if (speaking) HEARD_MAX_LINES else Int.MAX_VALUE,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            // 화면이 되묻는 것. 고를 것을 한 줄에 하나씩 적을 수 있어(#284) 자르지 않는다.
            if (!answer) {
                Text(
                    text = question ?: stringResource(panel.voice.titleRes),
                    style = MedicalMateTheme.typography.bodyS,
                    color = if (question != null) colors.fgPrimary else colors.fgSubtle,
                )
            }
        }
        MedicalMateIconButton(
            onClick = onDismiss,
            icon = MedicalMateIcons.Close,
            contentDescription = stringResource(R.string.voice_command_close),
            size = MedicalMateIconButtonSize.M,
        )
    }
}

/** 문구에 값을 끼운다. 값은 많아야 둘이라 펼쳐 넘기지 않고 하나씩 넘긴다. */
@Composable
private fun VoiceMessage.resolve(): String = when (args.size) {
    0 -> stringResource(text)
    1 -> stringResource(text, args[0])
    else -> stringResource(text, args[0], args[1])
}

/** 고를 것이 이보다 많으면 그 안에서 굴린다. */
private const val MAX_CHOICE_ROWS = 3

private const val HEARD_MAX_LINES = 3

/** 마스터 `Guide Row`의 최소 높이 36과 아이콘 원 28. 크기 토큰에 없는 값이다. */
private val GuideRowMinHeight = 36.dp

private val GuideIconCircle = 28.dp

/** 위는 듣는 중 · 가이드, 아래는 `답`(1n-1-M3)이다. */
@Preview
@Composable
private fun VoiceCommandPanelPreview() {
    MedicalMateTheme {
        Column(verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s16)) {
            VoiceCommandPanel(
                panel =
                VoicePanel(
                    voice = MedicalMateVoiceState.LISTENING,
                    message = VoiceMessage(R.string.voice_command_hint),
                    suggestions = GLOBAL_SUGGESTIONS,
                ),
                onDismiss = {},
            )
            VoiceCommandPanel(
                panel =
                VoicePanel(
                    voice = MedicalMateVoiceState.LISTENING,
                    message =
                    VoiceMessage(
                        R.string.voice_home_next_visit_at_follow_up,
                        listOf("9월 25일 (금) 오전 10:30", "서울OO병원 내과"),
                        answer = true,
                    ),
                ),
                onDismiss = {},
            )
        }
    }
}
