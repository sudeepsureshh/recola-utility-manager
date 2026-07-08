package com.example.recolautilitymanager.properties

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recolautilitymanager.R
import com.example.recolautilitymanager.location.LocationUiState
import kotlin.random.Random

@Composable
fun PropertyLocationSection(
    uiState: LocationUiState,
    latitude: Double?,
    longitude: Double?,
    onLocationChanged: (Double, Double) -> Unit,
    onUseMyLocation: () -> Unit,
    onClearLocation: () -> Unit
) {
    var pinOffset by remember { mutableStateOf<Offset?>(null) }
    val density = LocalDensity.current
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Property location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Property location",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Tap on the map to drop a pin, or use your current GPS location.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .onSizeChanged { mapSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->

                            pinOffset = tapOffset
                            val randomLat = 53.3800 + Random.nextDouble(-0.01, 0.01)
                            val randomLon = -1.4700 + Random.nextDouble(-0.01, 0.01)
                            onLocationChanged(randomLat, randomLon)
                        }
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sheffieldmap),
                    contentDescription = "Map background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                val effectivePinOffset: Offset? = when {
                    pinOffset != null -> pinOffset
                    latitude != null && longitude != null && mapSize != IntSize.Zero ->
                        Offset(mapSize.width / 2f, mapSize.height / 2f)
                    else -> null
                }

                if (effectivePinOffset == null) {
                    Text(
                        text = "Tap to drop a pin",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Center),
                        textAlign = TextAlign.Center
                    )
                }

                if (latitude != null && longitude != null && effectivePinOffset != null) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Property pin",
                        tint = Color(0xFFE53935),
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.TopStart)
                            .offset {
                                val halfWidthPx = with(density) { 13.dp.toPx() }
                                val fullHeightPx = with(density) { 26.dp.toPx() }

                                val x = (effectivePinOffset.x - halfWidthPx).toInt()
                                val y = (effectivePinOffset.y - fullHeightPx).toInt()

                                IntOffset(x, y)
                            }
                    )
                }
            }
            val statusText = when {
                latitude != null && longitude != null ->
                    "Pin set at: ${"%.5f".format(latitude)}, ${"%.5f".format(longitude)}"
                uiState.error != null ->
                    uiState.error
                uiState.isLoading ->
                    "Getting your location…"
                else ->
                    "No location set."
            }

            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (uiState.error != null)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (mapSize.width > 0 && mapSize.height > 0) {
                            val minX = (mapSize.width * 0.2f).toInt()
                            val maxX = (mapSize.width * 0.8f).toInt()
                            val minY = (mapSize.height * 0.2f).toInt()
                            val maxY = (mapSize.height * 0.8f).toInt()
                            val randomX = Random.nextInt(minX, maxX).toFloat()
                            val randomY = Random.nextInt(minY, maxY).toFloat()
                            pinOffset = Offset(randomX, randomY)
                        }

                        val randomLat = 53.3800 + Random.nextDouble(-0.01, 0.01)
                        val randomLon = -1.4700 + Random.nextDouble(-0.01, 0.01)
                        onLocationChanged(randomLat, randomLon)
                        onUseMyLocation()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Use my\nlocation",
                        lineHeight = 16.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        pinOffset = null
                        onClearLocation()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Clear pin")
                }
            }

            Text(
                text = "Coordinates are saved with the property and work completely offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}