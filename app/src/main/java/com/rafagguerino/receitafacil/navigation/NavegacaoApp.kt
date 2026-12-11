package com.rafagguerino.receitafacil.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.rafagguerino.receitafacil.data.AppContainer
import com.rafagguerino.receitafacil.ui.detalhe.DetalheScreen
import com.rafagguerino.receitafacil.ui.detalhe.DetalheViewModel
import com.rafagguerino.receitafacil.ui.favoritas.FavoritasScreen
import com.rafagguerino.receitafacil.ui.favoritas.FavoritasViewModel
import com.rafagguerino.receitafacil.ui.lista.ListaScreen
import com.rafagguerino.receitafacil.ui.lista.ListaViewModel

/**
 * Navegação do app com Navigation 3.
 *
 * O back stack é uma lista de chaves: navegar = adicionar uma chave,
 * voltar = remover a última. O NavDisplay mostra a tela da última chave.
 */
@Composable
fun NavegacaoApp(container: AppContainer) {
    val backStack = rememberNavBackStack(ListaKey)
    val voltar: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = voltar,
        entryDecorators = listOf(
            // Salva o estado das telas (scroll, campos) enquanto estão na pilha
            rememberSaveableStateHolderNavEntryDecorator(),
            // Cada tela da pilha tem seus próprios ViewModels, descartados ao sair dela
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ListaKey> {
                ListaScreen(
                    viewModel = viewModel {
                        ListaViewModel(container.receitaRepository, container.favoritosRepository)
                    },
                    onAbrirReceita = { id -> backStack.add(DetalheKey(id)) },
                    onAbrirFavoritas = { backStack.add(FavoritasKey) }
                )
            }
            entry<DetalheKey> { chave ->
                DetalheScreen(
                    viewModel = viewModel {
                        DetalheViewModel(
                            receitaId = chave.receitaId,
                            receitaRepository = container.receitaRepository,
                            favoritosRepository = container.favoritosRepository
                        )
                    },
                    onVoltar = voltar
                )
            }
            entry<FavoritasKey> {
                FavoritasScreen(
                    viewModel = viewModel {
                        FavoritasViewModel(container.receitaRepository, container.favoritosRepository)
                    },
                    onAbrirReceita = { id -> backStack.add(DetalheKey(id)) },
                    onVoltar = voltar
                )
            }
        }
    )
}
