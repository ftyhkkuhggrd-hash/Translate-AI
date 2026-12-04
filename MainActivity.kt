package com.translateai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TranslateAiScreen() }
    }
}

private data class SourceLink(val title: String, val url: String, val host: String)
private data class Message(val text: String, val user: Boolean, val links: List<SourceLink> = emptyList())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TranslateAiScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("translateai", Context.MODE_PRIVATE) }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_key", "") ?: "") }
    var showKeyDialog by remember { mutableStateOf(apiKey.isBlank()) }
    var searchEnabled by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val chat = remember { mutableStateListOf<Message>() }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF2457C5))) {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("TranslateAI") }, actions = {
                    TextButton(onClick = { showKeyDialog = true }) { Text("ตั้งค่า API") }
                })
            },
            bottomBar = {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = searchEnabled, onCheckedChange = { searchEnabled = it })
                        Spacer(Modifier.width(8.dp))
                        Text("ค้นหาข้อมูลด้วย Google")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
                            placeholder = { Text("พิมพ์ข้อความหรือสิ่งที่ต้องการค้นหา") }, maxLines = 4
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(enabled = input.isNotBlank() && !loading, onClick = {
                            val question = input.trim()
                            input = ""
                            chat.add(Message(question, true))
                            loading = true
                            error = ""
                            scope.launch {
                                try {
                                    val answer = withContext(Dispatchers.IO) {
                                        GeminiApi.ask(apiKey, question, searchEnabled)
                                    }
                                    chat.add(Message(answer.first, false, answer.second))
                                } catch (t: Throwable) {
                                    val message = t.message ?: "เกิดข้อผิดพลาดในการเชื่อมต่อ"
                                    error = message
                                    chat.add(Message("ขออภัย: $message", false))
                                } finally { loading = false }
                            }
                        }) { Text("ส่ง") }
                    }
                }
            }
        ) { insets ->
            Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 12.dp)) {
                if (searchEnabled) Text("โหมดค้นหาเปิดอยู่", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(vertical = 5.dp))
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (chat.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("เริ่มสนทนากับ TranslateAI ได้เลย\nใส่ Gemini API Key ในตั้งค่า API ก่อนใช้งาน",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(chat) { message ->
                            Column(
                                Modifier.fillMaxWidth()
                                    .padding(start = if (message.user) 36.dp else 0.dp, end = if (message.user) 0.dp else 20.dp)
                                    .background(if (message.user) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(16.dp)).padding(12.dp)
                            ) {
                                Text(if (message.user) "คุณ" else "TranslateAI", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(message.text)
                                message.links.forEach { link ->
                                    Spacer(Modifier.height(8.dp))
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(10.dp)) {
                                            Text(link.title.ifBlank { link.host }, color = MaterialTheme.colorScheme.primary)
                                            Text(link.host, style = MaterialTheme.typography.labelSmall)
                                            Row {
                                                TextButton(onClick = { openLink(context, link.url) }) { Text("เปิดลิงก์") }
                                                TextButton(onClick = { copyLink(context, link.url) }) { Text("คัดลอก") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKeyDialog) {
        AlertDialog(
            onDismissRequest = { if (apiKey.isNotBlank()) showKeyDialog = false },
            title = { Text("ตั้งค่า Gemini API Key") },
            text = {
                Column {
                    Text("ใส่ API Key เพื่อใช้งานแชตและ Google Search Grounding")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it },
                        label = { Text("Gemini API Key") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    apiKey = apiKey.trim()
                    prefs.edit().putString("gemini_key", apiKey).apply()
                    showKeyDialog = false
                }) { Text("บันทึก") }
            },
            dismissButton = { if (apiKey.isNotBlank()) TextButton(onClick = { showKeyDialog = false }) { Text("ปิด") } }
        )
    }
}

private fun openLink(context: Context, raw: String) {
    val uri = validHttpUri(raw) ?: run {
        Toast.makeText(context, "ลิงก์ไม่ถูกต้อง", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        copyLink(context, raw)
        Toast.makeText(context, "เปิดเบราว์เซอร์ไม่ได้ คัดลอกลิงก์ให้แล้ว", Toast.LENGTH_LONG).show()
    }
}

private fun copyLink(context: Context, raw: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("URL", raw))
    Toast.makeText(context, "คัดลอกลิงก์แล้ว", Toast.LENGTH_SHORT).show()
}

private fun validHttpUri(raw: String): Uri? = try {
    val uri = Uri.parse(raw.trim())
    if (uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()) uri else null
} catch (_: Exception) { null }

private object GeminiApi {
    private const val MODEL = "gemini-2.5-flash"

    fun ask(key: String, prompt: String, search: Boolean): Pair<String, List<SourceLink>> {
        require(key.isNotBlank()) { "กรุณาใส่ Gemini API Key ในตั้งค่า API" }
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=${Uri.encode(key)}"
        val request = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            if (search) put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
        }
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            connection.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val apiMessage = runCatching { JSONObject(raw).optJSONObject("error")?.optString("message") }.getOrNull()
                throw IllegalStateException(apiMessage?.takeIf { it.isNotBlank() } ?: "Gemini API ตอบกลับ HTTP $status")
            }
            val root = JSONObject(raw)
            val candidate = root.optJSONArray("candidates")?.optJSONObject(0)
                ?: throw IllegalStateException("AI ไม่ได้ส่งคำตอบกลับมา")
            val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
            val answer = buildString {
                if (parts != null) for (i in 0 until parts.length()) append(parts.optJSONObject(i)?.optString("text").orEmpty())
            }.ifBlank { "AI ไม่ได้ส่งข้อความตอบกลับ" }
            val links = mutableListOf<SourceLink>()
            val chunks = candidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
            if (chunks != null) for (i in 0 until chunks.length()) {
                val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                val url = web.optString("uri")
                val uri = validHttpUri(url) ?: continue
                if (links.none { it.url == uri.toString() }) links.add(
                    SourceLink(web.optString("title").ifBlank { uri.host.orEmpty() }, uri.toString(), uri.host.orEmpty())
                )
            }
            return answer to links
        } finally { connection.disconnect() }
    }
}
