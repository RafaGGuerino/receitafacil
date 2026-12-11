package com.rafagguerino.receitafacil.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.ui.theme.Placeholder
import com.rafagguerino.receitafacil.ui.theme.TextoSecundario

/**
 * O JSON guarda só o nome da imagem (ex.: "brigadeiro"), porque um id de
 * R.drawable não pode ser escrito em um arquivo. Este mapa converte o nome
 * no drawable correspondente.
 */
private val imagensPorNome: Map<String, Int> = mapOf(
    "bolo_de_cenoura" to R.drawable.bolo_de_cenoura,
    "omelete" to R.drawable.omelete,
    "macarrao_alho_oleo" to R.drawable.macarrao_alho_oleo,
    "file_parmegiana" to R.drawable.file_parmegiana,
    "strogonoff_frango" to R.drawable.strogonoff_frango,
    "pao_de_queijo" to R.drawable.pao_de_queijo,
    "brigadeiro" to R.drawable.brigadeiro,
    "escondidinho_carne_seca" to R.drawable.escondidinho_carne_seca
)

/** Retorna o drawable da imagem, ou null se a receita não tem imagem (ou o nome é desconhecido). */
@DrawableRes
fun drawableDaImagem(nome: String?): Int? = nome?.let { imagensPorNome[it] }

/** Foto da receita; sem foto, mostra um fundo cinza com o texto "Sem foto". */
@Composable
fun ImagemReceita(imagem: String?, modifier: Modifier = Modifier) {
    val drawable = drawableDaImagem(imagem)
    if (drawable != null) {
        Image(
            painter = painterResource(drawable),
            contentDescription = stringResource(R.string.desc_imagem_receita),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(Placeholder),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.sem_foto),
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
