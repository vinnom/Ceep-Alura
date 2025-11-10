package br.com.alura.ceep.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.alura.ceep.data.room.NoteDao
import br.com.alura.ceep.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Collections

class NoteViewModel(private val dao: NoteDao) : ViewModel() {

    companion object {
        private const val MOST_RECENT_POSITION = 0
    }

    class NotesViewModelFactory(private val dao: NoteDao) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return if (modelClass.isAssignableFrom(NoteViewModel::class.java)) NoteViewModel(dao) as T
            else super.create(modelClass)
        }
    }

    private var _notes = MutableLiveData<List<Note>>()
    private val currentNotes get() = _notes.value.orEmpty().toMutableList()
    val notes: LiveData<List<Note>> get() = _notes

    fun listAll() {
        viewModelScope.launch {
            if (currentNotes.isEmpty()) _notes.value = runWithIoContext { dao.listAll() }
        }
    }

    fun save(note: Note) {
        val newNotes = currentNotes.apply {
            add(MOST_RECENT_POSITION, note)
            forEachIndexed { index, newNote ->
                this[index] = newNote.copy(position = index)
            }
        }
        viewModelScope.launch {
            val ids = runWithIoContext { dao.upsert(newNotes) }
            newNotes[MOST_RECENT_POSITION] = note.copy(id = ids[MOST_RECENT_POSITION])
            _notes.value = newNotes
        }

    }

    fun move(fromPosition: Int, toPosition: Int) {
        val newCurrentNotes = currentNotes
        if (fromPosition < toPosition) {
            Collections.rotate(
                newCurrentNotes.subList(fromPosition, toPosition + 1),
                -1
            )
        } else {
            Collections.rotate(
                newCurrentNotes.subList(toPosition, fromPosition + 1),
                1
            )
        }

        val start = minOf(fromPosition, toPosition)
        val end = maxOf(fromPosition, toPosition)

        val updatedNotes = newCurrentNotes.subList(start, end + 1).mapIndexed { index, note ->
            note.copy(position = start + index)
        }

        viewModelScope.launch {
            runWithIoContext { dao.upsert(updatedNotes) }
            _notes.value = dao.listAll()
        }
    }

    fun update(note: Note) {
        viewModelScope.launch {
            runWithIoContext { dao.upsert(note) }
            _notes.value = dao.listAll()
        }
    }

    fun delete(position: Int) {
        val noteDeleted = currentNotes[position]
        viewModelScope.launch {
            runWithIoContext { dao.delete(noteDeleted) }
            val notesToUpdate = currentNotes.filter { it.position > position }.map { note ->
                note.copy(position = note.position - 1)
            }
            if (notesToUpdate.isNotEmpty()) {
                runWithIoContext { dao.upsert(notesToUpdate) }
                _notes.value = dao.listAll()
            }
        }
    }

    private suspend fun <T> runWithIoContext(block: suspend () -> T) =
        withContext(Dispatchers.IO) { block() }
}