package com.smart222tech.pvulcinema

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CinemaBackground = Color(0xFF090A10)
private val CinemaSurface = Color(0xFF171923)
private val CinemaFocused = Color(0xFF263B43)
private val CinemaAccent = Color(0xFF62D6C7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CinemaBackground
                ) {
                    CinemaHomeScreen()
                }
            }
        }
    }
}

@Composable
private fun CinemaHomeScreen() {
    val rows = listOf(
        "Beliebte Filme" to listOf("Action", "Abenteuer", "Thriller", "Science-Fiction", "Drama"),
        "Serien entdecken" to listOf("Neue Serien", "Krimi", "Mystery", "Komödie", "Dokumentation"),
        "Kostenlos & legal ansehen" to listOf("Public Domain", "Mediatheken", "Open Content")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBackground)
            .padding(horizontal = 36.dp, vertical = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "PVUL",
                color = CinemaAccent,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "CINEMA",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Startseite     Filme     Serien     Suche     Meine Liste",
                color = Color(0xFFB8BBC8),
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(38.dp))
        Text(
            text = "Dein Kino. Eine Oberfläche.",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Filme und Serien entdecken – auf deinem Fernseher und Smartphone.",
            color = Color(0xFFB8BBC8),
            fontSize = 15.sp
        )

        Spacer(Modifier.height(34.dp))
        rows.forEach { (title, categories) ->
            Text(
                title,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(categories) { category ->
                    CategoryTile(category)
                }
            }
            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
private fun CategoryTile(label: String) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .width(190.dp)
            .height(112.dp)
            .background(
                color = if (isFocused) CinemaFocused else CinemaSurface,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { /* Navigation is added with the catalog feature. */ }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isFocused) CinemaAccent else Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
