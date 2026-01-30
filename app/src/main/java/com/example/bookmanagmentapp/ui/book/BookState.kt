package com.example.bookmanagmentapp.ui.book

import com.example.bookmanagmentapp.data.Book

// MVI: Model - represents the UI state
data class BookState(
    val books: List<Book> = emptyList(),
    val searchQuery: String = "",
    val showAddDialog: Boolean = false,
    val editingBook: Book? = null,
    val bookToDelete: Book? = null,
    val titleInput: String = "",
    val authorInput: String = "",
    val isbnInput: String = ""
)

// MVI: Intent - user actions/events
sealed class BookIntent {
    data class SearchChanged(val query: String) : BookIntent()
    data object AddBookClicked : BookIntent()
    data object AddDialogDismissed : BookIntent()
    data object SaveBook : BookIntent()
    data class EditBookClicked(val book: Book) : BookIntent()
    data object EditDialogDismissed : BookIntent()
    data object UpdateBook : BookIntent()
    data class DeleteBookClicked(val book: Book) : BookIntent()
    data object DeleteConfirmed : BookIntent()
    data object DeleteCancelled : BookIntent()
}
