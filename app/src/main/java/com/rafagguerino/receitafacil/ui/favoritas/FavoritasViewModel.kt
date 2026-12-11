package com.rafagguerino.receitafacil.ui.favoritas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafagguerino.receitafacil.data.FavoritosRepository
import com.rafagguerino.receitafacil.data.ReceitaRepository
import com.rafagguerino.receitafacil.model.Receita
import com.rafagguerino.receitafacil.ui.UiState
import com.rafagguerino.receitafacil.ui.carregarComoEstado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritasViewModel(
    private val receitaRepository: ReceitaRepository,
    favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val carregamento = MutableStateFlow<UiState<List<Receita>>>(UiState.Carregando)

    /** Só as receitas favoritas; [UiState.Vazio] quando nenhuma foi favoritada. */
    val estado: StateFlow<UiState<List<Receita>>> = combine(
        carregamento,
        favoritosRepository.favoritos
    ) { carga, favoritos ->
        when (carga) {
            is UiState.Sucesso -> {
                val favoritas = carga.dados.filter { it.id in favoritos }
                if (favoritas.isEmpty()) UiState.Vazio else UiState.Sucesso(favoritas)
            }
            else -> carga
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Carregando
    )

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            carregamento.value = UiState.Carregando
            carregamento.value = receitaRepository.carregarComoEstado()
        }
    }
}
