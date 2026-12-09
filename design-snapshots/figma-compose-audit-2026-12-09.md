# Figma 정본(A–K) ↔ Compose 컴포넌트 대조 · 2026-12-09

기준: Figma `OWKWtDt8lLQLmltq0ztT5O`, 정본 `3596:11376`(섹션 A `3663:6844` … K `4769:16444`), DS `291:636`.

## 접근 범위

- Figma MCP는 `clientFrameworks=jetpack-compose`를 줘도 React+Tailwind만 돌려준다. Code Connect 맵은 비어 있다. **Dev Mode의 Android/Compose 코드 패널은 MCP로 읽을 수 없다**(브라우저 Dev Mode 로그인이 필요).
- 대신 다음 둘로 대조했다.
  1. Plugin API(읽기 전용)로 A–K 섹션 각 프레임의 인스턴스를 모두 펼친 목록. 마스터, 변형, 마스터 설명의 `[코드] Android …` 줄이 들어 있다.
  2. 그 이름과 변형을 코드 호출부에서 grep으로 찾았다.
- 이번에 대조한 것은 **컴포넌트 존재, 변형(Type/Size/State), 효과**다. 간격과 토큰은 아래 표에 적은 곳만 값까지 열어 봤다. 125장 전체의 간격·토큰 대조는 아직 하지 않았다.
- 화면을 다시 그려 보는 확인은 하지 못했다(연결된 기기와 에뮬레이터가 없음).

## 결과

| 화면 | Figma | 코드 위치 | 판정 |
| -- | -- | -- | -- |
| 1p · 1r-1 FAB | `Icon Button` Solid L + `Elevation/Float`(`3663:14374` · `3663:15395`) | `core/designsystem/component/Fab.kt` | **고침**: M3 6dp 그림자를 `floatWide`·`floatTight` 두 겹으로 바꿈 |
| 1r-2-A 시간 정하고 확정하기 | `Button` Outline M, 면 `bg/surface` · 선 `border/strong`(`3663:15492`) | `calendar/ui/CalendarDayScreen.kt` 다음 일정 카드 | **고침**: TONAL → OUTLINE |
| 1n-3 계열 Tabs | `Tabs`(`4781:18569`), 코드에 없음 | `notification/ui/NotificationHistoryScreen.kt` | **고침**: DS `MedicalMateTabs`를 새로 만들고 화면의 private 구현을 대체 |
| 1n-3 계열 Notification Row | `Notification Row`(`4768:3683`), 코드에 없음 | 같은 화면 | **고침**: DS `MedicalMateNotificationRow`를 새로 만듦. Meta는 `FlowRow` SpaceBetween에서 Figma처럼 분류(채움)·시각·점 간격 6으로 |
| 홈 벨 점 | `Notification Dot`(`4768:3759`), 코드에 없음 | `core/designsystem/component/HomeBanner.kt` | **고침**: DS `MedicalMateNotificationDot`으로 뺌. 값(8 · `red/500` · 흰 1 · 중심 (18,6))은 원래 같았음. 읽지 않음 표시는 계속 꺼 둠(사용자 보류 항목) |
| Toast 15곳 | `Toast`(`4810:3662`): `bg/inverse-soft`, 반경 14, Float, 12/16, 간격 8 | `core/designsystem/component/Toast.kt` | 일치 |
| 1r-4 예약 문자 안내 · 1m 병원 없이 기록하기 | `Button` Text M | `ScheduleAddScreen.kt`, `HospitalPickScreen.kt` | 일치 |
| 1m-B 상단 건너뛰기 | Nav Bar Trailing=Text "건너뛰기"(`5117:12042`) | `HospitalPickScreen.kt` `canSkipBeforeVisit` | 일치 |
| 1e-1-X 가리기 줄 | `Toggle` On, 라벨은 컴포넌트 밖 | `BriefCardExportSheet.kt` `MedicalMateSwitch` | 일치(`MedicalMateToggle`은 화면에서 쓰지 않음) |
| 로그인 | `Social Login Stack`(카카오 한 줄만 보임) + `Logo Lockup` Flat M | `LoginScreen.kt`: 버튼 단독, `MedicalMateLogo.Lockup` drawable | 미확인: 겉모양은 같지만 Stack과 Lockup Size 컴포넌트는 쓰지 않음. 로고 크기 값은 열어 보지 않음 |
| V2 스플래시 | `Logo Lockup` Mono Light **L** | `SplashScreen.kt` `MedicalMateLogo.Mark` | 미확인: 코드는 심볼만 그리는 것으로 보임. 다음 차례에 값을 열어 볼 것 |
| V2-00~03 온보딩 | `Onboarding Preview / 1–4`(254×401 자동 재생), 옛 `Illustration`은 숨김 | `profile/ui/OnboardingPreview.kt` | **고침(사용자 결정: 미리보기로 새로 만듦)**: 레이어별 3배 래스터 + 프로토타입 시간 · 상태 값. 에뮬레이터에서 1 · 3 · 4장과 3 · 4의 마지막 상태를 Figma와 대조 |
| J 메이트 카드 Speaking/Answer/Navigate | `[코드] 없음` | `MateCard` | 미확인: Answer는 알아듣는 명령이 없어 쓰지 않는다(CLAUDE.md) |

## 이번 변경으로 생긴 것

- `core/designsystem/component/Tabs.kt`, `NotificationRow.kt`, `NotificationDot.kt`. `COMPONENT_MAP.md`는 생성되는 표라 손대지 않았다. 다시 생성해야 한다.

## 검증

- `ktlintCheck` · `lintDebug` · `testDebugUnitTest` · `assembleDebug` 통과.
- `detekt` 실패. 이번에 건드리지 않은 함수에서 난다(`HospitalPickScreen`, `CalendarViewModel`, `CalendarDayScreen`의 `LongMethod` 등). 작업 트리에 있던 커밋 안 된 변경에서 온 것이다.
