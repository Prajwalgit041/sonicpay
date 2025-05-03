package com.example.sonicpayupi.scribble


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import android.widget.Toast

@Composable
fun ScribblePadScreen() {
    val context = LocalContext.current
    val density = LocalDensity.current
    val canvasSizePx = with(density) { 280.dp.toPx().toInt() }
    val pathState = remember { mutableStateListOf<List<Offset>>() }
    val currentPath = remember { mutableStateListOf<Offset>() }
    val interpreter = remember { mutableStateOf<Interpreter?>(null) }
    val imgSize = 28
    val pinState = remember { mutableStateListOf<Int>() }
    var resultText by remember { mutableStateOf("Draw a digit") }

    // Load model
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            interpreter.value = loadModel(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Enter PIN by drawing digits", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .border(2.dp, Black)
                        .background(White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pinState.getOrNull(index)?.toString() ?: "",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(280.dp)
                .border(2.dp, Black)
                .background(androidx.compose.ui.graphics.Color(0xFFEFEFEF))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            currentPath.clear()
                            currentPath.add(it)
                        },
                        onDrag = { change, _ ->
                            currentPath.add(change.position)
                        },
                        onDragEnd = {
                            pathState.add(currentPath.toList())
                            currentPath.clear()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                pathState.forEach { path ->
                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            if (path.isNotEmpty()) moveTo(path[0].x, path[0].y)
                            for (point in path.drop(1)) lineTo(point.x, point.y)
                        },
                        color = Black,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 16f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = resultText, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                pathState.clear()
                resultText = "Draw digit ${pinState.size + 1}"
            }) {
                Text("Clear")
            }

            Button(onClick = {
                interpreter.value?.let { model ->
                    if (pinState.size < 4) {
                        val drawnBitmap = createBitmapFromPaths(pathState, canvasSizePx, canvasSizePx)
                        val scaled = Bitmap.createScaledBitmap(drawnBitmap, imgSize, imgSize, false)
                        val input = preprocessBitmap(scaled)
                        val prediction = predictDigit(model, input)
                        pinState.add(prediction)
                        pathState.clear()
                        resultText = if (pinState.size == 4) {
                            Toast.makeText(context, "PIN entered: ${pinState.joinToString("")}", Toast.LENGTH_SHORT).show()
                            "PIN Complete!"
                        } else {
                            "Draw digit ${pinState.size + 1}"
                        }
                    }
                }
            }) {
                Text("Enter Digit")
            }

            Button(onClick = {
                if (pinState.isNotEmpty()) {
                    pinState.removeLast()
                    resultText = "Draw digit ${pinState.size + 1}"
                }
            }) {
                Text("Backspace")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            pathState.clear()
            pinState.clear()
            resultText = "Draw a digit"
        }) {
            Text("Reset PIN")
        }
    }
}

private fun preprocessBitmap(bitmap: Bitmap): ByteBuffer {
    val IMG_SIZE = 28
    val inputBuffer = ByteBuffer.allocateDirect(1 * IMG_SIZE * IMG_SIZE * 4)
    inputBuffer.order(ByteOrder.nativeOrder())

    for (y in 0 until IMG_SIZE) {
        for (x in 0 until IMG_SIZE) {
            val pixel = bitmap.getPixel(x, y)
            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            val gray = (r + g + b) / 3f / 255f
            val invertedGray = 1f - gray
            inputBuffer.putFloat(invertedGray)
        }
    }
    return inputBuffer
}

private fun predictDigit(interpreter: Interpreter, inputBuffer: ByteBuffer): Int {
    val output = Array(1) { FloatArray(10) }
    interpreter.run(inputBuffer, output)
    return output[0].indices.maxByOrNull { output[0][it] } ?: 0
}

private fun createBitmapFromPaths(paths: List<List<Offset>>, width: Int, height: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(Color.WHITE)
    val paint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 40f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = false
    }
    for (path in paths) {
        val androidPath = Path().apply {
            if (path.isNotEmpty()) moveTo(path[0].x, path[0].y)
            for (point in path.drop(1)) lineTo(point.x, point.y)
        }
        canvas.drawPath(androidPath, paint)
    }
    return bitmap
}

private fun loadModel(context: Context): Interpreter? {
    return try {
        val fileDescriptor = context.assets.openFd("digit_mnist.tflite")
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val mappedByteBuffer: MappedByteBuffer = fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
        Interpreter(mappedByteBuffer)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
