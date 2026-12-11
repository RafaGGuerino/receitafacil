package com.rafagguerino.receitafacil.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/*
 * Chaves de navegação (Navigation 3). Cada tela é representada por uma chave.
 * Elas são @Serializable para que a pilha de navegação (back stack) seja salva
 * e restaurada com kotlinx.serialization (ex.: ao girar a tela).
 */

/** Tela 1: lista de receitas. */
@Serializable
data object ListaKey : NavKey

/** Tela 2: detalhe. Leva só o id da receita; o ViewModel busca o resto. */
@Serializable
data class DetalheKey(val receitaId: Int) : NavKey

/** Tela 3: receitas favoritas. */
@Serializable
data object FavoritasKey : NavKey
