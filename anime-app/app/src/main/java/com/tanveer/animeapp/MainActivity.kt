package com.tanveer.animeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AnimeApp() }
    }
}

private val Night = Color(0xFF090B12)
private val Panel = Color(0xFF151925)
private val Accent = Color(0xFF9B8CFF)

@Composable
private fun AnimeApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val titles = listOf("Violet Evergarden", "Frieren", "Mob Psycho 100", "Your Name")
    Surface(modifier = Modifier.fillMaxSize(), color = Night) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).padding(top = 28.dp)) {
                Text(
                    "KONNICHIWA",
                    color = Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Text(
                    "Find your next\nfavorite story.",
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp)
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "FEATURED PICKS",
                    color = Color(0xFF9AA2B5),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(titles) { title ->
                        Column(
                            modifier = Modifier
                                .padding(start = if (title == titles.first()) 20.dp else 0.dp)
                                .background(Panel, RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(145.dp)
                                    .fillMaxWidth()
                                    .background(Color(0xFF272D42), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✦", color = Accent, fontSize = 36.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Anime discovery", color = Color(0xFF9AA2B5), fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    "YOUR NEXT BINGE STARTS HERE",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Text(
                    "Explore stories, build your watchlist, and keep your progress in one place.",
                    color = Color(0xFF9AA2B5),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Discover", "Watchlist").forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            when (index) {
                                0 -> androidx.compose.material3.Icon(Icons.Default.Home, contentDescription = null)
                                1 -> androidx.compose.material3.Icon(Icons.Default.Search, contentDescription = null)
                                else -> androidx.compose.material3.Icon(Icons.Default.Bookmark, contentDescription = null)
                            }
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}
