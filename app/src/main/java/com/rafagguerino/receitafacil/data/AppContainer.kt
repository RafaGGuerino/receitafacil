package com.rafagguerino.receitafacil.data

import android.content.Context

/**
 * Injeção de dependências manual: cria uma única instância de cada repositório
 * para o app inteiro, assim todas as telas compartilham o mesmo estado.
 */
class AppContainer(context: Context) {
    val receitaRepository = ReceitaRepository(context.applicationContext)
    val favoritosRepository = FavoritosRepository(context.applicationContext)
}
