package com.tankapp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tankapp.app.ui.AppRoot
import com.tankapp.app.ui.theme.TankAppTheme
import com.tankapp.app.viewmodel.TankAppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TankAppTheme {
                val vm: TankAppViewModel = viewModel()
                AppRoot(vm)
            }
        }
    }
}
