package com.example.telelax.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.telelax.ui.components.SectionHeader
import com.example.telelax.ui.components.SettingsRow
import com.example.telelax.ui.components.StatCard
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed
import com.example.telelax.ui.theme.TraktRedDim

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(TraktRed, TraktRedDim))),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Alex Morgan",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text("@alexm", style = MaterialTheme.typography.bodySmall, color = AmoledTextSecondary)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("YOUR YEAR", style = MaterialTheme.typography.labelMedium, color = TraktRed)
        Spacer(Modifier.height(8.dp))
        Row {
            StatCard("312", "Movies", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard("87", "Shows", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row {
            StatCard("1,204", "Episodes", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard("386 h", "Watched", Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader("Streak")
        Spacer(Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("12 days", style = MaterialTheme.typography.titleLarge, color = TraktRed)
                Spacer(Modifier.weight(1f))
                Text("Best: 28 days", style = MaterialTheme.typography.bodySmall, color = AmoledTextSecondary)
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader("Settings")
        SettingsRow("Account")
        SettingsRow("App preferences")
        SettingsRow("About TeleLax")
    }
}
