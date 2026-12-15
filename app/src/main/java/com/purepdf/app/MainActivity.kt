package com.purepdf.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.purepdf.app.tools.ToolRegistry
import com.purepdf.app.ui.home.HomeScreen
import com.purepdf.app.ui.theme.PurePdfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PurePdfTheme {
                var currentToolId by rememberSaveable { mutableStateOf<String?>(null) }
                val currentTool = currentToolId?.let(ToolRegistry::find)

                BackHandler(enabled = currentTool != null) { currentToolId = null }

                AnimatedContent(targetState = currentTool, label = "nav") { tool ->
                    if (tool == null) {
                        HomeScreen(
                            tools = ToolRegistry.tools,
                            onToolClick = { currentToolId = it.id }
                        )
                    } else {
                        tool.Screen(onBack = { currentToolId = null })
                    }
                }
            }
        }
    }
}
