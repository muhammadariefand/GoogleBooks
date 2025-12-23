package com.example.googlebooks

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.googlebooks.data.BookItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    BooksScreen()
                }
            }
        }
    }
}

@Composable
fun BooksScreen(vm: BooksViewModel = viewModel()) {
    val context = LocalContext.current
    val results by vm.results.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Bagian Input & Tombol
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari buku...") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { vm.search(query) }) {
                Text("Cari")
            }
        }
        Spacer(Modifier.height(12.dp))

        // Loading Bar
        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // Error Message
        error?.let { err ->
            Text(text = err, color = Color.Red, modifier = Modifier.padding(8.dp))
        }

        // Daftar Buku (LazyColumn)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results, key = { it.id }) { item ->
                BookRow(item = item, onClick = {
                    val vi = item.volumeInfo
                    val intent = Intent(context, DetailActivity::class.java).apply {
                        putExtra("title", vi.title ?: "-")
                        putExtra("authors", vi.authors?.joinToString(", ") ?: "-")
                        val coverUrl = secureImageUrl(vi.imageLinks?.thumbnail ?: vi.imageLinks?.smallThumbnail)
                        putExtra("cover", coverUrl ?: "")
                        putExtra("description", vi.description ?: "-")
                    }
                    context.startActivity(intent)
                })
            }
        }
    }
}

@Composable
fun BookRow(item: BookItem, onClick: () -> Unit) {
    val vi = item.volumeInfo
    val cover = secureImageUrl(vi.imageLinks?.thumbnail ?: vi.imageLinks?.smallThumbnail)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gambar Buku (Coil)
        AsyncImage(
            model = cover,
            contentDescription = "Cover",
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray)
        )
        Spacer(Modifier.width(12.dp))

        // Teks Judul & Penulis
        Column(modifier = Modifier.weight(1f)) {
            Text(vi.title ?: "-", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                vi.authors?.joinToString(", ") ?: "-",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

fun secureImageUrl(url: String?): String? = url?.replace("http://", "https://")