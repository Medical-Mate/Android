# Figma 정본 125장 ↔ Compose 화면 대조 · 2026-12-09

기준: Figma `OWKWtDt8lLQLmltq0ztT5O`, 정본 섹션 `3596:11376`(A 6 · B 4 · C 16 · D 16 · E 17 · F 16 · G 22 · H 9 · I 5 · J 6 · K 8 = 125장). 코드는 `main` `8c91721`.

## 방법

1. Plugin API(읽기 전용)로 125장 각각을 펼쳐, 화면에 놓인 **컴포넌트 인스턴스(마스터 · 변형 값)**와 **인스턴스 밖에 직접 그린 노드(텍스트 스타일 · 면 · 도형)**를 뽑았다. 시스템 상태 바는 뺐다.
2. 쓰인 마스터 60종마다 설명의 `[코드] Android …` 줄을 읽어 코드 이름을 얻고, 그 Composable이 `core/designsystem`에 있는지, 그 화면 파일이 부르는지 grep으로 확인했다.
3. 화면 파일에서 토큰을 거치지 않은 값(`n.dp` · `Color(0x…)` · `RoundedCornerShape(` · `MaterialTheme.` · `fgMuted`)을 세고, 어긋나 보이는 자리는 Figma 노드의 패딩 · 간격 · 크기를 열어 맞춰 봤다.

**하지 않은 것**: Dev Mode의 Compose 코드 패널은 MCP로 읽을 수 없다(직전 기록 `figma-compose-audit-2026-12-09.md`). 기기 · 에뮬레이터 렌더링 비교는 하지 않았다. 간격은 아래에 적은 자리만 값까지 열어 봤다.

## 요약

- Figma 화면이 쓰는 DS 컴포넌트 60종은 모두 코드에 대응 Composable이 있다. `Mate Card`는 Figma 설명이 "Android 없음"이고 코드는 `voice/ui/VoiceCommandPanel`이 그린다.
- 화면 코드에 `Color(0x…)` · `MaterialTheme.` 직접 사용은 0건이다.
- **DS를 쓰지 않거나 값이 어긋난 곳 9건**(아래 "고칠 것").

## 고칠 것

| # | 화면 | Figma | 코드 | 차이 |
| -- | -- | -- | -- | -- |
| 1 | 1e-1 계열 13장 병원 칸 | Icon Box 44 · r12 안에 `Icon/location-pin` 24 | `core/designsystem/component/HospitalCard.kt:108` `MedicalMateIcons.Hospital` | 아이콘이 건물 모양이다(D10 위치 핀 교체 누락). 음성 추천 줄 4곳(`CalendarVoiceSuggestions` · `VisitVoiceSuggestions` ×2 · `IntakeVoiceSuggestions`)도 같은 아이콘 |
| 2 | 1s-1 · 1s-1-TS · TS2 설정 카드 | 카드 좌우 16 (`Card` · `Health Card` pad 6/16 · 4/16) | `SettingRow.kt:166` `CardPaddingHorizontal = 18.dp` | 18 → 16 (D02) |
| 3 | 1s-1 계열 프로필 카드 | `Profile` pad 16 · Copy 간격 2 | `MyProfileScreen.kt:326,328` 위아래 18 · 줄 간격 3 | 18 → 16, 3 → 2 (D02 · D36) |
| 4 | 1j-3 · 1j-3-X · 1j-3-R 머리 | `Head` 아래 16 | `RecordDetailScreen.kt:239` `HeadBottom = 18.dp` | 18 → 16 |
| 5 | 1j-1 · 1j-1-D · D2 · DC · TS · 1j-4 계열 6장의 줄 | `List Row{Type=Badge}` 인스턴스(Show Summary · Show Select) | `card/ui/RecordList.kt` `RecordRow`가 직접 그림 | DS `MedicalMateListRow`에 요약 줄 · 고르기 자리가 없어 화면이 복제했다. 값(r16 · 16/14/16/16 · Card 그림자 · 선택 선 1.5)은 Figma와 같다. 이동 화살표 색이 `fgMuted` |
| 6 | 1r-2 · E · E2 · DC · A · A2 · TS 일정 카드 | `Card{Emphasis=Brand}` pad 20 · 간격 6 · r20 | `CalendarDayScreen.kt` `ScheduleSection`이 `Column`+배경으로 직접 그림 | 값은 같다. `MedicalMateCard`가 최소 높이 116을 강제해 쓰지 않은 것으로 보인다 |
| 7 | 1r-4-T 시간 시트 | 휠 156 · 줄 52 · 띠 48 r14 (Figma도 `Time Wheel` 인스턴스가 아니라 직접 그림) | `ScheduleAddSheets.kt:205` private `TimeWheel` | 값은 Figma와 같다. DS `MedicalMateTimeWheel`(1s-3, 240 · 다섯 줄)과 규격이 달라 둘이 따로 있다. 디자인 트랙 확인 필요 |
| 8 | 1n 홈 흰 시트 | `Elevation/Sheet` 두 겹 | `HomeComponents.kt:147-149` 그림자 값 직접 기재 | `MedicalMateEffects`에 Sheet 토큰이 없다. Float · Card처럼 토큰으로 올릴 것 |
| 9 | 1j-3 계열 머리 배지 | 직접 그린 `Badge` 프레임 22 높이 · pad 2/8 · `Label/M` | DS `MedicalMateBadge`(최소 52×24 · `Label/S`) | 이미 알려진 항목(CLAUDE.md 디자인 트랙 (2)). Figma가 DS Badge를 쓰지 않았다 |

DS 밖 로컬 구현이지만 값이 Figma와 같은 것: 스플래시 `Logo Lockup` L(심볼 48 · 간격 12 · 워드마크 30/40), 로그인 로고(높이 36), 1c-3 답 기다리는 점, 1j-3 타임라인(점 10 · 선 2), 1r-2-A `Next Event`. Figma도 이 자리들을 인스턴스가 아닌 프레임으로 그렸다.

## 화면별 결과

판정: ✅ Figma 인스턴스 전부가 화면 코드의 DS Composable로 그려짐 · ⚠️ 위 "고칠 것" 번호 · 🔍 화면 동작이나 상태가 문서와 다름(아래 "동작 차이").

### A · 진입 (6)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| V2 · 스플래시 `3663:6845` | Logo Lockup{Mono Light, L} | `auth/ui/SplashScreen.kt` 로컬 락업 | ✅ 값 일치(DS 락업 크기 컴포넌트는 없음) |
| V2 · 로그인 `3663:6850` | Logo Lockup{Flat, M} · Social Login Stack | `LoginScreen.kt` `MedicalMateLogo.Lockup` · `MedicalMateSocialLoginButton` | ✅ Stack 대신 버튼 하나(Stack도 카카오 한 줄만 보임) |
| V2-00 ~ V2-03 `4685:15447` ~ `15489` | Onboarding Progress · Onboarding Preview 1~4 · Button Primary L | `OnboardingScreen.kt` · `OnboardingPreview.kt` | ✅ |

### B · 신상정보 (4)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1b-1 · 1b-2 · 1b-3 · 1b-3-T | Nav Bar Detail · Progress Indicator · Chip · Text Field · Tooltip(+Bubble) · Button Primary L | `ProfileSetupScreen.kt` | ✅ |

### C · 홈 (16)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1b-4 `3663:6999` | 로고 조각 두 벡터 | `ProfileCompleteScreen.kt` `MarkUpper` · `MarkLower` | ✅ |
| 1n-2 · 1n-2-TS | Home Banner{1 Today, None} · Card / Action · Empty State · Tab Bar · Toast Success | `HomeScreen.kt` · `HomeBanners.kt` | ⚠️8 |
| 1n-1 · 1n-1-4 · 1n-1-5 · B2 · B3 · B4 · B5 | Home Banner 1~5 · Card / Action · Card / Resume · Section Header · List Row Badge/Default · Card / Schedule · Tab Bar · Notification Dot | 같은 화면 | ⚠️8 · 🔍b |
| 1n-1-M | 위 + Mate Card{Listening Guide} | + `VoiceCommandPanel` | ⚠️8 |
| 1j-4 · D · D2 · DC · TS | Nav Bar Detail+Text · Section Header · List Row Badge · Button Danger · Dialog · Toast | `BriefCardListScreen.kt` · `RecordList.kt` | ⚠️5 |

### D · 증상 정리 (16)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1d `3663:7170` | Progress Indicator · Severity Slider{Level=3} · Notice Info · Button | `IntakeSteps.kt` | ✅ 🔍c |
| 1c-2 음성 · 1c-2 직접 · 1c-3 | Chip · Bubble AI/Patient · Voice Input Mate · Text Field Focus | `IntakeChat.kt` | ✅ |
| 1c-D ~ 1c-D4 | Bubble · Question Row(Default/Selected/Add/Focus/Writing) · Text Field · Button | `IntakeQuestionRows.kt` | ✅ |
| 1c-5 | Nav Bar · 상태 원 72 + check-circle 32 · Button Primary + Outline | `IntakeDoneScreen.kt` `MedicalMateStatusIconBadge` | ✅ |
| 1m-B 6장 | Nav Bar Detail+Text(건너뛰기) · Search Field · Option Row · Empty State · Button(Disabled) · Toast Warning | `visit/ui/HospitalPickScreen.kt` | ✅ |

### E · 브리핑 카드 (17)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1e-1 진료 전 · 진료 지남 · 일정 없음 2장 · T · S · TS · TS2 · TS3 · Q4 · Q5 | Badge · Icon Button S · Divider · KV Row · Severity Readout · Tooltip · Notice Warning · Callout · Section Header · 병원 칸 · Button · Toast | `BriefCardScreen.kt` · `BriefCardBlock.kt` · `HospitalCard.kt` | ⚠️1 |
| 1e-1-E · E2 · A · A2 · DC | KV Row Editing · Icon Button · Callout · Button Danger · Dialog | 같은 화면 | ⚠️1 · 🔍d |
| 1e-1-X | Overlay Scrim · Export Preview · Toggle On · Button Primary + Outline | `BriefCardExportSheet.kt` | ✅ |

### F · 진료 후 (16)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1p 2장 · 1p-T | 병원 카드(pad 16 · location-pin) · Text Area · Icon Button Solid L(FAB) · Voice Input Mate · Button | `VisitNoteScreen.kt` | ✅ |
| 1q-1 · T · E · E2 · DC · TS | Divider · KV Row(Editing) · Tooltip · Button · Dialog · Toast | `VisitRecordScreen.kt` · `VisitRecordCard.kt` | ✅ |
| 1m-12 | Option Row Selected · Button Primary + Outline | `ClinicConfirmScreen.kt` | ✅ |
| 1m 6장 | Search Field · Option Row · Empty State · Button Text M · Button(Disabled) · Toast Warning | `HospitalPickScreen.kt` | ✅ |

### G · 캘린더 · 일정 추가 (22)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1r-1 · 일정 없을 때 · S · TS · TS2 | Nav Bar Root · Icon Button · Calendar Grid · Section Header · List Row · Tab Bar · FAB · Toast · 시트 | `CalendarMonthScreen.kt` | ✅ |
| 1r-4 · S · B · D · C 4장 · TS | Picker 칸 · Card Pick · Checkbox · Button Text L/M · Button(Disabled) · Step Row · Illustration / Share Sheet · Calendar Grid · Toast | `ScheduleAddScreen.kt` · `ScheduleAddSheets.kt` · `ScheduleAddGuideSheet.kt` | ✅ 🔍a |
| 1r-4-T | 시간 시트(직접 그린 휠) | `ScheduleAddSheets.kt` | ⚠️7 |
| 1r-2 · E · E2 · DC · A · A2 · TS | Card Brand · Section Header · List Row · Checkbox · Empty State · Button Danger/Outline M · Dialog · Toast | `CalendarDayScreen.kt` | ⚠️6 |

### H · 기록 (9)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1j-1 · D · D2 · DC · TS | Nav Bar Root/Detail · Section Header · List Row Badge · Button Danger · Dialog · Toast · Tab Bar | `RecordScreen.kt` · `RecordList.kt` | ⚠️5 |
| 1j-2 | Nav Bar Root · Empty State · Tab Bar | `RecordScreen.kt` | ✅ |
| 1j-3 · X · R | 머리 배지 · 타임라인 블록 · Severity Readout · Notice · Callout | `RecordDetailScreen.kt` · `RecordDetailStep.kt` | ⚠️4 · ⚠️9 |

### I · 내 정보 (5)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1s-1 · TS · TS2 | Avatar · Section Header · KV Row · Setting Row Toggle/Navigation · Notice Warning · Toast | `MyProfileScreen.kt` · `SettingRow.kt` | ⚠️2 · ⚠️3 |
| 1s-2 | Nav Bar Close · Notice Info · Chip · Button Primary + Outline | `HealthEditScreen.kt` | ✅ 🔍e |
| 1s-3 | Section Header · Setting Row Value · Time Wheel · Hint Row · Button | `ReminderTimeScreen.kt` | ✅ |

### J · 헤이 메이트 (6)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1n-1-M2 · M2-1 · M2-2 · M2-3 · M3 · 1r-1-M4 | 홈/캘린더 + Mate Card{Speaking/Answer/Navigate} | `voice/ui/VoiceCommandPanel.kt` | ✅ Answer는 명령이 없어 쓰지 않음(CLAUDE.md). J의 최근 카드 묶음은 Divider로 한 카드인데 C 섹션은 따로 뜬 두 장(#326이 C를 따름) |

### K · 알림 (8)

| 화면 | Figma 컴포넌트 | 코드 | 판정 |
| -- | -- | -- | -- |
| 1n-3 · 1n-3-2 · 3 · 4 · 5 · 6 · TS · TS2 | Nav Bar Detail+Text · Tabs · Notification Row · Empty State(NoRecord/Offline) · spinner · Toast | `notification/ui/NotificationHistoryScreen.kt` | ✅ 🔍b |

## 동작 차이 (DS 사용과 별개로 남은 것)

- a. 1r-4 저장 버튼: 문서는 날짜만 필수, 코드는 병원 · 날짜 · 카드 필수(#312 사용자 결정). 보류.
- b. 알림: 화면은 있으나 홈 벨에서 연결되지 않고 이력 데이터 · 읽음 · 벨 점 켜기가 없다. 저장 위치 결정 대기.
- c. 1d: Figma 화면은 Level=3을 그렸고 코드 기본값도 3이다. 가이드는 고르기 전 `Level=None`에서 시작하라고 한다(정본 화면에 None 장은 없다).
- d. 1e-1-A · A2 새 질문 칸: 테두리 `border/primary` · 회색 번호 · "질문을 적어주세요"가 코드에 없다(지금 안내 "물어볼 것을 적어주세요").
- e. 1s-2: 고친 내용이 있을 때 나가면 "저장하지 않고 나갈까요?" Dialog가 코드에 없다(D37).
