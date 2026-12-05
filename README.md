# baseballUI

야구 전용 안드로이드 홈 (Kotlin + Jetpack Compose). 폰/태블릿 대응, 잠금 없음.

- 상단: 마이팀 경기 (정규=내 팀 / 포스트시즌=포시 경기 / 올스타=올스타전 / 시즌 종료=빈 상태)
- 중단: KBO 팀 순위 (koreabaseball.com 크롤링, Jsoup, 5분 갱신, 마이팀 하이라이트)
- 하단: TVING / Google 바로가기 (앱 → Play 스토어 → 웹 순 폴백)
- 레이아웃: 폭 < 600dp 세로 1단, ≥ 600dp 좌우 2단

## TODO
- `GameRepository` 실제 구현 (KBO 일정/스코어, 시즌 국면 판별) — 지금은 `DemoGameRepository`
- 순위 파서는 `table.tData` 기준, 실제 HTML로 검증 필요
