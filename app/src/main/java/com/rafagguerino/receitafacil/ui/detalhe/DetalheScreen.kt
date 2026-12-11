package com.rafagguerino.receitafacil.ui.detalhe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.model.Receita
import com.rafagguerino.receitafacil.ui.UiState
import com.rafagguerino.receitafacil.ui.componentes.BarraSuperior
import com.rafagguerino.receitafacil.ui.componentes.EstadoCarregando
import com.rafagguerino.receitafacil.ui.componentes.EstadoErro
import com.rafagguerino.receitafacil.ui.componentes.EstadoVazio
import com.rafagguerino.receitafacil.ui.componentes.ImagemReceita
import com.rafagguerino.receitafacil.ui.componentes.SeloFavorita

/** Tela 2: detalhe da receita, com botão de favoritar. */
@Composable
fun DetalheScreen(
    viewModel: DetalheViewModel,
    onVoltar: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val favorita by viewModel.favorita.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Mostra a mensagem de favorito adicionado/removido (evento único vindo do ViewModel)
    LaunchedEffect(viewModel) {
        viewModel.mensagens.collect { mensagem ->
            val texto = if (mensagem.adicionada) R.string.msg_favorito_adicionado
            else R.string.msg_favorito_removido
            snackbarHostState.showSnackbar(context.getString(texto, mensagem.nomeReceita))
        }
    }

    Scaffold(
        topBar = { BarraSuperior(onVoltar = onVoltar) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // O botão só aparece quando a receita foi carregada
            if (estado is UiState.Sucesso) {
                FloatingActionButton(
                    onClick = viewModel::alternarFavorito,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        painter = painterResource(
                            if (favorita) R.drawable.ic_estrela else R.drawable.ic_estrela_borda
                        ),
                        contentDescription = stringResource(
                            if (favorita) R.string.desc_desfavoritar else R.string.desc_favoritar
                        )
                    )
                }
            }
        }
    ) { paddingInterno ->
        Box(modifier = Modifier.padding(paddingInterno)) {
            when (val atual = estado) {
                UiState.Carregando -> EstadoCarregando()
                is UiState.Erro -> EstadoErro(
                    mensagem = stringResource(atual.mensagemRes),
                    onTentarNovamente = viewModel::carregar
                )
                UiState.Vazio -> EstadoVazio(stringResource(R.string.erro_receita_nao_encontrada))
                is UiState.Sucesso -> ConteudoReceita(receita = atual.dados, favorita = favorita)
            }
        }
    }
}

@Composable
private fun ConteudoReceita(receita: Receita, favorita: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            ImagemReceita(
                imagem = receita.imagem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
            if (favorita) {
                SeloFavorita(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                )
            }
        }

        // padding inferior grande para o botão flutuante não cobrir o último texto
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 96.dp)) {
            Text(
                text = receita.nome,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(
                    R.string.detalhes_basicos,
                    receita.categoria,
                    receita.tempoPreparoMin
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            // porcoes é Int?: mostra um texto alternativo quando não foi informado
            Text(
                text = receita.porcoes?.let { stringResource(R.string.rendimento_porcoes, it) }
                    ?: stringResource(R.string.rendimento_nao_informado),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Secao(titulo = stringResource(R.string.titulo_ingredientes)) {
                receita.ingredientes.forEach { ingrediente ->
                    TextoSecao("• $ingrediente")
                }
            }

            Secao(titulo = stringResource(R.string.titulo_modo_preparo)) {
                TextoSecao(receita.modoPreparo)
            }

            // observacao é String?: a seção só aparece quando existe texto
            val observacao = receita.observacao
            if (!observacao.isNullOrBlank()) {
                Secao(titulo = stringResource(R.string.titulo_observacao)) {
                    TextoSecao(observacao)
                }
            }
        }
    }
}

@Composable
private fun Secao(titulo: String, conteudo: @Composable () -> Unit) {
    Text(
        text = titulo,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
    )
    conteudo()
}

@Composable
private fun TextoSecao(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}
