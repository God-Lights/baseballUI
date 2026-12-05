package com.godlights.baseballui.ui.features

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godlights.baseballui.ui.SubScreen
import com.godlights.baseballui.ui.theme.BB

private val terms = listOf(
    "타율" to "안타 ÷ 타수. 3할이면 좋은 타자.",
    "출루율(OBP)" to "(안타+볼넷+몸에 맞는 볼) ÷ (타수+볼넷+몸에 맞는 볼+희생플라이).",
    "장타율(SLG)" to "루타 ÷ 타수. 단타 1, 2루타 2, 3루타 3, 홈런 4로 계산한 평균 루타.",
    "OPS" to "출루율 + 장타율. 타자의 종합 생산력.",
    "평균자책점(ERA)" to "투수가 9이닝 동안 내주는 자책점 평균.",
    "WHIP" to "이닝당 출루 허용. (볼넷+피안타) ÷ 이닝.",
    "세이브" to "리드를 지킨 채 경기를 끝낸 마무리 투수에게 주는 기록.",
    "홀드" to "리드 상황에서 등판해 다음 투수에게 리드를 넘긴 중간계투의 기록.",
    "퀄리티 스타트(QS)" to "선발이 6이닝 이상 던지고 자책점 3점 이하.",
    "자책점" to "수비 실책 없이 투수 책임으로 내준 점수.",
    "병살타" to "타구 하나로 아웃 두 개가 되는 것.",
    "희생번트" to "주자를 진루시키려고 일부러 번트를 대 아웃이 되는 것. 타수에 안 잡힘.",
    "희생플라이" to "외야 뜬공으로 아웃되면서 3루 주자가 홈인하는 것. 타수에 안 잡힘.",
    "인필드 플라이" to "무사/1사 주자 1·2루 또는 만루에서 내야 뜬공이면 타자 자동 아웃.",
    "스트라이크 존" to "타자의 무릎~가슴 사이, 홈플레이트 위를 지나는 공의 통과 구역.",
    "노히트 노런" to "한 경기에서 한 팀을 안타 없이 막은 완투. 볼넷은 허용될 수 있음.",
    "퍼펙트게임" to "상대 타자 누구도 1루에 못 나가게 막은 완투.",
    "사이클링 히트" to "한 경기에서 단타·2루타·3루타·홈런을 모두 친 것.",
    "콜드게임" to "점수 차가 크거나 우천 등으로 정식 이닝 종료 전에 끝난 경기.",
    "와일드카드" to "정규시즌 4·5위 팀이 치르는 포스트시즌 첫 단계(4위가 1승 어드밴티지).",
    "준플레이오프" to "와일드카드 승자와 3위가 맞붙는 5전 3선승제.",
    "플레이오프" to "준PO 승자와 2위가 맞붙는 5전 3선승제.",
    "한국시리즈" to "정규시즌 1위와 플레이오프 승자가 겨루는 7전 4선승제 결승.",
    "ABS" to "자동 투구 판정 시스템(로봇 심판). 스트라이크/볼을 기계가 판정.",
    "피치 클락" to "투수·타자가 제한 시간 안에 투구·타격 준비를 하게 하는 규정.",
)

@Composable
fun GlossaryScreen(onBack: () -> Unit) {
    var q by remember { mutableStateOf("") }
    SubScreen("야구 용어", onBack) {
        OutlinedTextField(q, { q = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("검색") })
        Spacer(Modifier.height(8.dp))
        val list = terms.filter { q.isBlank() || it.first.contains(q, true) || it.second.contains(q, true) }
        LazyColumn {
            items(list) { (k, v) ->
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text(k, color = BB.Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(v, color = BB.Chalk, fontSize = 14.sp)
                }
            }
        }
    }
}
