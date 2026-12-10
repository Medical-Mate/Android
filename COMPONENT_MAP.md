# Figma ↔ 코드 컴포넌트 매핑

이 표는 생성한 것이다. 손으로 고치지 말고 아래 절차로 다시 만든다.

- 기준: [현재 Figma 디자인 시스템](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=291-636)의 게시 컴포넌트. `Archive · 참고 (앱 미사용)` · `수정 중` 섹션과 `.` · `_`로 시작하는 이름은 뺐다.
- 기준 시점: 2026-12-10. 아이콘 46종과 상태 바 같은 시스템 UI는 표에 넣지 않는다.
- 코드 이름은 각 마스터 설명의 `[코드]` 줄과 코드 정의를 맞대어 적었다.

## Code Connect를 쓰지 못하는 이유

Figma Dev Mode에 이 대응을 띄우는 Code Connect는 Organization · Enterprise 플랜의 Dev 또는 Full 시트가 필요하다. 시트가 생기면 `COMPONENT_MAP.json`을 그대로 Code Connect 매핑으로 올린다. label은 `Compose`다.

## 코드에 있는 컴포넌트 (59종)

| 묶음 | Figma 마스터 | 노드 id | 코드 | 파일 | 메모 |
| -- | -- | -- | -- | -- | -- |
| Actions | [`Button`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=291-670) | `291:670` | `MedicalMateButton` | `core/designsystem/component/Button.kt` |  |
| Actions | [`Link / On Image`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3313-4925) | `3313:4925` | `MedicalMateLinkOnImage` | `core/designsystem/component/LinkOnImage.kt` | Figma 설명의 `MedicalMateBannerLink` 대신 이 이름 |
| Actions | [`Icon Button`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=298-715) | `298:715` | `MedicalMateIconButton` | `core/designsystem/component/IconButton.kt` |  |
| Actions | [`Social Login Button`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=383-1302) | `383:1302` | `MedicalMateSocialLoginButton` | `core/designsystem/component/SocialLoginButton.kt` |  |
| Actions | [`Social Login Stack`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=383-1303) | `383:1303` | `MedicalMateSocialLoginStack` | `core/designsystem/component/SocialLoginButton.kt` | 로그인 화면이 버튼 하나를 직접 둔다 |
| Actions | [`Chip`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=311-823) | `311:823` | `MedicalMateChip` | `core/designsystem/component/Chip.kt` |  |
| Inputs | [`Severity Slider`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=339-1293) | `339:1293` | `MedicalMateSeveritySlider` | `core/designsystem/component/SeverityInputs.kt` |  |
| Inputs | [`Text Field`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=295-692) | `295:692` | `MedicalMateTextField` | `core/designsystem/component/TextFields.kt` |  |
| Inputs | [`Text Area`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=334-1102) | `334:1102` | `MedicalMateTextArea` | `core/designsystem/component/TextFields.kt` |  |
| Inputs | [`Checkbox`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=311-851) | `311:851` | `MedicalMateCheckbox` | `core/designsystem/component/Selection.kt` |  |
| Inputs | [`Search Field`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=590-1307) | `590:1307` | `MedicalMateSearchField` | `core/designsystem/component/SearchField.kt` |  |
| Inputs | [`Time Wheel`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5252-14459) | `5252:14459` | `MedicalMateTimeWheel` | `core/designsystem/component/TimeWheel.kt` |  |
| Inputs | [`Toggle`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=334-1155) | `334:1155` | `MedicalMateToggle` · `MedicalMateSwitch` | `core/designsystem/component/Selection.kt` |  |
| Inputs | [`Option Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5124-14105) | `5124:14105` | `MedicalMateOptionRow` | `core/designsystem/component/OptionRow.kt` |  |
| Inputs | [`Todo Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5253-14475) | `5253:14475` | `MedicalMateTodoRow` | `core/designsystem/component/TodoRow.kt` |  |
| Contents | [`Card`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=293-656) | `293:656` | `MedicalMateCard` | `core/designsystem/component/Card.kt` |  |
| Contents | [`Question Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3644-7446) | `3644:7446` | `MedicalMateQuestionRow` | `core/designsystem/component/QuestionRow.kt` |  |
| Contents | [`List Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=335-1114) | `335:1114` | `MedicalMateListRow` | `core/designsystem/component/Rows.kt` |  |
| Contents | [`Severity Readout`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=333-1126) | `333:1126` | `MedicalMateSeverityReadout` | `core/designsystem/component/SeverityReadout.kt` |  |
| Contents | [`Export Preview / Long Image`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3610-10245) | `3610:10245` | `MedicalMateExportPreview` | `core/designsystem/component/ExportPreview.kt` |  |
| Contents | [`KV Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=333-1100) | `333:1100` | `MedicalMateKvRow` · `MedicalMateEditingKvRow` | `core/designsystem/component/Rows.kt` | `Size=S`는 `MedicalMateKvRowSize.S` |
| Contents | [`Setting Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3645-2327) | `3645:2327` | `MedicalMateSettingToggleRow` · `MedicalMateSettingNavigationRow` · `MedicalMateSettingValueRow` | `core/designsystem/component/SettingRow.kt` |  |
| Contents | [`Bubble`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=313-999) | `313:999` | `MedicalMateBubble` | `core/designsystem/component/Bubble.kt` |  |
| Contents | [`Callout`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=293-657) | `293:657` | `MedicalMateCallout` | `core/designsystem/component/Callout.kt` |  |
| Contents | [`Section Header`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4688-11905) | `4688:11905` | `MedicalMateSectionHeader` | `core/designsystem/component/Rows.kt` |  |
| Contents | [`Avatar`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=311-839) | `311:839` | `MedicalMateAvatar` | `core/designsystem/component/Avatar.kt` |  |
| Contents | [`Badge`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=311-834) | `311:834` | `MedicalMateBadge` | `core/designsystem/component/Badge.kt` |  |
| Contents | [`Card / Action`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3313-4946) | `3313:4946` | `MedicalMateActionCard` | `core/designsystem/component/HomeCards.kt` |  |
| Contents | [`Card / Resume`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3313-4957) | `3313:4957` | `MedicalMateResumeCard` | `core/designsystem/component/HomeCards.kt` |  |
| Contents | [`Card / Schedule`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3313-4967) | `3313:4967` | `MedicalMateScheduleCard` | `core/designsystem/component/HomeCards.kt` |  |
| Contents | [`Number Badge`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3644-7400) | `3644:7400` | `MedicalMateNumberBadge` | `core/designsystem/component/NumberBadge.kt` |  |
| Contents | [`Step Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3644-7457) | `3644:7457` | `MedicalMateStepRow` | `core/designsystem/component/ShareGuide.kt` |  |
| Contents | [`Hint Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3645-2369) | `3645:2369` | `MedicalMateHintRow` | `core/designsystem/component/ShareGuide.kt` |  |
| Contents | [`Divider`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=333-1088) | `333:1088` | `MedicalMateDivider` | `core/designsystem/component/Rows.kt` |  |
| Contents | [`Hospital Card`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5306-14795) | `5306:14795` | `MedicalMateHospitalCard` | `core/designsystem/component/HospitalCard.kt` | 2026-12-10 새 마스터로 다시 게시 |
| Calendar | [`Calendar Day`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3778-1867) | `3778:1867` | `MedicalMateCalendarDay` | `core/designsystem/component/Calendar.kt` |  |
| Calendar | [`Calendar Grid`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3778-1868) | `3778:1868` | `MedicalMateCalendarGrid` | `core/designsystem/component/Calendar.kt` |  |
| Voice | [`Voice Input Mate`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3539-5647) | `3539:5647` | `MedicalMateVoiceInputMate` | `core/designsystem/component/VoiceInputMate.kt` |  |
| Voice | [`Waveform`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3539-5606) | `3539:5606` | `MateWaveform` | `core/designsystem/component/MateWaveform.kt` |  |
| Media | [`Home Banner`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3317-5085) | `3317:5085` | `MedicalMateHomeBannerPage` · `MedicalMateHomeBannerHeader` | `core/designsystem/component/HomeBanner.kt` |  |
| Media | [`Illustration / Share Sheet`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3645-2450) | `3645:2450` | `MedicalMateShareSheetIllustration` | `core/designsystem/component/ShareGuide.kt` |  |
| Feedback | [`Empty State`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=335-1166) | `335:1166` | `MedicalMateEmptyState` | `core/designsystem/component/EmptyState.kt` |  |
| Feedback | [`Notice`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=292-668) | `292:668` | `MedicalMateNotice` | `core/designsystem/component/Notice.kt` |  |
| Feedback | [`Progress Indicator`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=334-1139) | `334:1139` | `MedicalMateProgressIndicator` | `core/designsystem/component/ProgressIndicator.kt` |  |
| Feedback | [`Tooltip`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=542-1295) | `542:1295` | `MedicalMateTooltip` · `MedicalMateTooltipTrigger` | `core/designsystem/component/Tooltip.kt` · `core/designsystem/component/TooltipTrigger.kt` |  |
| Feedback | [`Onboarding Progress`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=1155-854) | `1155:854` | `MedicalMateOnboardingProgress` | `core/designsystem/component/OnboardingProgress.kt` |  |
| Feedback | [`Tooltip Bubble`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=575-1287) | `575:1287` | `MedicalMateTooltipBubble` | `core/designsystem/component/TooltipBubble.kt` |  |
| Feedback | [`Progress Ring`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4757-18016) | `4757:18016` | `MedicalMateProgressRing` | `core/designsystem/component/ProgressRing.kt` |  |
| Feedback | [`Toast`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4810-3662) | `4810:3662` | `MedicalMateToast` | `core/designsystem/component/Toast.kt` |  |
| Navigation | [`Nav Bar`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=298-739) | `298:739` | `MedicalMateNavBar` | `core/designsystem/component/NavBar.kt` |  |
| Navigation | [`Tab Bar`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=319-1026) | `319:1026` | `MedicalMateTabBar` | `core/designsystem/component/TabBar.kt` |  |
| Navigation | [`Tabs`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4781-18569) | `4781:18569` | `MedicalMateTabs` | `core/designsystem/component/Tabs.kt` |  |
| Navigation | [`Footer`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5253-14502) | `5253:14502` | `MedicalMateFooter` | `core/designsystem/component/Footer.kt` |  |
| Overlays | [`Overlay Scrim`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=335-1189) | `335:1189` | `MedicalMateOverlayScrim` | `core/designsystem/component/OverlayScrim.kt` |  |
| Overlays | [`Bottom Sheet`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4691-2050) | `4691:2050` | `MedicalMateBottomSheet` | `core/designsystem/component/BottomSheet.kt` |  |
| Overlays | [`Dialog`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=312-845) | `312:845` | `MedicalMateDialog` | `core/designsystem/component/Dialog.kt` |  |
| Brand | [`Logo Lockup`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=351-1303) | `351:1303` | `MedicalMateLogoLockup` | `core/designsystem/component/LogoLockup.kt` | Figma 설명의 `MedicalMateLogo.Lockup` 대신 이 이름 |
| Notification | [`Notification Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4768-3683) | `4768:3683` | `MedicalMateNotificationRow` | `core/designsystem/component/NotificationRow.kt` |  |
| Notification | [`Notification Dot`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4768-3759) | `4768:3759` | `MedicalMateNotificationDot` | `core/designsystem/component/NotificationDot.kt` |  |

## 코드에 공용 컴포넌트가 없는 마스터 (19종)

대부분 2026-12-09 · 12-10에 새로 게시된 마스터다. 화면이 같은 모양을 직접 그리고 있는 경우가 많다.

| 묶음 | Figma 마스터 | 노드 id | 메모 |
| -- | -- | -- | -- |
| Inputs | [`Select Field`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5226-14206) | `5226:14206` | 2026-12-09 추가. 1r-4 계열 7장. 코드는 `MedicalMatePickerField` |
| Inputs | [`Field Label`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5253-14477) | `5253:14477` | 2026-12-09 추가. 1r-4 계열 7장 |
| Contents | [`Card Thumbnail / Long Image`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3610-10202) | `3610:10202` | Android 대응 없음(Figma 설명). Export Preview 안에서 그린다 |
| Contents | [`Date Chip`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5226-14135) | `5226:14135` | 2026-12-09 추가. 1r-2-A · A2 |
| Contents | [`Setting Group`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5226-14138) | `5226:14138` | 2026-12-09 추가. 1s-1 · 1s-3. 코드는 `MedicalMateSettingCard` |
| Contents | [`Surface`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5226-14158) | `5226:14158` | 2026-12-09 추가. 1e-1-X · 1p · 1j-3 계열. 코드는 화면마다 면 · 그림자를 직접 그린다 |
| Contents | [`When Row`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5308-15025) | `5308:15025` | 2026-12-10 추가. 1j-3 계열. 코드는 `RecordDetailScreen`이 직접 그린다 |
| Contents | [`Page Title`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5309-14944) | `5309:14944` | 2026-12-10 추가. 온보딩 · 1b · 1d · 1m-B · 1p 등 14장 |
| Contents | [`Brief Card`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5313-15350) | `5313:15350` | 2026-12-10 추가. 1e-1 계열 19장. 코드는 `BriefCardBlock` |
| Calendar | [`Month Head`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5253-14449) | `5253:14449` | 2026-12-09 추가. 1r-1 · 1r-4-D 등 6장 |
| Voice | [`Mate Card`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3532-5543) | `3532:5543` | Figma 설명은 Android 없음. 코드는 `voice/ui/VoiceCommandPanel.kt`가 그린다 |
| Media | [`Onboarding Illustration`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3610-10270) | `3610:10270` | 코드는 정적 그림 대신 `profile/ui/OnboardingPreview.kt`(사용자 결정) |
| Feedback | [`Status Line`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=4792-3649) | `4792:3649` | Figma 설명: 코드에 아직 없음. 와이어프레임에 쓰는 화면이 없다 |
| Navigation | [`Onboarding Top Bar`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5306-14809) | `5306:14809` | 2026-12-10 추가. V2-00~03. 코드는 `profile/ui` 온보딩 화면이 직접 그린다 |
| Overlays | [`Sheet Title`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5253-14486) | `5253:14486` | 2026-12-09 추가. 1r-4-S · D · T |
| Overlays | [`Home Sheet`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=5310-15034) | `5310:15034` | 2026-12-10 추가. 홈 15장. 코드는 `home/ui`가 직접 그린다 |
| Brand | [`Logo Symbol`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=351-1281) | `351:1281` | 컴포저블이 아니라 `MedicalMateLogo.Mark` 등 drawable |
| Brand | [`Social Login Button / Kakao Logo`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=3004-18434) | `3004:18434` | `R.drawable.ic_kakao_symbol` |
| Inputs | [`Date Cell`](https://www.figma.com/design/OWKWtDt8lLQLmltq0ztT5O?node-id=335-1188) | `335:1188` | 레거시 · 사용 금지(Figma). 코드에서 지웠다 |

## Figma에 마스터가 없는 코드 컴포넌트 (17종)

| 코드 | 파일 | 쓰는 곳 |
| -- | -- | -- |
| `MedicalMateAddRow` | `core/designsystem/component/AddRow.kt` | 화면 0 · Figma에서 내려감(1r-4가 Select Field로) |
| `MedicalMateCardPick` | `core/designsystem/component/CardPick.kt` | 1r-4 |
| `MedicalMateFab` | `core/designsystem/component/Fab.kt` | 1p · 캘린더 |
| `MedicalMateBottomCtaBar` | `core/designsystem/component/BottomCtaBar.kt` | 화면 0 · 프리뷰만. Figma는 Footer |
| `MedicalMateDoctorCard` | `core/designsystem/component/DoctorCard.kt` | 화면 0 |
| `MedicalMateInfoChip` | `core/designsystem/component/ExportPreview.kt` | Export Preview 안 |
| `MedicalMateLoadingSkeleton` | `core/designsystem/component/Loading.kt` | 화면 0 |
| `MedicalMateLoadingSpinner` | `core/designsystem/component/Loading.kt` | 8곳 |
| `MedicalMatePickerField` | `core/designsystem/component/PickerField.kt` | 1r-4. Figma `Select Field`와 대응 확인 필요 |
| `MedicalMateQuoteBlock` | `core/designsystem/component/QuoteBlock.kt` | 2곳 |
| `MedicalMateRadio` | `core/designsystem/component/Selection.kt` | 인체도 목록 등 4곳 |
| `MedicalMateSegmentedControl` | `core/designsystem/component/SegmentedControl.kt` | 2곳 |
| `MedicalMateSelectBar` | `core/designsystem/component/SelectBar.kt` | 화면 0 |
| `MedicalMateSettingCard` | `core/designsystem/component/SettingRow.kt` | 1s-1. Figma `Setting Group`과 대응 확인 필요 |
| `MedicalMateSheetActions` | `core/designsystem/component/BottomSheet.kt` | 화면 0 |
| `MedicalMateSourceQuote` | `core/designsystem/component/SourceQuote.kt` | 화면 0 |
| `MedicalMateSeveritySelect` | `core/designsystem/component/SeverityInputs.kt` | 화면 0 |

## 표를 다시 만드는 방법

1. Figma MCP `use_figma`로 디자인 시스템 페이지(`291:636`)의 `COMPONENT_SET` · `COMPONENT`를 읽는다. 위 기준대로 섹션과 이름을 거르고, 설명의 `[코드]` 줄을 함께 뽑는다.
2. 코드 이름마다 정의 파일을 찾는다.

```bash
grep -rlE '^(internal )?fun MedicalMateButton\(' app/src/main/java/com/mist/medicalmate
```

3. 이 표와 `COMPONENT_MAP.json`(코드에 있는 컴포넌트만, 컴포저블 하나당 한 줄)을 함께 갱신한다.
