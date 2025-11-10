package br.com.alura.ceep.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.com.alura.ceep.model.Note
import kotlin.concurrent.Volatile

@Database(
    entities = [Note::class],
    version = 1,
)
abstract class CeepDatabase : RoomDatabase() {

    abstract fun getNoteDao(): NoteDao

    companion object {
        private const val CEEP_DB = "ceep.db"

        @Volatile
        private var INSTANCE: CeepDatabase? = null

        fun getInstance(context: Context): CeepDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: run {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        CeepDatabase::class.java,
                        CEEP_DB
                    ).build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    }


}