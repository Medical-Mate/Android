# 디자인 QA 노트 — MedicalMate (Android)

이 프로젝트에서만 맞는 것을 적는다. QA를 시작할 때 CLAUDE.md 0절과 함께 먼저 읽는다.

## 기준

- 정본: 와이어프레임 A~K와 Z 모션 `3596:11376`, 디자인 시스템 `291:636`. 최신 전달 묶음이 있으면 `00-먼저-읽어주세요.md` 순서로 본다.
- 저장소의 `DESIGN.md` · `DESIGN-SYSTEM.md` · `COMPONENT_MAP.md`는 10월 기록을 포함한다. 어긋나면 Figma가 우선이다.
- 보지 않을 곳: `Archive · 참고 (앱 미사용)` · `수정 중` 섹션, 이름이 `.` · `.[구]` · `_`로 시작하는 컴포넌트와 스타일.
- 컴포넌트 짝: `COMPONENT_MAP.json`의 `nodeId` ↔ `source`. 새 마스터가 게시됐으면 표부터 다시 만든다.
- 지난 보고서: `design-snapshots/_report/ds-qa-2026-12-10.md`, `screen-qa-2026-12-10.md`(#360 · #361 · #362). `design-qa/reports/2026-12-15-all.md`(#363 · #364).

## 일부러 다르게 둔 것

CLAUDE.md 8절에 "사용자 결정"으로 적힌 것이 모두 여기에 든다. 그쪽을 고치고 여기에 옮겨 적지 않는다.

## 자주 틀리는 자리

- Nav Bar 면은 모든 프레임이 `bg/surface` 100%다. 코드에 `GLASS`가 남아 있는지 본다.
- Footer는 `MedicalMateFooter`를 쓴다. 네 스타일 모두 위쪽 선이 없다.
- Content 위 `contentTop` 20 · 아래 16 · 블록 사이 14.
- 크기가 같아 헷갈리는 글자: `Body/L` · `Heading/S` · `Body/L Strong`(17), `Label/M` · `Body/S Strong`(13).
- 글자색: `fg/subtle`과 `fg/tertiary`, `fg/primary`와 `fg/link`.
- 사용 중지 아이콘: `Hospital`(건물+십자) · `heart-pulse` · `Pill`.
- 상단 바: 1r-4는 닫기(X), 1j-1 편집은 왼쪽이 비고 오른쪽이 "취소"다(2026-12-15 디자인 답변으로 Figma도 고침). 1r-4-C는 Figma가 ‹인데 앱은 같은 화면이라 X다.
- 카드의 축 이름은 시안의 예시가 아니라 AI 저장소 `docs/api-previsit.md`의 표를 본다.
- Text Area는 Text Field와 면이 다르다. 그림자가 없고 선으로 세우며, 비었을 때만 `bg/subtle`이다.
- `Badge`에 최소 폭 52가 있다. 짧은 글자를 넣은 자리의 폭을 본다.
- `KV Row`의 강조는 미리보기가 아니라 실제 데이터(`CardMapping` · `RecordDetailViewModel`)에서 켜지는지 본다.
- 두 겹 그림자는 `MedicalMateEffects`의 `*Wide` · `*Tight`와 `dropShadow`를 쓴다.
- `strings.xml`의 `"`는 `\"`로 적는다. 그냥 적으면 화면에서 사라진다.
- M3 `Switch`는 손잡이 내용의 폭이 0이면 꺼짐 손잡이를 작게 그린다. 빈 람다로는 안 되고 크기 있는 `Spacer`를 둔다.
- `ModalBottomSheet`의 `modifier`에 그림자를 걸면 시트를 따라 움직이지 않는다.
- `ModalBottomSheet`의 열고 닫는 길이는 material3 1.4.0에서 바꿀 수 없다(`MotionScheme`이 `internal`). 버전을 올릴 때 시안의 0.3초 `EASE_OUT`을 넣는다.
- 모션은 프레임의 `reactions`를 모두 뽑아 대조한다. 전환이 없는 이동은 값이 빠진 것이 아니라 바로 바뀌는 것이다. 뒤로 가기(`BACK`)는 온 길의 전환을 되감는다.
- `AnimatedContent`에 `fillMaxSize`를 주면 안의 내용도 그 크기로 늘어난다. 가운데 둘 것은 안에서 `Box`로 감싼다.
- 폭을 고정한 글자 자리는 글꼴 배율 1.15에서도 본다.
- 일정 삭제 확인 창: 진료 후 기록이 있으면 "진료 후 기록도 함께 사라져요"를 한 줄 더 적는다. 시안에 없는 문구다(2026-12-16 사용자 결정).
- 일정 추가에서 연 병원 찾기는 제목 아래 설명을 비운다. 건너뛰기가 없고 일정에는 주소가 남지 않는다. 시안에 없는 자리다.
- 빈 상태는 상단 바 아래 남은 높이의 가운데다. `MedicalMateEmptyState`에 `weight(1f)`를 바로 준다.
- 스크롤을 글의 끝에 맞출 때는 글이 아니라 `ScrollState.maxValue` · `viewportSize`가 바뀐 때를 본다. 글이 바뀐 때는 아직 자라기 전이다.
- 화면은 `composable`이 아니라 `screenDestination`으로 등록한다. 겹쳐 바뀌는 동안 화면은 제 크기로 잘려 그려져서, 안전 영역을 그래프 밖에서 밀면 상태 바 뒤에 그린 것이 전환이 끝나야 나타난다.

## 수정과 PR

- 브랜치는 `develop`에서 따고 PR도 `develop`으로 낸다. 디자인 시스템과 화면은 PR을 나눈다.
- 서술이 바뀌면 CLAUDE.md 8절 · `COMPONENT_MAP` · 관련 주석 · 테스트를 함께 고친다.
- `design-diff accept`와 병합은 사람이 한다.
