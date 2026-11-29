package br.com.robson.relogiocronometro

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class AppTab(val label: String) {
    CLOCK("Relógio"), STOPWATCH("Cronômetro"), TIMER("Temporizador")
}
private enum class AppTheme(val label: String) {
    DARK("Escuro"), LIGHT("Claro"), AMOLED("AMOLED")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FitnessClockApp() }
    }
}

@Composable
private fun FitnessClockApp() {
    var tab by remember { mutableStateOf(AppTab.CLOCK) }
    var theme by remember { mutableStateOf(AppTheme.DARK) }
    var gymMode by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val bg = when (theme) {
        AppTheme.DARK -> Color(0xFF10141D)
        AppTheme.LIGHT -> Color(0xFFF2F5FA)
        AppTheme.AMOLED -> Color.Black
    }
    val surface = when (theme) {
        AppTheme.DARK -> Color(0xFF1B2330)
        AppTheme.LIGHT -> Color.White
        AppTheme.AMOLED -> Color(0xFF101010)
    }
    val fg = if (theme == AppTheme.LIGHT) Color(0xFF172033) else Color(0xFFF4F7FC)
    val muted = if (theme == AppTheme.LIGHT) Color(0xFF657086) else Color(0xFF9BA9BC)
    val accent = Color(0xFF8BEE54)

    MaterialTheme(colorScheme = if (theme == AppTheme.LIGHT) lightColorScheme() else darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FITNESS TIME", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("Seu ritmo. Seu tempo.", color = fg, fontSize = if (gymMode) 29.sp else 25.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    var menuOpen by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { menuOpen = true }) {
                            Text("Tema  ▾", color = accent, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            AppTheme.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = { theme = option; menuOpen = false }
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppTab.values().forEach { item ->
                        val selected = tab == item
                        TextButton(
                            onClick = { tab = item },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = if (selected) accent else Color.Transparent,
                                contentColor = if (selected) Color(0xFF14200F) else muted
                            )
                        ) {
                            Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { gymMode = !gymMode }) {
                        Text(if (gymMode) "✓ MODO ACADEMIA" else "MODO ACADEMIA", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        if (!Settings.canDrawOverlays(context)) {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            context.startActivity(intent)
                            Toast.makeText(context, "Ative 'Permitir sobreposição' e volte ao app.", Toast.LENGTH_LONG).show()
                        } else {
                            context.startService(Intent(context, FloatingClockService::class.java).putExtra(FloatingClockService.EXTRA_MODE, FloatingClockService.MODE_CLOCK))
                        }
                    }) { Text("RELÓGIO FLUTUANTE", color = fg, fontSize = 9.sp) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        if (!Settings.canDrawOverlays(context)) {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                            Toast.makeText(context, "Ative 'Permitir sobreposição' e volte ao app.", Toast.LENGTH_LONG).show()
                        } else {
                            context.startService(Intent(context, FloatingClockService::class.java).putExtra(FloatingClockService.EXTRA_MODE, FloatingClockService.MODE_STOPWATCH))
                        }
                    }) { Text("CRONÔMETRO FLUTUANTE", color = fg, fontSize = 9.sp) }
                    TextButton(onClick = { context.stopService(Intent(context, FloatingClockService::class.java)) }) {
                        Text("FECHAR FLUTUANTE", color = muted, fontSize = 9.sp)
                    }
                }

                when (tab) {
                    AppTab.CLOCK -> ClockPanel(fg, muted, accent, surface, gymMode)
                    AppTab.STOPWATCH -> StopwatchPanel(fg, muted, accent, surface, gymMode)
                    AppTab.TIMER -> TimerPanel(fg, muted, accent, surface, gymMode)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "FEITO PARA A SUA ROTINA DE TREINO",
                    modifier = Modifier.fillMaxWidth(),
                    color = muted,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ClockPanel(fg: Color, muted: Color, accent: Color, surface: Color, gymMode: Boolean) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(250)
        }
    }
    val time = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    Column(
        Modifier.fillMaxWidth().height(420.dp).background(surface, RoundedCornerShape(28.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("HORA ATUAL", color = muted, letterSpacing = 3.sp, fontSize = 12.sp)
        Spacer(Modifier.height(22.dp))
        Text(time, color = fg, fontSize = if (gymMode) 68.sp else 54.sp, fontWeight = FontWeight.Black, letterSpacing = (-2).sp)
        Spacer(Modifier.height(18.dp))
        Box(Modifier.size(10.dp).background(accent, CircleShape))
        Spacer(Modifier.height(12.dp))
        Text("Mantenha o foco.", color = muted, fontSize = 15.sp)
    }
}

@Composable
private fun StopwatchPanel(fg: Color, muted: Color, accent: Color, surface: Color, gymMode: Boolean) {
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            delay(10)
            elapsed += 10
        }
    }
    Column(
        Modifier.fillMaxWidth().height(420.dp).background(surface, RoundedCornerShape(28.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("CRONÔMETRO", color = muted, letterSpacing = 3.sp, fontSize = 12.sp)
        Spacer(Modifier.height(26.dp))
        Text(formatMillis(elapsed), color = fg, fontSize = if (gymMode) 62.sp else 48.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF14200F))
            ) { Text(if (running) "PAUSAR" else "INICIAR", fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = { running = false; elapsed = 0L }) {
                Text("ZERAR", color = fg)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(if (running) "Treino em andamento" else "Pronto quando você estiver", color = muted)
    }
}

@Composable
private fun TimerPanel(fg: Color, muted: Color, accent: Color, surface: Color, gymMode: Boolean) {
    var minutes by remember { mutableIntStateOf(1) }
    var seconds by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableIntStateOf(60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (remaining == 0) running = false
    }
    LaunchedEffect(minutes, seconds) {
        if (!running) remaining = minutes * 60 + seconds
    }
    Column(
        Modifier.fillMaxWidth().height(420.dp).background(surface, RoundedCornerShape(28.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("DESCANSO ENTRE SÉRIES", color = muted, letterSpacing = 2.sp, fontSize = 11.sp)
        Spacer(Modifier.height(20.dp))
        Text(formatSeconds(remaining), color = fg, fontSize = if (gymMode) 70.sp else 58.sp, fontWeight = FontWeight.Black)
        if (!running) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NumberAdjust("MIN", minutes, { if (minutes > 0) minutes-- }, { minutes = (minutes + 1).coerceAtMost(99) }, fg, muted)
                NumberAdjust("SEG", seconds, { seconds = (seconds - 1).coerceAtLeast(0) }, { seconds = (seconds + 1).coerceAtMost(59) }, fg, muted)
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (running) running = false
                    else { if (remaining == 0) remaining = minutes * 60 + seconds; running = remaining > 0 }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF14200F))
            ) { Text(if (running) "PAUSAR" else "INICIAR", fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = { running = false; remaining = minutes * 60 + seconds }) {
                Text("REINICIAR", color = fg)
            }
        }
    }
}

@Composable
private fun NumberAdjust(label: String, value: Int, minus: () -> Unit, plus: () -> Unit, fg: Color, muted: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = muted, fontSize = 10.sp, letterSpacing = 2.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = minus) { Text("−", color = fg, fontSize = 24.sp) }
            Text(value.toString().padStart(2, '0'), color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = plus) { Text("+", color = fg, fontSize = 24.sp) }
        }
    }
}

private fun formatMillis(value: Long): String {
    val minutes = value / 60000
    val seconds = (value / 1000) % 60
    val centis = (value / 10) % 100
    return "%02d:%02d.%02d".format(minutes, seconds, centis)
}
private fun formatSeconds(value: Int): String = "%02d:%02d".format(value / 60, value % 60)
