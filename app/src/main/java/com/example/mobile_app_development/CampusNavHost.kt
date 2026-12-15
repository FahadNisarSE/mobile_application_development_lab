package com.example.mobile_app_development

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

@Composable
fun CampusNavHost (
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = StudentList,
        modifier = modifier
    ) {
        composable<StudentList>  { StudentListScreen(
            onAboutClick = { navController.navigate(About)},
            onStudentClick = { navController.navigate(StudentDetail(id)) }
        ) }
        composable<StudentDetail> { backStackEntry ->
            val route: StudentDetail = backStackEntry.toRoute()

            Log.d("INFO", route.id.toString())

            StudentDetailScreen(studentId = route.id, onBack = { navController.popBackStack() })
        }
        composable<About> { AboutScreen(onBack = { navController.popBackStack() }) }
    }
}

@Composable
fun INFO(x0: String) {
    TODO("Not yet implemented")
}