package br.com.alura.ceep.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.room.dao.NotaDAO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoteViewModel(private val dao: NotaDAO) : ViewModel() {

    class NotesViewModelFactory(private val dao: NotaDAO) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return if (modelClass.isAssignableFrom(NoteViewModel::class.java)) NoteViewModel(dao) as T
            else super.create(modelClass)
        }
    }

    private var _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> get() = _notes

    fun listAll() {
        viewModelScope.launch {
            val allNotes = runWithIoContext { dao.todas().map { nota -> Note.fromNota(nota) } }
            _notes.value = allNotes
        }
    }

    fun save(note: Note) {
        viewModelScope.launch {
            runWithIoContext { dao.insere(note.toNota()) }
            _notes.value = _notes.value.orEmpty() + note
        }
    }

    fun update(note: Note) {
        viewModelScope.launch {
            runWithIoContext { dao.atualiza(note.toNota()) }
            _notes.value = _notes.value?.map { currentNote ->
                if (currentNote.id == note.id) note
                else currentNote
            }
        }
    }

    private suspend fun <T> runWithIoContext(block: suspend () -> T) =
        withContext(Dispatchers.IO) { block() }
}