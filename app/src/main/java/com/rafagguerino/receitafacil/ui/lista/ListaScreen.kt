package com.rafagguerino.receitafacil.ui.lista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.model.Receita
import com.rafagguerino.receitafacil.ui.UiState
import com.rafagguerino.receitafacil.ui.componentes.BarraSuperior
import com.rafagguerino.receitafacil.ui.componentes.CardReceita
import com.rafagguerino.receitafacil.ui.componentes.EstadoCarregando
import com.rafagguerino.receitafacil.ui.componentes.EstadoErro
import com.rafagguerino.receitafacil.ui.componentes.EstadoVazio

/** Tela 1: lista de receitas com busca e filtro por categoria. */
@Composable
fun ListaScreen(
    viewModel: ListaViewModel,
    onAbrirReceita: (Int) -> Unit,
    onAbrirFavoritas: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var menuAberto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BarraSuperior(
                acoes = {
                    IconButton(onClick = onAbrirFavoritas) {
                        Icon(
                            painter = painterResource(R.drawable.ic_estrela),
                            contentDescription = stringResource(R.string.titulo_favoritas)
                        )
                    }
                    IconButton(onClick = { menuAberto = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_mais_opcoes),
                            contentDescription = stringResource(R.string.desc_mais_opcoes)
                        )
                    }
                    DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.acao_recarregar)) },
                            onClick = {
                                menuAberto = false
                                viewModel.carregar()
                            }
                        )
                        // Só para demonstrar o estado de erro em sala
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.acao_simular_erro)) },
                            onClick = {
                                menuAberto = false
                                viewModel.carregar(simularErro = true)
                            }
                        )
                    }
                }
            )
        }
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
        ) {
            OutlinedTextField(
                value = viewModel.busca,
                onValueChange = viewModel::alterarBusca,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                placeholder = { Text(stringResource(R.string.hint_busca)) },
                leadingIcon = {
                    Icon(painter = painterResource(R.drawable.ic_busca), contentDescription = null)
                },
                singleLine = true
            )

            FiltroCategorias(
                categorias = uiState.categorias,
                selecionada = uiState.categoriaSelecionada,
                onSelecionar = viewModel::selecionarCategoria
            )

            Box(modifier = Modifier.weight(1f)) {
                when (val estado = uiState.estado) {
                    UiState.Carregando -> EstadoCarregando()
                    is UiState.Erro -> EstadoErro(
                        mensagem = stringResource(estado.mensagemRes),
                        onTentarNovamente = { viewModel.carregar() }
                    )
                    UiState.Vazio -> EstadoVazio(stringResource(R.string.msg_nenhuma_receita))
                    is UiState.Sucesso -> ListaDeReceitas(
                        receitas = estado.dados,
                        favoritos = uiState.favoritos,
                        onAbrirReceita = onAbrirReceita
                    )
                }
            }
        }
    }
}

/** LazyRow com os chips de categoria ("Todas" + uma por categoria). */
@Composable
private fun FiltroCategorias(
    categorias: List<String>,
    selecionada: String?,
    onSelecionar: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selecionada == null,
                onClick = { onSelecionar(null) },
                label = { Text(stringResource(R.string.filtro_todas)) }
            )
        }
        items(categorias) { categoria ->
            FilterChip(
                selected = categoria == selecionada,
                onClick = { onSelecionar(categoria) },
                label = { Text(categoria) }
            )
        }
    }
}

/** LazyColumn com os cards das receitas. Reutilizada pela tela de favoritas. */
@Composable
fun ListaDeReceitas(
    receitas: List<Receita>,
    favoritos: Set<Int>,
    onAbrirReceita: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(receitas, key = { it.id }) { receita ->
            CardReceita(
                receita = receita,
                favorita = receita.id in favoritos,
                onClick = { onAbrirReceita(receita.id) }
            )
        }
    }
}
