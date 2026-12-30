package ir.forsat.app.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.forsat.app.data.NoteDao
import ir.forsat.app.data.NoteEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(private val noteDao: NoteDao) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val notes: StateFlow<List<NoteEntity>> = _searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) noteDao.getAllNotes() else noteDao.searchNotes(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun saveNote(title: String, content: String, audioPath: String?, imageUri: String?) {
        viewModelScope.launch {
            noteDao.insert(
                NoteEntity(
                    title = title.trim(),
                    content = content.trim(),
                    audioPath = audioPath,
                    imagePaths = imageUri.orEmpty(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.update(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.delete(note)
        }
    }

    class Factory(private val dao: NoteDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = NoteViewModel(dao) as T
    }
}
