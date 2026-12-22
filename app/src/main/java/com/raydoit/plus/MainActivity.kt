package com.raydoit.plus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { RaydoitApp() }
 }
}

@Composable
fun RaydoitApp() {
 var page by rememberSaveable { mutableStateOf("Home") }
 val pages = listOf("Home", "Workout", "History", "Progress", "Settings")
 MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB8EC76), onPrimary = Color(0xFF151719), background = Color(0xFF151719), surface = Color(0xFF24272B))) {
  Scaffold(bottomBar = {
   NavigationBar {
    pages.forEach { item ->
     NavigationBarItem(selected = page == item, onClick = { page = item }, icon = { Text(item.take(1)) }, label = { Text(item) })
    }
   }
  }) { padding ->
   Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Text("Raydoit+", style = MaterialTheme.typography.headlineLarge)
    Text("Your mood. Your pace. Your progress.")
    if (page == "Home") {
     Card(Modifier.fillMaxWidth()) {
      Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
       Text("Ready to train", style = MaterialTheme.typography.headlineMedium)
       Button(onClick = { page = "Workout" }) { Text("New session") }
      }
     }
    } else {
     Text(page, style = MaterialTheme.typography.headlineMedium)
     Text("This feature is under development.")
    }
   }
  }
 }
}
