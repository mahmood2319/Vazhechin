package ir.zej.vazhechin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFF4E8D2)
private val Teal = Color(0xFF174F4B)
private val Gold = Color(0xFFC49A45)
private val Ink = Color(0xFF493629)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VazhechinScreen() }
    }
}

@Composable
fun VazhechinScreen() {
    var letters by remember { mutableStateOf("") }
    var coins by remember { mutableIntStateOf(120) }
    val answers = listOf("باران", "آبان")
    var found by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().background(Paper).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("واژه‌چین", color = Teal, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("🪙 $coins", color = Ink, fontSize = 18.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text("مرحلهٔ ۱", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7D5B5))) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("واژه‌های پنهان را پیدا کن", color = Ink, fontSize = 17.sp)
                    Spacer(Modifier.height(14.dp))
                    answers.forEach { word ->
                        Text(if (word in found) word else "ـ  ـ  ـ  ـ", color = Teal, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text(letters.ifBlank { "حروف را انتخاب کن" }, color = Teal, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("ب", "ا", "ر", "ن").forEach { letter ->
                    Button(
                        onClick = { letters += letter },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 17.dp, vertical = 13.dp)
                    ) { Text(letter, fontSize = 24.sp) }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { letters = "" }) { Text("پاک کردن") }
                Button(onClick = {
                    if (letters in answers) found = found + letters
                    letters = ""
                }, colors = ButtonDefaults.buttonColors(containerColor = Gold)) { Text("ثبت واژه", color = Ink) }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
