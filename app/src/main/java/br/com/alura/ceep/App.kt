package br.com.alura.ceep

import android.app.Application
import br.com.alura.ceep.data.room.CeepDatabase
import br.com.alura.ceep.data.room.NoteDao

class App : Application() {

    val appContainer = AppContainer(this)

    class AppContainer(private val appContext: Application) {
        val noteDao: NoteDao by lazy { CeepDatabase.getInstance(appContext).getNoteDao() }
    }
}