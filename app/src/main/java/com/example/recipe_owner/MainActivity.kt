package com.example.recipe_owner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipe_owner.data.FoodDatabase
import com.example.recipe_owner.repository.CategoryRepository
import com.example.recipe_owner.repository.FoodRepository
import com.example.recipe_owner.ui.AppNavigation
import com.example.recipe_owner.ui.calendar.CalendarViewModel
import com.example.recipe_owner.ui.home.HomeViewModel
import com.example.recipe_owner.ui.profile.ProfileViewModel
import com.example.recipe_owner.ui.theme.RecipeOwnerTheme

/**
 * 主活动类
 * 应用入口点，负责初始化和设置 Compose 界面
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 启用边缘到边缘显示
        enableEdgeToEdge()

        // 获取数据库实例
        val database = FoodDatabase.getDatabase(applicationContext)
        val repository = FoodRepository(database.foodDao(), database.foodImageDao(), applicationContext)
        val categoryRepository = CategoryRepository(database.categoryDao())

        setContent {
            RecipeOwnerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val homeViewModel: HomeViewModel = viewModel(
                        factory = HomeViewModel.provideFactory(repository)
                    )
                    val calendarViewModel: CalendarViewModel = viewModel(
                        factory = CalendarViewModel.provideFactory(repository)
                    )
                    val profileViewModel: ProfileViewModel = viewModel(
                        factory = ProfileViewModel.provideFactory(categoryRepository)
                    )

                    AppNavigation(
                        viewModel = homeViewModel,
                        calendarViewModel = calendarViewModel,
                        profileViewModel = profileViewModel
                    )
                }
            }
        }
    }
}
