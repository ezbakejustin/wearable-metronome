package com.ezbake.wearablemetronome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.*
import com.ezbake.wearablemetronome.ui.theme.WearableMetronomeTheme

/**
 * Main Activity for the Wearable Metronome app
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearableMetronomeTheme {
                MetronomeApp()
            }
        }
    }
}

/**
 * Main composable for the Metronome app - compact single-screen layout
 */
@Composable
fun MetronomeApp(
    viewModel: MetronomeViewModel = viewModel()
) {
    val bpm by viewModel.bpm.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val vibrationMode by viewModel.vibrationMode.collectAsState()
    
    var showNumberPad by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Main UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Vibration Mode Button (at top)
            VibrationButton(
                vibrationMode = vibrationMode,
                onClick = { viewModel.cycleVibrationMode() }
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // BPM label
            Text(
                text = "BPM",
                style = MaterialTheme.typography.caption2,
                color = Color.Gray
            )
            
            // BPM Controls Row: [-] [BPM] [+]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Decrease button
                Button(
                    onClick = { viewModel.decreaseBpm() },
                    modifier = Modifier.size(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color.DarkGray
                    )
                ) {
                    Text(
                        text = "−",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                // BPM Value - Clickable to open number pad
                Text(
                    text = "$bpm",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .widthIn(min = 70.dp)
                        .clickable { showNumberPad = true }
                )
                
                // Increase button
                Button(
                    onClick = { viewModel.increaseBpm() },
                    modifier = Modifier.size(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color.DarkGray
                    )
                ) {
                    Text(
                        text = "+",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Start/Stop Button
            Button(
                onClick = { viewModel.toggleMetronome() },
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(36.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (isRunning) Color(0xFFE53935) else Color(0xFF43A047)
                )
            ) {
                Text(
                    text = if (isRunning) "STOP" else "START",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        // Number Pad Overlay
        if (showNumberPad) {
            NumberPadOverlay(
                currentBpm = bpm,
                onDismiss = { showNumberPad = false },
                onSubmit = { newBpm ->
                    viewModel.setBpm(newBpm)
                    showNumberPad = false
                }
            )
        }
    }
}

/**
 * Full-screen number pad overlay for entering BPM
 * Supports swipe-to-dismiss gesture
 */
@Composable
fun NumberPadOverlay(
    currentBpm: Int,
    onDismiss: () -> Unit,
    onSubmit: (Int) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val maxDigits = 3 // Max BPM is 240, so 3 digits max
    
    // Helper to add digit with limit
    fun addDigit(digit: String) {
        if (inputText.length < maxDigits) {
            inputText += digit
        }
    }
    
    SwipeToDismissBox(
        onDismissed = { onDismiss() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(2.dp)
            ) {
                // Display current input or placeholder
                Text(
                    text = if (inputText.isEmpty()) "$currentBpm" else inputText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (inputText.isEmpty()) Color.Gray else Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Compact number pad grid
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Row 1: 1 2 3
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        CompactNumberButton("1") { addDigit("1") }
                        CompactNumberButton("2") { addDigit("2") }
                        CompactNumberButton("3") { addDigit("3") }
                    }
                    
                    // Row 2: 4 5 6
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        CompactNumberButton("4") { addDigit("4") }
                        CompactNumberButton("5") { addDigit("5") }
                        CompactNumberButton("6") { addDigit("6") }
                    }
                    
                    // Row 3: 7 8 9
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        CompactNumberButton("7") { addDigit("7") }
                        CompactNumberButton("8") { addDigit("8") }
                        CompactNumberButton("9") { addDigit("9") }
                    }
                    
                    // Row 4: Backspace, 0, Enter
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        // Backspace
                        Button(
                            onClick = { 
                                if (inputText.isNotEmpty()) {
                                    inputText = inputText.dropLast(1)
                                } else {
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.size(32.dp),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF424242)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Backspace,
                                contentDescription = "Backspace",
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                        
                        // 0
                        CompactNumberButton("0") { addDigit("0") }
                        
                        // Enter/Submit
                        Button(
                            onClick = {
                                val newBpm = inputText.toIntOrNull()
                                if (newBpm != null && newBpm in 40..240) {
                                    onSubmit(newBpm)
                                } else if (inputText.isEmpty()) {
                                    onDismiss()
                                } else {
                                    // Clamp to valid range
                                    val clamped = (newBpm ?: currentBpm).coerceIn(40, 240)
                                    onSubmit(clamped)
                                }
                            },
                            modifier = Modifier.size(32.dp),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF43A047)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Submit",
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact number button for the number pad (sized for watch screen)
 */
@Composable
fun CompactNumberButton(
    number: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(32.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color(0xFF303030)
        )
    ) {
        Text(
            text = number,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

/**
 * Vibration mode button that cycles through MEDIUM -> HIGH -> OFF -> LOW
 * Shows intensity using icon weight variations
 */
@Composable
fun VibrationButton(
    vibrationMode: VibrationMode,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .height(32.dp)
            .widthIn(min = 90.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color(0xFF303030)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (vibrationMode) {
                VibrationMode.OFF -> {
                    // Dimmed icon with slash through it
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Vibration,
                            contentDescription = "Vibration Off",
                            modifier = Modifier
                                .size(16.dp)
                                .alpha(0.4f)
                                .drawWithContent {
                                    drawContent()
                                    // Draw diagonal slash
                                    drawLine(
                                        color = Color.Gray,
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                },
                            tint = Color.Gray
                        )
                    }
                    Text(
                        text = "off",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray
                    )
                }
                VibrationMode.LOW -> {
                    // Slim/outlined icon
                    Icon(
                        imageVector = Icons.Outlined.Vibration,
                        contentDescription = "Low Vibration",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "low",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                }
                VibrationMode.MEDIUM -> {
                    // Normal/filled icon
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = "Medium Vibration",
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "med",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White
                    )
                }
                VibrationMode.HIGH -> {
                    // Bold/larger filled icon
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = "High Vibration",
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "high",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
