package uz.ttpu.movieshelf.presentation.movies

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.ttpu.movieshelf.domain.model.Movie

@Composable
fun MovieListScreen(
    state: MovieListUiState,
    onFavoriteClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        when (state) {
            MovieListUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is MovieListUiState.Error -> Column {
                Text(state.message)
                Button(onClick = onRefresh) { Text("Retry") }
            }
            is MovieListUiState.Success -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                    FilterChip(
                        selected = state.favoritesOnly,
                        onClick = { onFavoritesOnlyChange(!state.favoritesOnly) },
                        label = { Text("Favorites only") }
                    )
                }
                if (state.isFromCache) Text("Offline — showing saved data", color = MaterialTheme.colorScheme.error)
                LazyColumn {
                    items(state.movies, key = { it.id }) { movie ->
                        MovieItem(movie) { onFavoriteClick(movie.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie, onFavoriteClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(movie.title, fontWeight = FontWeight.Bold)
            Text("${movie.year} · Rating ${movie.rating}")
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                if (movie.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (movie.isFavorite) "Remove favorite" else "Add favorite"
            )
        }
    }
}

private val sample = listOf(
    Movie(1, "The Silk Road Express", 2019, 8.4),
    Movie(2, "Echoes of Khiva", 2022, 9.0, true)
)

@Preview(showBackground = true)
@Composable
fun LoadingPreview() { MovieListScreen(MovieListUiState.Loading, {}, {}, {}) }

@Preview(showBackground = true)
@Composable
fun SuccessPreview() { MovieListScreen(MovieListUiState.Success(sample, false), {}, {}, {}) }

@Preview(showBackground = true)
@Composable
fun CachedPreview() { MovieListScreen(MovieListUiState.Success(sample, true), {}, {}, {}) }

@Preview(showBackground = true)
@Composable
fun ErrorPreview() { MovieListScreen(MovieListUiState.Error("Can't load movies."), {}, {}, {}) }
