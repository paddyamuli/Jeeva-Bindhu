package com.pradeep.jeevabindu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.ExperimentalMaterial3Api
import com.pradeep.jeevabindu.data.AppContainer
import com.pradeep.jeevabindu.navigation.JeevaNavHost
import com.pradeep.jeevabindu.ui.theme.JeevaBinduTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = AppContainer(applicationContext)
        setContent {
            JeevaBinduTheme {
                JeevaNavHost(appContainer = appContainer)
            }
        }
    }
}
