package com.rafagguerino.receitafacil.ui.favoritas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.ui.UiState
import com.rafagguerino.receitafacil.ui.componentes.BarraSuperior
import com.rafagguerino.receitafacil.ui.componentes.EstadoCarregando
import com.rafagguerino.receitafacil.ui.componentes.EstadoErro
import com.rafagguerino.receitafacil.ui.componentes.EstadoVazio
import com.rafagguerino.receitafacil.ui.lista.ListaDeReceitas

/** Tela 3: somente as receitas favoritas. */
@Composable
fun FavoritasScreen(
    viewModel: FavoritasViewModel,
    onAbrirReceita: (Int) -> Unit,
    onVoltar: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.titulo_favoritas),
                onVoltar = onVoltar
            )
        }
    ) { paddingInterno ->
        Box(modifier = Modifier.padding(paddingInterno)) {
            when (val atual = estado) {
                UiState.Carregando -> EstadoCarregando()
                is UiState.Erro -> EstadoErro(
                    mensagem = stringResource(atual.mensagemRes),
                    onTentarNovamente = viewModel::carregar
                )
                UiState.Vazio -> EstadoVazio(stringResource(R.string.msg_sem_favoritas))
                is UiState.Sucesso -> ListaDeReceitas(
                    receitas = atual.dados,
                    // nesta tela todas são favoritas
                    favoritos = atual.dados.map { it.id }.toSet(),
                    onAbrirReceita = onAbrirReceita
                )
            }
        }
    }
}
