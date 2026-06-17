package com.example.newsapp.data.repository

import com.example.newsapp.data.model.NewsResponse
import com.example.newsapp.data.remote.RetrofitInstance

class NewsRepository {

    private val api = RetrofitInstance.api

    suspend fun getTopHeadlines(apiKey: String, category: String? = null): NewsResponse {
        return api.getTopHeadlines(category = category, apiKey = apiKey)
    }

    suspend fun searchNews(apiKey: String, query: String): NewsResponse {
        return api.searchNews(query = query, apiKey = apiKey)
    }
}
