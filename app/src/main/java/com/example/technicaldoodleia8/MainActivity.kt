package com.example.technicaldoodleia8
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.technicaldoodleia8.ui.theme.TechnicalDoodleIA8Theme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.Button
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent{
            TechnicalDoodleIA8Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DoodleScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoodleScreenPreview() {
    TechnicalDoodleIA8Theme {
        DoodleScreen()
    }
}
data class Stroke(val points: List<Offset>,
                  val color: Color,
                  val width: Float)

@Composable
fun ToolPanel(
    brushColor: Color,
    onColorChange: (Color) -> Unit,
    brushWidth: Float,
    onClear: () -> Unit,
    onFill: () -> Unit,
    onWidthChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(8.dp)) {
        ColorPicker(
            selectedColor = brushColor,
            onColorSelected = onColorChange
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("BRUSH SIZE ${brushWidth.roundToInt()}")

        }
        Slider(
                value = brushWidth,
        onValueChange = onWidthChange, modifier = Modifier.width(300
            .dp).height(10.dp),
        valueRange = 2f..40f
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            FillButton(onFill = onFill)
            ClearButton(onClear = onClear)}



    }
}
    @Composable
    fun DrawCanvas(
        strokes: SnapshotStateList<Stroke>,
        brushColor: Color,
        brushWidth: Float,
        canvasColor: Color,
        modifier: Modifier = Modifier
    ) {
        val strokes = strokes
        var currStroke by remember { mutableStateOf<Stroke?>(null) }
        Canvas(
            modifier = modifier.pointerInput(brushColor, brushWidth){
                detectDragGestures(
                    onDragStart = { offset ->
                        currStroke = Stroke(listOf(offset), brushColor, brushWidth)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currStroke =
                            currStroke?.let { it.copy(points = it.points + change.position) }
                    },
                    onDragEnd = {
                        currStroke?.let { strokes.add(it) }
                        currStroke = null
                    },
                    onDragCancel = {
                        currStroke?.let { strokes.add(it) }
                        currStroke = null
                    }
                )
            }
        ) {
            drawRect(color = canvasColor)
            val allStrokes = strokes + listOfNotNull(currStroke)
            allStrokes.forEach { stroke ->
                stroke.points.zipWithNext { start, end ->
                    drawLine(
                        color = stroke.color,
                        start = start,
                        end = end,
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

    }

    @Composable
    fun DoodleScreen(modifier: Modifier = Modifier) {
        var brushColor by remember { mutableStateOf(Color.Black) }
        var brushWidth by remember { mutableFloatStateOf(8f) }
        val strokes = remember { mutableStateListOf<Stroke>() }
        var canvasColor by remember { mutableStateOf(Color.White) }

        Column(modifier = modifier) {
            ToolPanel(
                brushColor = brushColor,
                onColorChange = { brushColor = it },
                brushWidth = brushWidth,
                onClear = {
                    strokes.clear()
                    canvasColor = Color.White
                },
                onFill = { canvasColor = brushColor },
                onWidthChange = { brushWidth = it }
            )
            DrawCanvas(
                strokes = strokes,
                brushColor = brushColor,
                brushWidth = brushWidth,
                canvasColor = canvasColor,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )

        }
    }
@Composable
fun ColorButton(color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(20.dp)
            .clip(RectangleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                shape = RectangleShape
            )
            .clickable { onClick() }
    )
}
    @Composable
    fun ColorPicker(selectedColor: Color, onColorSelected: (Color) -> Unit) {
        val colors = listOf(Color.Black, Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Magenta, Color.DarkGray, Color.Cyan)
        Row(modifier = Modifier.fillMaxWidth()) {
            colors.forEach { color ->
                ColorButton(
                    color = color,
                    isSelected = color == selectedColor,
                    onClick = { onColorSelected(color) }
                )
            }



        }
    }


@Composable
fun ClearButton(onClear: () -> Unit, modifier: Modifier = Modifier,
){
    Button(onClick = onClear, modifier = modifier.padding(4.dp),shape = RectangleShape

        ) {
        Text("Clear")
    }
}

@Composable
fun FillButton(onFill: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onFill,
        modifier = modifier.padding(4.dp),
        shape = RectangleShape
    ) {
        Text("Fill")
    }
}
