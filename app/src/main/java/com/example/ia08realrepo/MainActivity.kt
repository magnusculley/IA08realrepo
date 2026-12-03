package com.example.ia08realrepo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

// Model to hold lines
data class Stroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DoodleApp()
        }
    }
}

@Composable
fun DoodleApp() {
    // List of finished strokes
    val strokes = remember { mutableStateListOf<Stroke>() }
    // Line currently being drawn
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }

    var brushColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableFloatStateOf(10f) }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {

        // Tool panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.LightGray)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color choices
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Black
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Black, CircleShape)
                            .border(
                                width = if (brushColor == Color.Black) 3.dp else 1.dp,
                                color = Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { brushColor = Color.Black }
                    )
                    // Red
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Red, CircleShape)
                            .border(
                                width = if (brushColor == Color.Red) 3.dp else 1.dp,
                                color = Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { brushColor = Color.Red }
                    )
                    // Blue
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Blue, CircleShape)
                            .border(
                                width = if (brushColor == Color.Blue) 3.dp else 1.dp,
                                color = Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { brushColor = Color.Blue }
                    )
                    // Green
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Green, CircleShape)
                            .border(
                                width = if (brushColor == Color.Green) 3.dp else 1.dp,
                                color = Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { brushColor = Color.Green }
                    )
                    // Eraser (white)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White, CircleShape)
                            .border(
                                width = if (brushColor == Color.White) 3.dp else 1.dp,
                                color = Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { brushColor = Color.White }
                    )
                }

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        if (strokes.isNotEmpty()) {
                            strokes.removeAt(strokes.size - 1)
                        }
                    }) {
                        Text("Undo")
                    }

                    Button(onClick = {
                        strokes.clear()
                    }) {
                        Text("Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Brush size slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Size: " + brushSize.toInt().toString())
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = brushSize,
                    onValueChange = { brushSize = it },
                    valueRange = 5f..80f
                )
            }
        }

        // Canvas drawing area
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .clipToBounds()
                .pointerInput(brushColor, brushSize) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPoints = listOf(offset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPoints = currentPoints + change.position
                        },
                        onDragEnd = {
                            if (currentPoints.isNotEmpty()) {
                                strokes.add(Stroke(currentPoints, brushColor, brushSize))
                                currentPoints = listOf()
                            }
                        },
                        onDragCancel = {
                            currentPoints = listOf()
                        }
                    )
                }
        ) {
            // Draw all previous lines
            for (stroke in strokes) {
                drawPoints(
                    points = stroke.points,
                    pointMode = PointMode.Polygon,
                    color = stroke.color,
                    strokeWidth = stroke.strokeWidth,
                    cap = StrokeCap.Round
                )
            }

            // Draw current active line
            drawPoints(
                points = currentPoints,
                pointMode = PointMode.Polygon,
                color = brushColor,
                strokeWidth = brushSize,
                cap = StrokeCap.Round
            )
        }
    }
}