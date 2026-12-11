package com.rafagguerino.receitafacil

import android.app.Application
import com.rafagguerino.receitafacil.data.AppContainer

/** Application do app: guarda o [AppContainer] com os repositórios. */
class ReceitaFacilApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
