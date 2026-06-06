package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

data class StrokePath(
    val path: Path,
    val color: Color,
    val width: Float,
    val tool: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MakeupGameScreen()
            }
        }
    }
}

@Composable
fun MakeupGameScreen() {
    var currentTool by remember { mutableStateOf("Lipstick") }
    var currentColor by remember { mutableStateOf(Color(0xFFFF4081)) }
    val paths = remember { mutableStateListOf<StrokePath>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    val tools = listOf("Lipstick", "Eyeshadow", "Blush")
    val lipstickColors = listOf(
        Color(0xFFFF4081), Color(0xFFC2185B), Color(0xFF880E4F),
        Color(0xFFD32F2F), Color(0xFFB71C1C), Color(0xFFF06292)
    )
    val eyeshadowColors = listOf(
        Color(0xFF9575CD), Color(0xFF5E35B1), Color(0xFF4FC3F7),
        Color(0xFF039BE5), Color(0xFF81C784), Color(0xFF388E3C)
    )
    val blushColors = listOf(
        Color(0xFFFFAB91), Color(0xFFFFCCBC), Color(0xFFF48FB1),
        Color(0xFFF06292), Color(0xFFE57373)
    )

    val currentColors = when (currentTool) {
        "Lipstick" -> lipstickColors
        "Eyeshadow" -> eyeshadowColors
        else -> blushColors
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFFFF1F0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Makeup Artist",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD81B60)
                ),
                modifier = Modifier.padding(16.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .shadow(12.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
            ) {
                // Model Face
                Image(
                    painter = painterResource(id = R.drawable.img_model_face_1780741264997),
                    contentDescription = "Model",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Drawing Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(currentTool, currentColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentPath = Path().apply { moveTo(offset.x, offset.y) }
                                },
                                onDrag = { change, dragAmount ->
                                    currentPath?.lineTo(change.position.x, change.position.y)
                                    // Visual feedback is managed by the paths list
                                },
                                onDragEnd = {
                                    currentPath?.let {
                                        paths.add(StrokePath(it, currentColor.copy(alpha = 0.5f), 
                                            when(currentTool) {
                                                "Blush" -> 100f
                                                "Eyeshadow" -> 40f
                                                else -> 20f
                                            }, 
                                            currentTool))
                                    }
                                    currentPath = null
                                }
                            )
                        }
                ) {
                    paths.forEach { strokePath ->
                        drawPath(
                            path = strokePath.path,
                            color = strokePath.color,
                            style = Stroke(
                                width = strokePath.width,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                    currentPath?.let {
                        drawPath(
                            path = it,
                            color = currentColor.copy(alpha = 0.5f),
                            style = Stroke(
                                width = when(currentTool) {
                                    "Blush" -> 100f
                                    "Eyeshadow" -> 40f
                                    else -> 20f
                                },
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tool Palette
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.9f),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tool Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        tools.forEach { tool ->
                            val isSelected = currentTool == tool
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { 
                                        currentTool = tool 
                                        currentColor = when(tool) {
                                            "Lipstick" -> lipstickColors[0]
                                            "Eyeshadow" -> eyeshadowColors[0]
                                            else -> blushColors[0]
                                        }
                                    }
                                    .padding(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) Color(0xFFF48FB1) else Color(0xFFF5F5F5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = tool,
                                        tint = if (isSelected) Color.White else Color.Gray,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Text(
                                    text = tool,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color(0xFFD81B60) else Color.Gray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

                    // Color Picker
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        items(currentColors) { color ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { currentColor = color }
                                    .then(
                                        if (currentColor == color) {
                                            Modifier.background(Color.White.copy(alpha = 0.3f))
                                        } else Modifier
                                    )
                                    .shadow(if (currentColor == color) 4.dp else 0.dp, CircleShape)
                            )
                        }
                    }
                    
                    IconButton(
                        onClick = { paths.clear() },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
