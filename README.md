# baseballUI

야구 전용 안드로이드 홈(런처) 앱 (Kotlin + Jetpack Compose). 폰/태블릿 대응, 잠금 없음. 설치 후 홈 버튼 → "항상" 선택으로 기본 홈 지정.

- 상단: 마이팀 경기 (정규=내 팀 / 포스트시즌=포시 경기 / 올스타=올스타전 / 시즌 종료=빈 상태)
- 중단: KBO 팀 순위 (koreabaseball.com 크롤링, Jsoup, 5분 갱신, 마이팀 하이라이트)
- 하단: TVING / Google 바로가기 (앱 → Play 스토어 → 웹 순 폴백)
- 레이아웃: 폭 < 600dp 세로 1단, ≥ 600dp 좌우 2단

- 부가기능: 선수 도감(KBO 선수 검색/프로필/시즌 기록) · 구속 판독기(탭 스톱워치 추정) · 숫자야구 · 야구 용어 사전
  (`ui/AppRoot.kt`의 `Feature` enum에 항목 추가 + `when` 분기로 새 기능 추가)
- 실시간: KBO 게임센터 API(`ws/Main.asmx/GetKboGameList`) — 이닝/BSO/주자/현재 투수·타자/TV 채널, 진행 중 10초 갱신

## TODO
- 시즌 중 검증 필요: 진행 중 상태값(`GAME_STATE_SC`=2 가정; 1=경기 전, 3=종료, 4=취소는 확인), 올스타전(`SR_ID`=8) 응답
