package br.com.alura.ceep

import android.app.Application
import br.com.alura.ceep.room.CeepBD
import br.com.alura.ceep.room.dao.NotaDAO

class App : Application() {

    val appContainer = AppContainer(this)

    class AppContainer(private val appContext: Application) {
        val notaDao: NotaDAO by lazy { CeepBD.getInstance(appContext).notaDao }
    }
}