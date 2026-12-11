package com.rafagguerino.receitafacil.ui.detalhe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.data.FavoritosRepository
import com.rafagguerino.receitafacil.data.ReceitaRepository
import com.rafagguerino.receitafacil.model.Receita
import com.rafagguerino.receitafacil.ui.UiState
import com.rafagguerino.receitafacil.ui.carregarComoEstado
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Mensagem exibida uma única vez (Snackbar) depois de favoritar/desfavoritar. */
data class MensagemFavorito(val nomeReceita: String, val adicionada: Boolean)

class DetalheViewModel(
    private val receitaId: Int,
    private val receitaRepository: ReceitaRepository,
    private val favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Receita>>(UiState.Carregando)
    val estado: StateFlow<UiState<Receita>> = _estado.asStateFlow()

    val favorita: StateFlow<Boolean> = favoritosRepository.favoritos
        .map { receitaId in it }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = receitaId in favoritosRepository.favoritos.value
        )

    // Channel: cada mensagem é consumida uma única vez pela tela
    private val _mensagens = Channel<MensagemFavorito>(Channel.BUFFERED)
    val mensagens: Flow<MensagemFavorito> = _mensagens.receiveAsFlow()

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _estado.value = UiState.Carregando
            _estado.value = when (val carga = receitaRepository.carregarComoEstado()) {
                is UiState.Sucesso -> {
                    val receita = carga.dados.firstOrNull { it.id == receitaId }
                    if (receita == null) UiState.Erro(R.string.erro_receita_nao_encontrada)
                    else UiState.Sucesso(receita)
                }
                UiState.Vazio -> UiState.Erro(R.string.erro_receita_nao_encontrada)
                is UiState.Erro -> carga
                UiState.Carregando -> UiState.Carregando
            }
        }
    }

    fun alternarFavorito() {
        val receita = (_estado.value as? UiState.Sucesso)?.dados ?: return
        viewModelScope.launch {
            val adicionada = favoritosRepository.alternar(receita.id)
            _mensagens.send(MensagemFavorito(receita.nome, adicionada))
        }
    }
}
