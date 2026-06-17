package com.example.newsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.data.Constants
import com.example.newsapp.data.model.Article
import com.example.newsapp.data.repository.NewsRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

data class NewsUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedCategory: String = "general",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false
)

@OptIn(FlowPreview::class)
class NewsViewModel : ViewModel() {

    private val repository = NewsRepository()

    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    private val _searchQueryFlow = MutableStateFlow("")

    init {
        fetchTopHeadlines()
        observeSearchQuery()
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            _searchQueryFlow
                .debounce(500L)
                .distinctUntilChanged()
                .filter { it.isNotBlank() }
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun fetchTopHeadlines(category: String = "general") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                selectedCategory = category,
                isSearchActive = false,
                searchQuery = ""
            )
            try {
                val categoryParam = if (category == "general") null else category
                val response = repository.getTopHeadlines(
                    apiKey = Constants.API_KEY,
                    category = categoryParam
                )
                _uiState.value = _uiState.value.copy(
                    articles = response.articles,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            isSearchActive = query.isNotBlank()
        )
        _searchQueryFlow.value = query
        if (query.isBlank()) {
            fetchTopHeadlines(_uiState.value.selectedCategory)
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.searchNews(
                    apiKey = Constants.API_KEY,
                    query = query
                )
                _uiState.value = _uiState.value.copy(
                    articles = response.articles,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Search failed"
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            isSearchActive = false
        )
        _searchQueryFlow.value = ""
        fetchTopHeadlines(_uiState.value.selectedCategory)
    }

    fun retry() {
        if (_uiState.value.isSearchActive && _uiState.value.searchQuery.isNotBlank()) {
            performSearch(_uiState.value.searchQuery)
        } else {
            fetchTopHeadlines(_uiState.value.selectedCategory)
        }
    }
}
