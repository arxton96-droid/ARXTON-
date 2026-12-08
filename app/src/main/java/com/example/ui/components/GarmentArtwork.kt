package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.ArxtonThemeTokens
import kotlin.math.min

@Composable
fun GarmentVisualFrame(
    shape: String,
    editionSize: Int?,
    imageUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    soldOut: Boolean = false,
) {
    val tokens = ArxtonThemeTokens.colors
    val isLimited = editionSize != null
    val bgColor = if (isLimited) tokens.ltdBg else tokens.stone
    val fgColor = if (isLimited) tokens.ltdInk else MaterialTheme.colorScheme.onBackground

    Box(
        modifier = modifier
            .aspectRatio(4f / 5f)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        if (!imageUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(imageUri),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize(0.58f)
                    .aspectRatio(120f / 130f),
            ) {
                drawGarmentShape(shape = shape, color = fgColor, accentStroke = tokens.mid.copy(alpha = 0.25f))
            }
        }

        if (isLimited) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .border(BorderStroke(1.dp, tokens.gold))
                    .background(tokens.ltdBg.copy(alpha = 0.86f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "EDITION OF $editionSize",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (soldOut) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
                    .border(BorderStroke(1.dp, tokens.line))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "SOLD OUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

private fun DrawScope.drawGarmentShape(
    shape: String,
    color: Color,
    accentStroke: Color,
) {
    val scale = min(size.width / 120f, size.height / 130f)
    val ox = (size.width - 120f * scale) / 2f
    val oy = (size.height - 130f * scale) / 2f
    fun sx(x: Float) = ox + x * scale
    fun sy(y: Float) = oy + y * scale

    when (shape) {
        "shirt" -> {
            val path = Path().apply {
                moveTo(sx(30f), sy(20f))
                lineTo(sx(50f), sy(12f))
                cubicTo(sx(53f), sy(20f), sx(67f), sy(20f), sx(70f), sy(12f))
                lineTo(sx(90f), sy(20f))
                lineTo(sx(104f), sy(42f))
                lineTo(sx(88f), sy(50f))
                lineTo(sx(82f), sy(42f))
                lineTo(sx(82f), sy(94f))
                lineTo(sx(38f), sy(94f))
                lineTo(sx(38f), sy(42f))
                lineTo(sx(32f), sy(50f))
                lineTo(sx(16f), sy(42f))
                close()
            }
            drawPath(path, color = color)
        }

        "coat" -> {
            val path = Path().apply {
                moveTo(sx(28f), sy(18f))
                lineTo(sx(50f), sy(10f))
                lineTo(sx(60f), sy(24f))
                lineTo(sx(70f), sy(10f))
                lineTo(sx(92f), sy(18f))
                lineTo(sx(106f), sy(48f))
                lineTo(sx(94f), sy(54f))
                lineTo(sx(94f), sy(116f))
                lineTo(sx(26f), sy(116f))
                lineTo(sx(26f), sy(54f))
                lineTo(sx(14f), sy(48f))
                close()
            }
            drawPath(path, color = color)
            drawLine(
                color = accentStroke,
                start = Offset(sx(60f), sy(24f)),
                end = Offset(sx(60f), sy(116f)),
                strokeWidth = 2f * scale,
            )
        }

        "pants" -> {
            val path = Path().apply {
                moveTo(sx(34f), sy(12f))
                lineTo(sx(86f), sy(12f))
                lineTo(sx(92f), sy(118f))
                lineTo(sx(68f), sy(118f))
                lineTo(sx(60f), sy(46f))
                lineTo(sx(52f), sy(118f))
                lineTo(sx(28f), sy(118f))
                close()
            }
            drawPath(path, color = color)
        }

        "dress" -> {
            val path = Path().apply {
                moveTo(sx(46f), sy(10f))
                lineTo(sx(74f), sy(10f))
                lineTo(sx(78f), sy(40f))
                lineTo(sx(70f), sy(48f))
                lineTo(sx(86f), sy(118f))
                lineTo(sx(34f), sy(118f))
                lineTo(sx(50f), sy(48f))
                lineTo(sx(42f), sy(40f))
                close()
            }
            drawPath(path, color = color)
        }

        "vase" -> {
            val path = Path().apply {
                moveTo(sx(50f), sy(12f))
                lineTo(sx(70f), sy(12f))
                lineTo(sx(68f), sy(36f))
                cubicTo(sx(84f), sy(44f), sx(92f), sy(60f), sx(92f), sy(78f))
                cubicTo(sx(92f), sy(100f), sx(78f), sy(116f), sx(60f), sy(116f))
                cubicTo(sx(42f), sy(116f), sx(28f), sy(100f), sx(28f), sy(78f))
                cubicTo(sx(28f), sy(60f), sx(36f), sy(44f), sx(52f), sy(36f))
                close()
            }
            drawPath(path, color = color)
        }

        "lamp" -> {
            val shade = Path().apply {
                moveTo(sx(38f), sy(14f))
                lineTo(sx(82f), sy(14f))
                lineTo(sx(94f), sy(52f))
                lineTo(sx(26f), sy(52f))
                close()
            }
            drawPath(shade, color = color)
            drawRect(
                color = color,
                topLeft = Offset(sx(57f), sy(52f)),
                size = Size(6f * scale, 52f * scale),
            )
            drawRect(
                color = color,
                topLeft = Offset(sx(36f), sy(106f)),
                size = Size(48f * scale, 8f * scale),
            )
        }

        "cushion" -> {
            val path = Path().apply {
                moveTo(sx(22f), sy(28f))
                quadraticTo(sx(60f), sy(20f), sx(98f), sy(28f))
                quadraticTo(sx(94f), sy(60f), sx(98f), sy(92f))
                quadraticTo(sx(60f), sy(100f), sx(22f), sy(92f))
                quadraticTo(sx(26f), sy(60f), sx(22f), sy(28f))
                close()
            }
            drawPath(path, color = color)
        }

        "candle" -> {
            drawRect(
                color = color,
                topLeft = Offset(sx(50f), sy(50f)),
                size = Size(20f * scale, 62f * scale),
            )
            val flame = Path().apply {
                moveTo(sx(60f), sy(14f))
                quadraticTo(sx(70f), sy(28f), sx(60f), sy(42f))
                quadraticTo(sx(50f), sy(28f), sx(60f), sy(14f))
                close()
            }
            drawPath(flame, color = color)
            drawRect(
                color = color,
                topLeft = Offset(sx(38f), sy(112f)),
                size = Size(44f * scale, 6f * scale),
            )
        }

        "mirror" -> {
            val outer = Path().apply {
                fillType = PathFillType.EvenOdd
                addOval(Rect(sx(12f), sy(12f), sx(108f), sy(108f)))
                addOval(Rect(sx(22f), sy(22f), sx(98f), sy(98f)))
            }
            drawPath(outer, color = color)
            drawCircle(
                color = accentStroke,
                radius = 38f * scale,
                center = Offset(sx(60f), sy(60f)),
                style = Stroke(width = 1.5f * scale),
            )
        }

        "bowl" -> {
            val path = Path().apply {
                moveTo(sx(16f), sy(54f))
                lineTo(sx(104f), sy(54f))
                cubicTo(sx(104f), sy(84f), sx(84f), sy(104f), sx(60f), sy(104f))
                cubicTo(sx(36f), sy(104f), sx(16f), sy(84f), sx(16f), sy(54f))
                close()
            }
            drawPath(path, color = color)
        }

        else -> {
            val path = Path().apply {
                moveTo(sx(30f), sy(20f))
                lineTo(sx(50f), sy(12f))
                cubicTo(sx(53f), sy(20f), sx(67f), sy(20f), sx(70f), sy(12f))
                lineTo(sx(90f), sy(20f))
                lineTo(sx(104f), sy(42f))
                lineTo(sx(88f), sy(50f))
                lineTo(sx(82f), sy(42f))
                lineTo(sx(82f), sy(94f))
                lineTo(sx(38f), sy(94f))
                lineTo(sx(38f), sy(42f))
                lineTo(sx(32f), sy(50f))
                lineTo(sx(16f), sy(42f))
                close()
            }
            drawPath(path, color = color)
        }
    }
}
