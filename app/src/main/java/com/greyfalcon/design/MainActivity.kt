package com.greyfalcon.design

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint as NativePaint
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import java.io.OutputStream
import kotlin.math.min

private val Ink = Color(0xFF090C12)
private val Panel = Color(0xFF141A24)
private val Panel2 = Color(0xFF202B3B)
private val Cyan = Color(0xFF20D7EE)
private val Violet = Color(0xFF9366F5)
private val Soft = Color(0xFF9AA8BA)
private val AccentPink = Color(0xFFFF5F87)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GreyfalconApp() }
    }
}

private enum class Page(val label: String) {
    HOME("Ana Sayfa"), LOGO("Logo"), PHOTO("Fotoğraf"), VIDEO("Video"), AI("Yerel AI")
}

@Composable
private fun GreyfalconApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var editorOpen by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Violet, background = Ink, surface = Panel,
        onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
    )) {
        if (editorOpen) {
            DesignEditor(onBack = { editorOpen = false })
        } else {
            Scaffold(
                containerColor = Ink,
                bottomBar = {
                    NavigationBar(containerColor = Panel) {
                        listOf(Page.HOME, Page.LOGO, Page.PHOTO, Page.VIDEO, Page.AI).forEach { item ->
                            NavigationBarItem(
                                selected = page == item,
                                onClick = { page = item },
                                icon = {
                                    Icon(when (item) {
                                        Page.HOME -> Icons.Default.Home
                                        Page.LOGO -> Icons.Default.Palette
                                        Page.PHOTO -> Icons.Default.Image
                                        Page.VIDEO -> Icons.Default.Movie
                                        Page.AI -> Icons.Default.AutoAwesome
                                    }, contentDescription = item.label)
                                },
                                label = { Text(item.label, fontSize = 9.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Cyan, selectedTextColor = Cyan,
                                    indicatorColor = Panel2, unselectedIconColor = Soft,
                                    unselectedTextColor = Soft
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    BrandHeader()
                    when (page) {
                        Page.HOME -> HomePage(
                            onCreate = { editorOpen = true },
                            onNavigate = { page = it }
                        )
                        Page.LOGO -> ModulePage(
                            "Logo Tasarım Stüdyosu", "Özgün logo fikirlerini çalışma alanında oluştur.",
                            listOf("Tipografik logo", "Amblem ve monogram", "Geometrik şekiller", "Renk varyasyonları", "Şeffaf PNG dışa aktarma"),
                            onOpen = { editorOpen = true }
                        )
                        Page.PHOTO -> ModulePage(
                            "Fotoğraf Stüdyosu", "Fotoğrafını içe aktar ve temel düzenlemelerini yap.",
                            listOf("Fotoğraf içe aktarma", "Tuval üzerine çizim", "Yazı ve şekil ekleme", "Renkli tasarım katmanları", "PNG dışa aktarma"),
                            onOpen = { editorOpen = true }
                        )
                        Page.VIDEO -> ModulePage(
                            "Video Stüdyosu", "Video düzenleme modülü sonraki sürüm için planlandı.",
                            listOf("Video içe aktarma – planlandı", "Zaman çizelgesi – planlandı", "Kesme ve birleştirme – planlandı", "Ses ve geçişler – planlandı"),
                            onOpen = { editorOpen = true },
                            note = "Bu sürümde video işleme henüz uygulanmadı."
                        )
                        Page.AI -> ModulePage(
                            "Çevrimdışı AI Merkezi", "İnternet kullanmayan yerel çalışma yaklaşımı.",
                            listOf("Cihaz içi model altyapısı", "Türkçe komut arayüzü", "Model yöneticisi", "Düşük bellek modu"),
                            onOpen = { editorOpen = true },
                            note = "Bu pakette üretken AI modeli bulunmuyor. Gerçek görsel üretimi için ayrıca uyumlu bir model ve cihaz testi gerekir."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).background(Panel2, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text("G", color = Cyan, fontWeight = FontWeight.Black, fontSize = 25.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("GREYFALCON DESIGN", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp, fontSize = 15.sp)
            Text("OFFLINE CREATIVE STUDIO", color = Soft, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
        Box(Modifier.size(9.dp).background(Cyan, CircleShape))
    }
}

@Composable
private fun HomePage(onCreate: () -> Unit, onNavigate: (Page) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Fikirlerini tasarıma dönüştür.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Her zaman yanında. Temel araçlar çevrimdışı.", color = Soft, fontSize = 13.sp)
        }
        Column(
            Modifier.fillMaxWidth().background(Panel2, RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFF34465D), RoundedCornerShape(20.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Brush, null, tint = Cyan)
                Spacer(Modifier.width(9.dp))
                Text("Yeni tasarım oluştur", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Text("Boş tuval aç; çizim, metin, şekil ve görsel ekle.", color = Soft, fontSize = 13.sp)
            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(7.dp)); Text("Tasarım alanını aç", fontWeight = FontWeight.Bold)
            }
        }
        Text("TASARIM STÜDYOLARI", color = Soft, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        StudioRow(Icons.Default.Palette, "Logo tasarımı", "Amblem, şekil ve tipografi", onClick = { onNavigate(Page.LOGO) })
        StudioRow(Icons.Default.Image, "Fotoğraf düzenleme", "Görsel içe aktar ve düzenle", onClick = { onNavigate(Page.PHOTO) })
        StudioRow(Icons.Default.Movie, "Video stüdyosu", "Video araçları yol haritası", onClick = { onNavigate(Page.VIDEO) })
        StudioRow(Icons.Default.AutoAwesome, "Çevrimdışı AI", "Yerel model altyapısı", onClick = { onNavigate(Page.AI) })
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Layers, null, tint = Violet)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Offline-first", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Ağ izni yoktur; projeler cihazında işlenir.", color = Soft, fontSize = 11.sp)
            }
        }
        Text("SÜRÜM 0.2.0  •  ANDROID", color = Soft, fontSize = 10.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun StudioRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).background(Panel2, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Cyan)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Soft, fontSize = 11.sp)
        }
        Text("›", color = Cyan, fontSize = 25.sp)
    }
}

@Composable
private fun ModulePage(title: String, subtitle: String, features: List<String>, onOpen: () -> Unit, note: String? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Soft, fontSize = 13.sp)
        features.forEachIndexed { index, feature ->
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("%02d".format(index + 1), color = Cyan, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(12.dp)); Text(feature, color = Color.White, fontSize = 13.sp)
            }
        }
        if (note != null) Text(note, color = Soft, fontSize = 11.sp)
        Button(onClick = onOpen, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) {
            Text("Tasarım alanını aç", fontWeight = FontWeight.Bold)
        }
    }
}

private data class PointN(val x: Float, val y: Float)
private data class DrawStroke(val points: List<PointN>, val color: Color, val width: Float)
private data class ShapeItem(val kind: String, val color: Color, val x: Float = .5f, val y: Float = .5f, val scale: Float = .42f)
private data class TextItem(val value: String, val color: Color, val x: Float = .12f, val y: Float = .2f)

@Composable
private fun DesignEditor(onBack: () -> Unit) {
    val context = LocalContext.current
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val shapes = remember { mutableStateListOf<ShapeItem>() }
    val texts = remember { mutableStateListOf<TextItem>() }
    var currentPoints by remember { mutableStateOf<List<PointN>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(Cyan) }
    var brushWidth by remember { mutableFloatStateOf(7f) }
    var showTextDialog by remember { mutableStateOf(false) }
    var textDraft by remember { mutableStateOf("") }
    var backgroundColor by remember { mutableStateOf(Color.White) }
    var importedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var status by remember { mutableStateOf("Hazır · Çevrimdışı") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    importedBitmap = BitmapFactory.decodeStream(stream)
                }
                status = if (importedBitmap != null) "Görsel eklendi" else "Görsel açılamadı"
            } catch (_: Exception) { status = "Görsel açılamadı" }
        }
    }
    val savePicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = renderArtwork(1080, 1350, backgroundColor, importedBitmap, strokes, shapes, texts)
                context.contentResolver.openOutputStream(uri)?.use { out: OutputStream -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
                bitmap.recycle()
                status = "PNG dışa aktarıldı"
            } catch (_: Exception) { status = "Dışa aktarma başarısız" }
        }
    }

    Column(Modifier.fillMaxSize().background(Ink).padding(10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Cyan, fontSize = 30.sp, modifier = Modifier.clickable { onBack() }.padding(end = 10.dp))
            Column(Modifier.weight(1f)) {
                Text("Tasarım Editörü", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(status, color = Soft, fontSize = 10.sp)
            }
            IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) else if (texts.isNotEmpty()) texts.removeAt(texts.lastIndex) else if (shapes.isNotEmpty()) shapes.removeAt(shapes.lastIndex) }) {
                Icon(Icons.Default.Undo, "Geri al", tint = Cyan)
            }
            IconButton(onClick = { savePicker.launch("GREYFALCON_Tasarim.png") }) {
                Icon(Icons.Default.Save, "PNG kaydet", tint = Cyan)
            }
        }

        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(7.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            ToolButton("Görsel", Icons.Default.Image) { imagePicker.launch("image/*") }
            ToolButton("Yazı", Icons.Default.TextFields) { showTextDialog = true }
            ToolButton("Şekil", Icons.Default.Palette) { shapes.add(ShapeItem("rect", selectedColor)); status = "Dikdörtgen eklendi" }
            ToolButton("Daire", Icons.Default.Palette) { shapes.add(ShapeItem("circle", selectedColor)); status = "Daire eklendi" }
        }

        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                    .background(backgroundColor, RoundedCornerShape(5.dp))
                    .border(1.dp, Color(0xFF3A4658), RoundedCornerShape(5.dp))
                    .pointerInput(selectedColor, brushWidth, backgroundColor) {
                        detectDragGestures(
                            onDragStart = { p -> currentPoints = listOf(PointN(p.x / size.width, p.y / size.height)) },
                            onDrag = { change, _ ->
                                currentPoints = currentPoints + PointN(change.position.x / size.width, change.position.y / size.height)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) strokes.add(DrawStroke(currentPoints, selectedColor, brushWidth))
                                currentPoints = emptyList()
                            }
                        )
                    }
            ) {
                importedBitmap?.let { bitmap ->
                    drawIntoCanvas { canvas ->
                        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG or NativePaint.FILTER_BITMAP_FLAG)
                        canvas.nativeCanvas.drawBitmap(bitmap, null, RectF(0f, 0f, size.width, size.height), paint)
                    }
                }
                shapes.forEach { shape ->
                    val w = size.width * shape.scale
                    val h = size.height * shape.scale
                    val left = size.width * shape.x - w / 2f
                    val top = size.height * shape.y - h / 2f
                    when (shape.kind) {
                        "circle" -> drawCircle(shape.color, radius = min(w, h) / 2f, center = Offset(size.width * shape.x, size.height * shape.y), style = Stroke(5f))
                        else -> drawRect(shape.color, topLeft = Offset(left, top), size = Size(w, h), style = Stroke(5f))
                    }
                }
                (strokes.toList() + listOfNotNull(if (currentPoints.isNotEmpty()) DrawStroke(currentPoints, selectedColor, brushWidth) else null)).forEach { stroke ->
                    stroke.points.zipWithNext().forEach { (a, b) ->
                        drawLine(stroke.color, Offset(a.x * size.width, a.y * size.height), Offset(b.x * size.width, b.y * size.height), stroke.width, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
                texts.forEach { item ->
                    drawIntoCanvas { canvas ->
                        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                            color = item.color.toArgbCompat(); textSize = size.width * .075f; typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
                        }
                        canvas.nativeCanvas.drawText(item.value, size.width * item.x, size.height * item.y, paint)
                    }
                }
            }
        }

        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Renk paleti", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("${brushWidth.toInt()} px", color = Cyan, fontSize = 11.sp)
            }
            val colors = listOf(Cyan, Violet, Color(0xFF101820), Color.White, AccentPink, Color(0xFFFFC857), Color(0xFF4CD69A), Color(0xFF3478F6), Color(0xFFEF6C35), Color(0xFF8D99AE))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                items(colors) { color ->
                    Box(Modifier.size(28.dp).background(color, CircleShape).border(if (selectedColor == color) 3.dp else 1.dp, if (selectedColor == color) Cyan else Soft, CircleShape).clickable { selectedColor = color })
                }
            }
            Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = 2f..24f, colors = SliderDefaults.colors(thumbColor = Cyan, activeTrackColor = Cyan))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedButton(onClick = { backgroundColor = if (backgroundColor == Color.White) Color(0xFF101820) else Color.White }, modifier = Modifier.weight(1f)) { Text("Arka plan", fontSize = 11.sp) }
                OutlinedButton(onClick = { strokes.clear(); shapes.clear(); texts.clear(); importedBitmap = null; status = "Tuval temizlendi" }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(4.dp)); Text("Temizle", fontSize = 11.sp) }
            }
        }
        Text("Tuval: 1080 × 1350 px · PNG kaydetme", color = Soft, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Tuvale yazı ekle") },
            text = { OutlinedTextField(value = textDraft, onValueChange = { textDraft = it }, label = { Text("Yazı") }, singleLine = false) },
            confirmButton = {
                TextButton(onClick = {
                    if (textDraft.isNotBlank()) texts.add(TextItem(textDraft.take(80), selectedColor))
                    textDraft = ""; showTextDialog = false; status = "Yazı eklendi"
                }) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showTextDialog = false }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun ToolButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        Modifier.width(64.dp).clickable(onClick = onClick).padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = Color.White, fontSize = 9.sp)
    }
}

private fun Color.toArgbCompat(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
)

private fun renderArtwork(
    width: Int,
    height: Int,
    background: Color,
    image: Bitmap?,
    strokes: List<DrawStroke>,
    shapes: List<ShapeItem>,
    texts: List<TextItem>
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(background.toArgbCompat())
    image?.let {
        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG or NativePaint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(it, null, RectF(0f, 0f, width.toFloat(), height.toFloat()), paint)
    }
    shapes.forEach { item ->
        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply { color = item.color.toArgbCompat(); style = NativePaint.Style.STROKE; strokeWidth = 7f }
        val w = width * item.scale; val h = height * item.scale
        val rect = RectF(width * item.x - w / 2, height * item.y - h / 2, width * item.x + w / 2, height * item.y + h / 2)
        if (item.kind == "circle") canvas.drawOval(rect, paint) else canvas.drawRect(rect, paint)
    }
    strokes.forEach { stroke ->
        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
            color = stroke.color.toArgbCompat(); style = NativePaint.Style.STROKE; strokeWidth = stroke.width * width / 360f
            strokeCap = NativePaint.Cap.ROUND; strokeJoin = NativePaint.Join.ROUND
        }
        val path = android.graphics.Path()
        stroke.points.firstOrNull()?.let { path.moveTo(it.x * width, it.y * height) }
        stroke.points.drop(1).forEach { path.lineTo(it.x * width, it.y * height) }
        canvas.drawPath(path, paint)
    }
    texts.forEach { item ->
        val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
            color = item.color.toArgbCompat(); textSize = width * .075f; typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        canvas.drawText(item.value, width * item.x, height * item.y, paint)
    }
    return bitmap
}
