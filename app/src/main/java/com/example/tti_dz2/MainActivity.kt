package com.example.tti_dz2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.tti_dz2.ui.theme.Tti_dz2Theme
import kotlinx.coroutines.launch
import kotlin.random.Random

data class Picture(
    val id: Int,
    val author: String,
    val url: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tti_dz2Theme {
                GalleryScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun GalleryScreen() {
    var gallery by remember { mutableStateOf(generateSamplePictures()) }
    var searchText by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val filteredGallery = gallery.filter {
        it.author.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Галерея изображений",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Поиск по автору") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.List, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isGridView) "Список" else "Сетка")
                    }

                    Button(
                        onClick = { gallery = emptyList() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Очистить")
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val newPic = createRandomPicture()
                    if (gallery.any { it.url == newPic.url }) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Эта картинка уже добавлена!")
                        }
                    } else {
                        gallery = gallery + newPic
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (filteredGallery.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (searchText.isEmpty()) "Галерея пуста" else "Ничего не найдено")
                }
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredGallery, key = { it.id }) { picture ->
                        PictureItem(picture, isGrid = true) {
                            gallery = gallery.filter { it.id != picture.id }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredGallery, key = { it.id }) { picture ->
                        PictureItem(picture, isGrid = false) {
                            gallery = gallery.filter { it.id != picture.id }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PictureItem(picture: Picture, isGrid: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {
            val context = LocalContext.current
            val resourceId = context.resources.getIdentifier(
                picture.url, "drawable", context.packageName
            )

            GlideImage(
                model = if (resourceId != 0) resourceId else android.R.drawable.ic_menu_gallery,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isGrid) 150.dp else 240.dp),
                contentScale = ContentScale.Crop
            )
            
            Text(
                text = picture.author,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun generateSamplePictures(): List<Picture> {
    return listOf(
        Picture(1, "Александр", "tti_1"),
        Picture(2, "Марина", "tti_2"),
        Picture(3, "Виктор", "tti_3"),
        Picture(4, "Елена", "tti_4"),
        Picture(5, "Николай", "tti_5")
    )
}

fun createRandomPicture(): Picture {
    val randomNum = Random.nextInt(1, 11)
    val names = listOf("Игорь", "Оксана", "Денис", "Юлия", "Артем")
    return Picture(
        id = Random.nextInt(100, 999999),
        author = names.random(),
        url = "tti_$randomNum"
    )
}
