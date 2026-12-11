package uz.ttpu.movieshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import uz.ttpu.movieshelf.presentation.movies.MovieListScreen
import uz.ttpu.movieshelf.presentation.movies.MovieListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as MovieShelfApp).container
        setContent {
            MaterialTheme {
                val vm: MovieListViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MovieListViewModel(
                                container.getMovies,
                                container.toggleFavorite,
                                container.getFavoriteMovies
                            )
                        }
                    }
                )
                val state by vm.state.collectAsStateWithLifecycle()
                var online by remember { mutableStateOf(container.fakeRemote.isOnline) }
                Scaffold(Modifier.fillMaxSize()) { padding ->
                    Column(Modifier.padding(padding)) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Fake network online", Modifier.weight(1f))
                            Switch(checked = online, onCheckedChange = {
                                online = it
                                container.fakeRemote.isOnline = it
                            })
                        }
                        MovieListScreen(
                            state = state,
                            onFavoriteClick = vm::onFavoriteClick,
                            onRefresh = vm::onRefresh,
                            onFavoritesOnlyChange = vm::onFavoritesOnlyChange
                        )
                    }
                }
            }
        }
    }
}
