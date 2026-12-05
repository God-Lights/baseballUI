package com.godlights.baseballui.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.godlights.baseballui.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val myTeam: Team,
    val phase: SeasonPhase = SeasonPhase.REGULAR,
    val game: Game? = null,
    val standings: List<StandingRow> = emptyList(),
    val standingsError: Boolean = false,
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val store = MyTeamStore(app)
    private val games: GameRepository = KboGameRepository()
    private val standings = StandingsRepository()

    private val _state = MutableStateFlow(HomeState(myTeam = store.get()))
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                refreshGame()
                // 진행 중이면 10초, 아니면 1분 간격
                delay(if (_state.value.game?.status == GameStatus.LIVE) 10_000 else 60_000)
            }
        }
        viewModelScope.launch { while (true) { refreshStandings(); delay(300_000) } }
    }

    fun setMyTeam(t: Team) {
        store.set(t)
        _state.update { it.copy(myTeam = t) }
        viewModelScope.launch { refreshGame() }
    }

    private suspend fun refreshGame() {
        // 실패 시 직전 화면 유지
        games.featured(_state.value.myTeam).onSuccess { f ->
            _state.update { it.copy(phase = f.phase, game = f.game) }
        }
    }

    private suspend fun refreshStandings() {
        standings.fetch()
            .onSuccess { rows -> _state.update { it.copy(standings = rows, standingsError = false) } }
            .onFailure { _state.update { s -> s.copy(standingsError = true) } }
    }
}
