package com.example.newsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.newsapp.data.model.Article
import com.example.newsapp.ui.screens.DetailScreen
import com.example.newsapp.ui.screens.HomeScreen
import com.example.newsapp.viewmodel.NewsViewModel

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Detail : Screen("detail")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: NewsViewModel = viewModel()
) {
    // Store the selected article in a mutable ref to pass between screens
    val selectedArticle = remember { mutableListOf<Article>() }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onArticleClick = { article ->
                    selectedArticle.clear()
                    selectedArticle.add(article)
                    navController.navigate(Screen.Detail.route)
                }
            )
        }

        composable(Screen.Detail.route) {
            if (selectedArticle.isNotEmpty()) {
                DetailScreen(
                    article = selectedArticle.first(),
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
