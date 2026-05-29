package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.BrowserDatabase
import com.example.data.BrowserRepository
import com.example.ui.BrowserMainScreen
import com.example.ui.BrowserViewModel
import com.example.ui.BrowserViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup database, repository and ViewModel
        val database = BrowserDatabase.getDatabase(this)
        val repository = BrowserRepository(database.browserDao())
        val factory = BrowserViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[BrowserViewModel::class.java]
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(dynamicColor = false) { // Stick with custom beautiful violet branding
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BrowserMainScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
