package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase
) : ViewModel() {
    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()
    private var favoritesOnly = false
    private var allMovies: List<Movie> = emptyList()

    init { load() }
    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val newValue = toggleFavorite(movieId)
            allMovies = allMovies.map {
                if (it.id == movieId) it.copy(isFavorite = newValue) else it
            }
            showCurrentMovies(false)
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        viewModelScope.launch {
            try {
                val result = if (favoritesOnly) getFavoriteMovies() else getMovies()
                allMovies = if (favoritesOnly) result.movies else result.movies
                showCurrentMovies(result.isFromCache)
            } catch (e: IOException) {
                _state.value = MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }

    private fun showCurrentMovies(fromCache: Boolean) {
        val visible = if (favoritesOnly) allMovies.filter { it.isFavorite } else allMovies
        _state.value = MovieListUiState.Success(visible, fromCache, favoritesOnly)
    }
}
