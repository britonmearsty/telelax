package com.example.telelax.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.telelax.ui.TmdbViewModel
import com.example.telelax.ui.components.CatalogShelf
import com.example.telelax.ui.theme.TraktRed

@Composable
fun DiscoverScreen(
    viewModel: TmdbViewModel,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogs by viewModel.catalogs.collectAsStateWithLifecycle()

    Box(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Text(
                text = "CATALOGS",
                style = MaterialTheme.typography.labelMedium,
                color = TraktRed,
            )
            Text(
                text = "Discover",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(24.dp))
            catalogs.forEachIndexed { index, catalog ->
                CatalogShelf(
                    title = catalog.title,
                    items = catalog.items,
                    isLoading = catalog.isLoading,
                    error = catalog.error,
                    onRetry = { viewModel.reloadCatalog(catalog.key) },
                    onItemClick = viewModel::openDetails,
                )
                if (index != catalogs.lastIndex) {
                    Spacer(Modifier.height(28.dp))
                }
            }
            Spacer(Modifier.height(88.dp))
        }

        FloatingActionButton(
            onClick = onSearchClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = TraktRed,
            contentColor = Color.Black,
        ) {
            Icon(Icons.Filled.Search, contentDescription = "Search")
        }
    }
}
