package com.rafagguerino.receitafacil.data

import android.content.Context
import com.rafagguerino.receitafacil.model.Receita
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Fonte dos dados das receitas.
 *
 * As receitas ficam em assets/receitas.json (dados simulados, sem API e sem chaves).
 * A leitura do arquivo e a desserialização com kotlinx.serialization rodam em
 * Dispatchers.IO, fora da thread principal. Um pequeno delay simula a latência de
 * uma requisição de rede, para que o estado de "carregando" apareça na tela.
 */
class ReceitaRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {

    // Cache em memória: o arquivo só é lido e desserializado uma vez.
    @Volatile
    private var cache: List<Receita>? = null

    /**
     * Carrega todas as receitas.
     * @param simularErro quando true, lança uma falha de propósito (usado no menu
     * "Simular erro" para demonstrar o estado de erro da interface).
     * @throws IOException se o arquivo não puder ser lido
     * @throws kotlinx.serialization.SerializationException se o JSON for inválido
     */
    suspend fun carregarReceitas(simularErro: Boolean = false): List<Receita> =
        withContext(Dispatchers.IO) {
            delay(ATRASO_SIMULADO_MS)
            if (simularErro) throw IOException("Falha simulada no carregamento")

            cache ?: lerDoArquivo().also { cache = it }
        }

    /** Retorna a receita com o id informado, ou null se ela não existir. */
    suspend fun buscarReceita(id: Int): Receita? =
        carregarReceitas().firstOrNull { it.id == id }

    private fun lerDoArquivo(): List<Receita> =
        context.assets.open(ARQUIVO_RECEITAS).bufferedReader().use { leitor ->
            json.decodeFromString<List<Receita>>(leitor.readText())
        }

    private companion object {
        const val ARQUIVO_RECEITAS = "receitas.json"
        const val ATRASO_SIMULADO_MS = 700L
    }
}
