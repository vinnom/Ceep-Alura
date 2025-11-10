package br.com.alura.ceep.data.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import br.com.alura.ceep.model.Note

@Dao
interface NoteDao {

    companion object {
        private const val LIST_ALL_NOTES = "SELECT * FROM note n ORDER BY n.position"
    }

    @Query(LIST_ALL_NOTES)
    suspend fun listAll(): List<Note>

    @Upsert
    suspend fun upsert(note: Note): Long

    @Upsert
    suspend fun upsert(notes: List<Note>): List<Long>

    @Delete
    suspend fun delete(note: Note)
}