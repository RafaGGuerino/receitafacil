package com.rafagguerino.receitafacil.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.withContext

/**
 * Guarda os ids das receitas favoritas no aparelho (SharedPreferences).
 *
 * Expõe os favoritos como StateFlow: as telas de lista, detalhe e favoritas
 * observam o mesmo fluxo e se atualizam sozinhas quando um favorito muda.
 */
class FavoritosRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_FAVORITOS, Context.MODE_PRIVATE)

    private val _favoritos = MutableStateFlow(lerFavoritos())
    val favoritos: StateFlow<Set<Int>> = _favoritos.asStateFlow()

    /**
     * Adiciona ou remove a receita dos favoritos.
     * A gravação no disco roda em Dispatchers.IO.
     * @return true se a receita ficou favorita, false se foi removida
     */
    suspend fun alternar(id: Int): Boolean {
        val novos = _favoritos.updateAndGet { atuais ->
            if (id in atuais) atuais - id else atuais + id
        }
        withContext(Dispatchers.IO) {
            prefs.edit { putStringSet(CHAVE_IDS, novos.map(Int::toString).toSet()) }
        }
        return id in novos
    }

    // getStringSet pode retornar null; ids inválidos são ignorados (toIntOrNull)
    private fun lerFavoritos(): Set<Int> =
        prefs.getStringSet(CHAVE_IDS, null)
            .orEmpty()
            .mapNotNull { it?.toIntOrNull() }
            .toSet()

    private companion object {
        const val PREFS_FAVORITOS = "FavoritosPrefs"
        const val CHAVE_IDS = "ids_favoritos"
    }
}
