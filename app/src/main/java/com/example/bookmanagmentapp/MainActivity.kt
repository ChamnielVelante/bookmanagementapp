package com.example.bookmanagmentapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookmanagmentapp.ui.book.BookScreen
import com.example.bookmanagmentapp.ui.book.BookViewModel
import com.example.bookmanagmentapp.ui.theme.BookmanagmentappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookmanagmentappTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: BookViewModel = viewModel()
                    BookScreen(viewModel = viewModel)
                }
            }
        }
    }
}