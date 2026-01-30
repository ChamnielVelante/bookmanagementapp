package com.example.bookmanagmentapp.ui.book

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookmanagmentapp.data.AppDatabase
import com.example.bookmanagmentapp.data.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).bookDao()

    private val _state = MutableStateFlow(BookState())
    val state: StateFlow<BookState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.map { it.searchQuery }
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) dao.getAllBooks() else dao.searchBooks(query)
                }
                .collect { books ->
                    _state.update { it.copy(books = books) }
                }
        }
    }

    fun handleIntent(intent: BookIntent) {
        when (intent) {
            is BookIntent.SearchChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
            }
            BookIntent.AddBookClicked -> {
                _state.update {
                    it.copy(
                        showAddDialog = true,
                        titleInput = "",
                        authorInput = "",
                        isbnInput = ""
                    )
                }
            }
            BookIntent.AddDialogDismissed -> {
                _state.update {
                    it.copy(showAddDialog = false)
                }
            }
            BookIntent.SaveBook -> saveBook()
            is BookIntent.EditBookClicked -> {
                _state.update {
                    it.copy(
                        editingBook = intent.book,
                        titleInput = intent.book.title,
                        authorInput = intent.book.author,
                        isbnInput = intent.book.isbn
                    )
                }
            }
            BookIntent.EditDialogDismissed -> {
                _state.update {
                    it.copy(editingBook = null)
                }
            }
            BookIntent.UpdateBook -> updateBook()
            is BookIntent.DeleteBookClicked -> {
                _state.update { it.copy(bookToDelete = intent.book) }
            }
            BookIntent.DeleteConfirmed -> confirmDelete()
            BookIntent.DeleteCancelled -> {
                _state.update { it.copy(bookToDelete = null) }
            }
        }
    }

    private fun saveBook() {
        val title = _state.value.titleInput.trim()
        val author = _state.value.authorInput.trim()
        val isbn = _state.value.isbnInput.trim()

        if (title.isBlank() || author.isBlank() || isbn.isBlank()) return

        viewModelScope.launch {
            dao.insert(Book(title = title, author = author, isbn = isbn))
            _state.update {
                it.copy(
                    showAddDialog = false,
                    titleInput = "",
                    authorInput = "",
                    isbnInput = ""
                )
            }
        }
    }

    private fun updateBook() {
        val book = _state.value.editingBook ?: return
        val title = _state.value.titleInput.trim()
        val author = _state.value.authorInput.trim()
        val isbn = _state.value.isbnInput.trim()

        if (title.isBlank() || author.isBlank() || isbn.isBlank()) return

        viewModelScope.launch {
            dao.update(book.copy(title = title, author = author, isbn = isbn))
            _state.update {
                it.copy(
                    editingBook = null,
                    titleInput = "",
                    authorInput = "",
                    isbnInput = ""
                )
            }
        }
    }

    private fun confirmDelete() {
        val book = _state.value.bookToDelete ?: return
        viewModelScope.launch {
            dao.delete(book)
            _state.update { it.copy(bookToDelete = null) }
        }
    }

    fun updateInputs(title: String, author: String, isbn: String) {
        _state.update {
            it.copy(
                titleInput = title,
                authorInput = author,
                isbnInput = isbn
            )
        }
    }
}
