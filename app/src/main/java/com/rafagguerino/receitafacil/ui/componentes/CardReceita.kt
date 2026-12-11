package com.rafagguerino.receitafacil.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rafagguerino.receitafacil.R
import com.rafagguerino.receitafacil.model.Receita
import com.rafagguerino.receitafacil.ui.theme.Amarelo
import com.rafagguerino.receitafacil.ui.theme.FundoSelo
import com.rafagguerino.receitafacil.ui.theme.ReceitaFacilTheme

/** Card de uma receita na lista (substitui o antigo item_receita.xml). */
@Composable
fun CardReceita(
    receita: Receita,
    favorita: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box {
            ImagemReceita(
                imagem = receita.imagem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            if (favorita) {
                SeloFavorita(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = receita.nome,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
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
        }
    }
}

/** Selo "★" mostrado sobre a foto das receitas favoritas. */
@Composable
fun SeloFavorita(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.selo_curtida),
        color = Amarelo,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(FundoSelo, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Preview
@Composable
private fun CardReceitaPreview() {
    ReceitaFacilTheme {
        CardReceita(
            receita = Receita(
                id = 1,
                nome = "Brigadeiro Tradicional",
                categoria = "Sobremesa",
                tempoPreparoMin = 15,
                modoPreparo = "",
                imagem = "brigadeiro"
            ),
            favorita = true,
            onClick = {}
        )
    }
}
