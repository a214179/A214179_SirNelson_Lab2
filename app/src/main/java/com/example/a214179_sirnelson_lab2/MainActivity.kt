package com.example.a214179_sirnelson_lab2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214179_sirnelson_lab2.ui.theme.A214179_SirNelson_Lab2Theme
import java.text.SimpleDateFormat
import java.util.*

data class WaterEntry(val time: String, val label: String, val amount: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A214179_SirNelson_Lab2Theme {
                WaterTrackerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackerScreen() {
    val context = LocalContext.current
    val primaryNavy = Color(0xFF0D47A1)
    val lightBackground = Color(0xFFF0F7FF)
    val targetIntake = 2000

    //  Add Water Dialog
    var showDialog by remember { mutableStateOf(false) } //remember to store value in memory, popup thingy
    var inputText by remember { mutableStateOf("") }
    var inputLabel by remember { mutableStateOf("") }

    // For Water Log, parent state hoisting
    var waterLog by remember {
        mutableStateOf(
            listOf(
                WaterEntry("08:15 AM", "Morning Hydration", 250), //kalau no remember, new water list tu takkan added
                WaterEntry("10:30 AM", "Post-Workout", 500) // no mutableStateOf, UI takkan auto recompose
            )
        )
    }

    // For Name Popup
    var showNameDialog by remember { mutableStateOf(true) } //popup untuk dialog nama
    var userName by remember { mutableStateOf("") }

    val currentIntake = waterLog.sumOf { it.amount }
    val remaining = (targetIntake - currentIntake).coerceAtLeast(0) //wont be below 0
    val progress = currentIntake.toFloat() / targetIntake.toFloat()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (userName.isNotBlank()) "$userName's HydroBuddy" else "HydroBuddy", //app title akan update automatically
                        color = primaryNavy,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { Toast.makeText(context, "Home", Toast.LENGTH_SHORT).show() }) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = primaryNavy)
                    }
                },
                actions = {
                    IconButton(onClick = { Toast.makeText(context, "History", Toast.LENGTH_SHORT).show() }) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = primaryNavy)
                    }
                    IconButton(onClick = { Toast.makeText(context, "Settings", Toast.LENGTH_SHORT).show() }) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = primaryNavy)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = lightBackground)
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(lightBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            // 💡 Pro Tip
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(55.dp).background(Color.White, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = primaryNavy)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Pro Tip: Sip slowly to keep your body hydrated longer!",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.Black.copy(alpha = 0.7f)
                    )
                }
            }

            // 🔵 Half-circle + center target
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(280.dp)
                    .padding(top = 10.dp)
            ) {
                GradientHalfCircle(progress = progress, modifier = Modifier.size(250.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(190.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF2196F3), Color(0xFF0D47A1))
                            ),
                            shape = RoundedCornerShape(100.dp)
                        )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$remaining", fontSize = 42.sp, color = Color.White, fontWeight = FontWeight.Black)
                        Text("mL to go", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 📋 Activity log
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Activity Log", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryNavy)
                        FilledIconButton(
                            onClick = { showDialog = true },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = primaryNavy)
                        ) {
                            Text("+", color = Color.White, fontSize = 20.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    waterLog.forEachIndexed { index, entry -> //child for state hoisting
                        RecordRowUnique(entry.time, entry.label, "${entry.amount} mL")
                        if (index < waterLog.size - 1) Divider(thickness = 1.dp, color = Color(0xFFF1F1F1))
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 📝 Matric number footer
            Text(
                "Matric No: A214179",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }

    // ✅ Add Water Dialog
    if (showDialog) {
        val focusRequester = remember { FocusRequester() }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Water") },
            text = {
                Column {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Amount (mL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = inputLabel,
                        onValueChange = { inputLabel = it },
                        label = { Text("Label") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val added = inputText.toIntOrNull() ?: 0
                    if (added > 0) {
                        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                        waterLog = waterLog + WaterEntry(time, inputLabel.ifBlank { "Custom" }, added)
                    }

                    inputText = ""
                    inputLabel = ""
                    showDialog = false

                    Toast.makeText(context, "Added $added mL", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    // ✅ Name Popup Dialog at start
    if (showNameDialog) {
        var nameInput by remember { mutableStateOf("") }
        val focusRequester = remember { FocusRequester() }

        AlertDialog(
            onDismissRequest = { /* optional: prevent dismiss */ },
            title = { Text("Enter Your Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    userName = nameInput.ifBlank { "HydroBuddy" }
                    showNameDialog = false
                }) {
                    Text("OK")
                }
            }
        )

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }
}

@Composable
fun GradientHalfCircle(progress: Float, modifier: Modifier = Modifier) {
    val gradient = Brush.sweepGradient(
        listOf(Color(0xFF81D4FA), Color(0xFF0288D1), Color(0xFF0D47A1))
    )
    Canvas(modifier = modifier) {
        drawArc(
            color = Color.LightGray.copy(alpha = 0.2f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            brush = gradient,
            startAngle = 180f,
            sweepAngle = 180f * progress,
            useCenter = false,
            style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun RecordRowUnique(time: String, label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
            Text(time, fontSize = 12.sp, color = Color.Gray)
        }
        Text(amount, fontSize = 16.sp, color = Color(0xFF2196F3), fontWeight = FontWeight.ExtraBold)
    }
}