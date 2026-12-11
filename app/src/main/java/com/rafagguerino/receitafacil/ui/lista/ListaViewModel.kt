package com.rafagguerino.receitafacil.ui.lista

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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

/** Tudo o que a tela de lista precisa para se desenhar. */
data class ListaUiState(
    val estado: UiState<List<Receita>> = UiState.Carregando,
    val categorias: List<String> = emptyList(),
    val categoriaSelecionada: String? = null, // null = "Todas"
    val favoritos: Set<Int> = emptySet()
)

class ListaViewModel(
    private val receitaRepository: ReceitaRepository,
    favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val carregamento = MutableStateFlow<UiState<List<Receita>>>(UiState.Carregando)
    private val categoriaSelecionada = MutableStateFlow<String?>(null)

    /** Texto da busca. Fica em um State do Compose para o TextField não "pular" o cursor. */
    var busca by mutableStateOf("")
        private set

    val uiState: StateFlow<ListaUiState> = combine(
        carregamento,
        snapshotFlow { busca },
        categoriaSelecionada,
        favoritosRepository.favoritos
    ) { carga, termo, categoria, favoritos ->
        val todas = (carga as? UiState.Sucesso)?.dados.orEmpty()
        val estado = when (carga) {
            is UiState.Sucesso -> {
                val filtradas = carga.dados.filter { receita ->
                    (categoria == null || receita.categoria == categoria) &&
                        receita.nome.contains(termo.trim(), ignoreCase = true)
                }
                if (filtradas.isEmpty()) UiState.Vazio else UiState.Sucesso(filtradas)
            }
            else -> carga
        }
        ListaUiState(
            estado = estado,
            categorias = todas.map { it.categoria }.distinct(),
            categoriaSelecionada = categoria,
            favoritos = favoritos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListaUiState()
    )

    init {
        carregar()
    }

    /** Carrega (ou recarrega) as receitas em uma coroutine. */
    fun carregar(simularErro: Boolean = false) {
        viewModelScope.launch {
            carregamento.value = UiState.Carregando
            carregamento.value = receitaRepository.carregarComoEstado(simularErro)
        }
    }

    fun alterarBusca(texto: String) {
        busca = texto
    }

    /** Seleciona uma categoria; null volta para "Todas". */
    fun selecionarCategoria(categoria: String?) {
        categoriaSelecionada.value = categoria
    }
}
