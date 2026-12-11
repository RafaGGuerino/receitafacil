package com.rafagguerino.receitafacil.model

import kotlinx.serialization.Serializable

/**
 * Modelo imutável de uma receita, desserializado do arquivo assets/receitas.json
 * com kotlinx.serialization.
 *
 * Campos opcionais (podem faltar no JSON ou vir como null):
 * - [porcoes]: Int? -> a tela mostra "Rendimento não informado" quando é null
 * - [observacao]: String? -> a seção só aparece quando existe texto
 * - [imagem]: String? -> nome do drawable; sem imagem, a tela mostra um placeholder
 */
@Serializable
data class Receita(
    val id: Int,
    val nome: String,
    val categoria: String,
    val tempoPreparoMin: Int,
    val porcoes: Int? = null,
    val ingredientes: List<String> = emptyList(),
    val modoPreparo: String,
    val observacao: String? = null,
    val imagem: String? = null
)
