package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

@Composable
fun OrganicLeafDecoration(
    modifier: Modifier = Modifier,
    leafColor: Color = Color(0xFF3B6B4F).copy(alpha = 0.08f),
    accentColor: Color = Color(0xFF88B097).copy(alpha = 0.05f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Top-right corner plant foliage
        withTransform({
            translate(left = width * 0.75f, top = -height * 0.05f)
            scale(1.2f, 1.2f)
        }) {
            // Leaf 1
            val path1 = Path().apply {
                moveTo(0f, 0f)
                cubicTo(
                    width * 0.15f, height * 0.05f,
                    width * 0.25f, height * 0.2f,
                    width * 0.15f, height * 0.35f
                )
                cubicTo(
                    width * -0.05f, height * 0.25f,
                    width * -0.15f, height * 0.1f,
                    0f, 0f
                )
                close()
            }
            drawPath(
                path = path1,
                brush = Brush.radialGradient(
                    colors = listOf(leafColor.copy(alpha = 0.15f), Color.Transparent),
                    radius = width * 0.4f
                )
            )
            // Midrib
            val branch1 = Path().apply {
                moveTo(0f, 0f)
                cubicTo(
                    width * 0.05f, height * 0.1f,
                    width * 0.1f, height * 0.2f,
                    width * 0.15f, height * 0.35f
                )
            }
            drawPath(branch1, color = leafColor.copy(alpha = 0.25f), style = Stroke(width = 3f))

            // Sub-veins
            for (i in 1..4) {
                val ratio = i / 5f
                val stemX = width * 0.05f * ratio
                val stemY = height * 0.1f * ratio + (i * 15)
                val vein = Path().apply {
                    moveTo(stemX, stemY)
                    quadraticBezierTo(
                        stemX + width * 0.08f, stemY - height * 0.02f,
                        stemX + width * 0.12f, stemY + height * 0.01f
                    )
                }
                drawPath(vein, color = leafColor.copy(alpha = 0.15f), style = Stroke(width = 1.5f))
            }
        }

        // Bottom-left corner plant foliage
        withTransform({
            translate(left = -width * 0.1f, top = height * 0.75f)
            scale(1.4f, 1.4f)
        }) {
            val path2 = Path().apply {
                moveTo(0f, height * 0.25f)
                cubicTo(
                    width * 0.1f, height * 0.15f,
                    width * 0.25f, height * 0.05f,
                    width * 0.3f, height * 0.2f
                )
                cubicTo(
                    width * 0.15f, height * 0.32f,
                    width * 0.05f, height * 0.35f,
                    0f, height * 0.25f
                )
                close()
            }
            drawPath(
                path = path2,
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.15f), Color.Transparent),
                    radius = width * 0.4f
                )
            )

            // Leaf 3 - beautifully overlapping
            val path3 = Path().apply {
                moveTo(0f, height * 0.1f)
                cubicTo(
                    width * 0.15f, height * -0.02f,
                    width * 0.3f, height * 0.08f,
                    width * 0.2f, height * 0.25f
                )
                cubicTo(
                    width * 0.08f, height * 0.18f,
                    width * 0.02f, height * 0.15f,
                    0f, height * 0.1f
                )
                close()
            }
            drawPath(
                path = path3,
                brush = Brush.radialGradient(
                    colors = listOf(leafColor.copy(alpha = 0.1f), Color.Transparent),
                    radius = width * 0.3f
                )
            )
        }
    }
}

@Composable
fun TopBotanicalBanner(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Background organic deep-green card-header wave shape
        val bgPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(width, 0f)
            lineTo(width, height * 0.7f)
            cubicTo(
                width * 0.75f, height * 1.05f,
                width * 0.25f, height * 0.55f,
                0f, height * 0.85f
            )
            close()
        }
        
        drawPath(
            path = bgPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF22422F), // Lush dark jungle
                    Color(0xFF3B6B4F)  // Vibrant forest
                )
            )
        )

        // Draw delicate leaf highlights inside the banner
        withTransform({
            translate(left = width * 0.65f, top = -height * 0.1f)
            scale(0.8f, 0.8f)
        }) {
            val leafPath = Path().apply {
                moveTo(0f, 0f)
                cubicTo(
                    width * 0.2f, height * 0.2f,
                    width * 0.3f, height * 0.6f,
                    width * 0.1f, height * 0.8f
                )
                cubicTo(
                    width * -0.1f, height * 0.5f,
                    width * -0.2f, height * 0.2f,
                    0f, 0f
                )
                close()
            }
            drawPath(
                path = leafPath,
                color = Color.White.copy(alpha = 0.07f)
            )
        }
    }
}
