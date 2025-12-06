package com.example.sis5app.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sis5app.data.Quote
import com.example.sis5app.data.RetroFitInstance
import com.example.sis5app.data.local.AppDatabase
import com.example.sis5app.data.local.QuoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun QuotesScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val dao = db.quoteDao()
    var quotes by remember { mutableStateOf<List<Quote>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val response = RetroFitInstance.api.getQuotes(1, 30)
            val entities = response.results.map { QuoteEntity(text = it.content, author = it.author) }

            withContext(Dispatchers.IO) {
                dao.deleteAll()
                dao.insertQuotes(entities)
            }

            quotes = entities.map { Quote(it.text, it.author) }
            error = null

        } catch (e: Exception) {
            val cached = withContext(Dispatchers.IO) { dao.getQuotes() }
            if (cached.isNotEmpty()) {
                quotes = cached.map { Quote(it.text, it.author) }
                error = null
            } else {
                quotes = emptyList()
                error = "No internet connection"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            quotes == null -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            quotes!!.isEmpty() -> {
                Text(
                    text = error ?: "No quotes available.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(quotes!!) { quote ->
                        QuoteItem(quote)
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteItem(quote: Quote) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = quote.text ?: "No text",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "— ${quote.author ?: "Unknown"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
