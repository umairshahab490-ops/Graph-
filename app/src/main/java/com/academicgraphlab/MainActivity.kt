package com.academicgraphlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.academicgraphlab.navigation.AppNavigation
import com.academicgraphlab.presentation.common.AcademicGraphLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AcademicGraphLabTheme {
                AppNavigation()
            }
        }
    }
}
