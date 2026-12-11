package com.rafagguerino.receitafacil.ui

import androidx.annotation.StringRes
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.data.ReceitaRepository
import com.rafagguerino.receitafacil.model.Receita
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException

/** Estados possíveis de uma operação assíncrona exibida na tela. */
sealed interface UiState<out T> {
    data object Carregando : UiState<Nothing>
    data class Sucesso<T>(val dados: T) : UiState<T>
    data object Vazio : UiState<Nothing>
    data class Erro(@StringRes val mensagemRes: Int) : UiState<Nothing>
}

/**
 * Carrega as receitas e converte o resultado em [UiState].
 * Só a mensagem genérica (um recurso de texto) vai para a tela; os detalhes da
 * exceção não são exibidos nem gravados em log.
 */
suspend fun ReceitaRepository.carregarComoEstado(
    simularErro: Boolean = false
): UiState<List<Receita>> =
    try {
        val receitas = carregarReceitas(simularErro)
        if (receitas.isEmpty()) UiState.Vazio else UiState.Sucesso(receitas)
    } catch (e: CancellationException) {
        throw e // cancelamento da coroutine não é erro: repassa
    } catch (e: IOException) {
        UiState.Erro(R.string.erro_carregar_receitas)
    } catch (e: SerializationException) {
        UiState.Erro(R.string.erro_dados_invalidos)
    }
