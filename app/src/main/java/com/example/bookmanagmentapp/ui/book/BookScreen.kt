package com.example.bookmanagmentapp.ui.book

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bookmanagmentapp.data.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(viewModel: BookViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Management") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.handleIntent(BookIntent.AddBookClicked) },
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Search List
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.handleIntent(BookIntent.SearchChanged(it)) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search...") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {},
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.width(50.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List of books
            if (state.books.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No books found")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.books) { book ->
                        BookItem(
                            book = book,
                            onEditClick = { viewModel.handleIntent(BookIntent.EditBookClicked(book)) },
                            onDeleteClick = { viewModel.handleIntent(BookIntent.DeleteBookClicked(book)) }
                        )
                    }
                }
            }
        }
    }

   // Dialogs to input

    if (state.showAddDialog) {
        BookInputDialog(
            title = "Add Book",
            titleInput = state.titleInput,
            authorInput = state.authorInput,
            isbnInput = state.isbnInput,
            onDismiss = { viewModel.handleIntent(BookIntent.AddDialogDismissed) },
            onConfirm = { viewModel.handleIntent(BookIntent.SaveBook) },
            onInputChange = { t, a, i -> viewModel.updateInputs(t, a, i) }
        )
    }

    if (state.editingBook != null) {
        BookInputDialog(
            title = "Edit Book",
            titleInput = state.titleInput,
            authorInput = state.authorInput,
            isbnInput = state.isbnInput,
            onDismiss = { viewModel.handleIntent(BookIntent.EditDialogDismissed) },
            onConfirm = { viewModel.handleIntent(BookIntent.UpdateBook) },
            onInputChange = { t, a, i -> viewModel.updateInputs(t, a, i) }
        )
    }

    state.bookToDelete?.let { book ->
        AlertDialog(
            onDismissRequest = { viewModel.handleIntent(BookIntent.DeleteCancelled) },
            title = { Text("Delete Book") },
            text = { Text("Delete '${book.title}'?") },
            confirmButton = {
                Button(
                    onClick = { viewModel.handleIntent(BookIntent.DeleteConfirmed) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.handleIntent(BookIntent.DeleteCancelled) }) {
                    Text("Cancel")
                }
            }
        )
    }
}


@Composable
fun BookItem(
    book: Book,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {

                Text(text = book.title)
                Text(text = "Author: ${book.author}")
                Text(text = "ISBN: ${book.isbn}")
            }

            Row {
                TextButton(onClick = onEditClick) { Text("Edit") }
                TextButton(onClick = onDeleteClick) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun BookInputDialog(
    title: String,
    titleInput: String,
    authorInput: String,
    isbnInput: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onInputChange: (String, String, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                // Title input Field
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { onInputChange(it, authorInput, isbnInput) },
                    placeholder = { Text("Enter Title") }, // Text stays inside
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Author input Field
                OutlinedTextField(
                    value = authorInput,
                    onValueChange = { onInputChange(titleInput, it, isbnInput) },
                    placeholder = { Text("Enter Author") }, // Text stays inside
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // ISBN input field
                OutlinedTextField(
                    value = isbnInput,
                    onValueChange = { onInputChange(titleInput, authorInput, it) },
                    placeholder = { Text("Enter ISBN") }, // Text stays inside
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}