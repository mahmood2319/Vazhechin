package ir.zej.vazhechin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Paper = Color(0xFFF4E8D2)
private val Teal = Color(0xFF174F4B)
private val Gold = Color(0xFFC49A45)
private val Ink = Color(0xFF493629)
private val Tile = Color(0xFFE7D5B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VazhechinScreen() }
    }
}

@Composable
fun VazhechinScreen() {
    val answers = listOf("باران", "نار", "بار")
    val baseLetters = listOf("ب", "ا", "ر", "ا", "ن")
    var wheelLetters by remember { mutableStateOf(baseLetters) }
    var word by remember { mutableStateOf("") }
    var coins by remember { mutableIntStateOf(120) }
    var found by remember { mutableStateOf(setOf<String>()) }
    var selected by remember { mutableStateOf(listOf<Int>()) }
    var message by remember { mutableStateOf("حروف را با انگشت به هم وصل کن") }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().background(Paper).padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("واژه‌چین", color = Teal, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("🪙 $coins", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("مرحلهٔ ۱", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Tile), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("واژه‌های پنهان را پیدا کن", color = Ink, fontSize = 16.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        answers.forEach { answer ->
                            Text(
                                if (answer in found) answer else "ـ".repeat(answer.length),
                                color = Teal, fontSize = 23.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("پیدا شده: ${found.size} از ${answers.size}", color = Ink, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEBDDC4)), shape = RoundedCornerShape(18.dp)) {
                Box(Modifier.fillMaxWidth().height(54.dp), contentAlignment = Alignment.Center) {
                    Text(word.ifBlank { "کلمه‌ات اینجا ساخته می‌شود" }, color = Teal, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(message, color = Ink, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier.size(300.dp).pointerInput(wheelLetters) {
                    fun hitIndex(x: Float, y: Float): Int? {
                        val center = size.width / 2f
                        val radius = size.width * 0.35f
                        val hitRadius = size.width * 0.19f
                        return wheelLetters.indices.firstOrNull { index ->
                            val angle = Math.toRadians((-90.0 + index * 360.0 / wheelLetters.size))
                            val cx = center + cos(angle).toFloat() * radius
                            val cy = center + sin(angle).toFloat() * radius
                            hypot(x - cx, y - cy) <= hitRadius
                        }
                    }
                    detectDragGestures(
                        onDragStart = { point ->
                            val hit = hitIndex(point.x, point.y)
                            selected = if (hit == null) emptyList() else listOf(hit)
                            word = selected.joinToString("") { wheelLetters[it] }
                        },
                        onDragEnd = {
                            word = selected.joinToString("") { wheelLetters[it] }
                            if (word.isNotEmpty()) message = "حالا واژه را ثبت کن"
                        },
                        onDragCancel = { selected = emptyList() }
                    ) { change, _ ->
                        change.consume()
                        val hit = hitIndex(change.position.x, change.position.y)
                        if (hit != null && hit !in selected) {
                            selected = selected + hit
                            word = selected.joinToString("") { wheelLetters[it] }
                        }
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(270.dp).background(Color(0xFFD8C39D), CircleShape))
                wheelLetters.forEachIndexed { index, letter ->
                    val angle = Math.toRadians((-90.0 + index * 360.0 / wheelLetters.size))
                    val x = 150.0 + cos(angle) * 105.0 - 28.0
                    val y = 150.0 + sin(angle) * 105.0 - 28.0
                    Box(
                        Modifier.offset(x = x.dp, y = y.dp).size(56.dp)
                            .background(if (index in selected) Gold else Teal, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(letter, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(Modifier.size(74.dp).background(Gold, CircleShape), contentAlignment = Alignment.Center) {
                    Text("واژه", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { word = ""; selected = emptyList(); message = "حروف را با انگشت به هم وصل کن" }) {
                    Text("پاک کردن", color = Teal)
                }
                Button(
                    onClick = {
                        if (word in answers && word !in found) {
                            found = found + word
                            coins += 10
                            message = "آفرین! واژه پیدا شد 🌟"
                        } else if (word in found) {
                            message = "این واژه را قبلاً پیدا کرده‌ای"
                        } else {
                            message = "این واژه در جدول نیست؛ دوباره تلاش کن"
                        }
                        word = ""
                        selected = emptyList()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) { Text("ثبت واژه", color = Ink, fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = {
                    wheelLetters = wheelLetters.shuffled()
                    word = ""
                    selected = emptyList()
                    message = "ترتیب حروف عوض شد"
                }) { Text("مخلوط", color = Teal) }
            }
            Spacer(Modifier.height(8.dp))
            if (found.size == answers.size) {
                Text("مرحله با موفقیت تمام شد!", color = Teal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
