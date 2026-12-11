package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase

private class FakeMovieRepository(private val result: MoviesResult) : MovieRepository {
    override suspend fun getMovies() = result
    override suspend fun toggleFavorite(movieId: Int) = true
}

class GetMoviesUseCaseTest {
    private val movies = listOf(
        Movie(1, "B", 2020, 8.0),
        Movie(2, "A", 2020, 8.0),
        Movie(3, "C", 2020, 9.1, true)
    )

    @Test fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        val result = GetMoviesUseCase(FakeMovieRepository(MoviesResult(movies, false)))()
        assertEquals(listOf("C", "A", "B"), result.movies.map { it.title })
    }

    @Test fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val result = GetMoviesUseCase(FakeMovieRepository(MoviesResult(movies, true)))()
        assertTrue(result.isFromCache)
    }

    @Test fun favorite_use_case_returns_only_favorites() = runBlocking<Unit> {
        val result = GetFavoriteMoviesUseCase(
            GetMoviesUseCase(FakeMovieRepository(MoviesResult(movies, false)))
        )()
        assertEquals(listOf("C"), result.movies.map { it.title })
    }
}
