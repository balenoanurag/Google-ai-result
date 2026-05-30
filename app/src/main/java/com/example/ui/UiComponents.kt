package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuarterlyFinancial
import com.example.data.ShareholdingCategory
import com.example.ui.theme.AmberYellow
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.TealAccent
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-fidelity Custom Canvas Shareholding Donut Chart (Promoter, FII, DII, Public)
 */
@Composable
fun ShareholdingDonutChart(
    categories: List<ShareholdingCategory>,
    modifier: Modifier = Modifier
) {
    val total = categories.sumOf { it.current }.coerceAtLeast(0.1)
    
    // Custom colors for shareholding parts
    val categoryColors = listOf(
        MintGreen,       // Promoter
        TealAccent,      // FII
        AmberYellow,     // DII
        Color(0xFF6B7280) // Public (Gray)
    )

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(categories) {
        animationTriggered = true
    }

    val animatedFraction by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(1200)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                val strokeWidth = 32.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2

                categories.forEachIndexed { index, category ->
                    val sweepAngle = ((category.current / total) * 360f).toFloat() * animatedFraction
                    val color = categoryColors.getOrElse(index) { Color.Gray }
                    
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = Offset(
                            x = (size.width - radius * 2) / 2,
                            y = (size.height - radius * 2) / 2
                        ),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = strokeWidth)
                    )
                    startAngle += sweepAngle
                }
            }
            
            // Central statistic
            val promoterPercent = categories.firstOrNull { it.category == "Promoter" }?.current ?: 0.0
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${String.format("%.1f", promoterPercent)}%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = com.example.ui.theme.MonospaceFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Promoters",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Legend details list
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEachIndexed { index, category ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(categoryColors.getOrElse(index) { Color.Gray }, RoundedCornerShape(2.dp))
                    )
                    Column {
                        Text(
                            text = category.category,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${String.format("%.2f", category.current)}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = com.example.ui.theme.MonospaceFamily),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Revenue & Margin mini trends bar chart
 */
@Composable
fun QuarterlyRevenueBarChart(
    financials: List<QuarterlyFinancial>,
    modifier: Modifier = Modifier
) {
    if (financials.isEmpty()) return
    
    // Select last 6 quarters in chronological order (left-to-right)
    val sortedDetails = financials.take(6).reversed()
    val maxRevenue = sortedDetails.maxOf { it.revenue }.coerceAtLeast(1.0)
    
    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(financials) {
        animationTriggered = true
    }
    
    val growthFraction by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(1000)
    )

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val bottomPadding = 32.dp.toPx()
            val leftPadding = 48.dp.toPx()
            val rightPadding = 16.dp.toPx()
            val graphHeight = canvasHeight - bottomPadding

            val columnCount = sortedDetails.size
            val spacing = (canvasWidth - leftPadding - rightPadding) / columnCount
            val barWidth = spacing * 0.4f

            // Draw background guidelines
            val lineCount = 3
            for (i in 0..lineCount) {
                val y = graphHeight - (graphHeight * (i.toFloat() / lineCount))
                drawLine(
                    color = Color.Gray.copy(alpha = 0.2f),
                    start = Offset(leftPadding, y),
                    end = Offset(canvasWidth - rightPadding, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            sortedDetails.forEachIndexed { index, item ->
                val x = leftPadding + index * spacing + spacing / 2
                val itemHeight = ((item.revenue / maxRevenue) * graphHeight).toFloat() * growthFraction
                val barTop = graphHeight - itemHeight

                // Draw Bar
                drawRect(
                    color = TealAccent,
                    topLeft = Offset(x - barWidth / 2, barTop),
                    size = Size(barWidth, itemHeight)
                )

                // Margin circle line indicator on top of bar
                val marginY = graphHeight - ((item.netMargin / 100f) * graphHeight).toFloat()
                drawCircle(
                    color = AmberYellow,
                    radius = 4.dp.toPx(),
                    center = Offset(x, marginY)
                )

                // Draw labels using direct native drawings
                drawContext.canvas.nativeCanvas.apply {
                    // Quarter label
                    drawText(
                        item.quarter,
                        x,
                        canvasHeight - 8.sp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 10.sp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                    )
                    // Revenue label inside/on top of bar
                    drawText(
                        "${(item.revenue / 1000).toInt()}k",
                        x,
                        barTop - 6.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 9.sp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                    )
                }
            }
        }

        // Legend row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(10.dp).background(TealAccent))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Revenue (₹ Cr)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(24.dp))
            Box(modifier = Modifier.size(10.dp).background(AmberYellow, RoundedCornerShape(5.dp)))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Net Margin (%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

/**
 * Concentric high-performance Composite Stock Scoring RADAR CHART Canvas Composable.
 * Points represent 8 critical criteria dimensions.
 */
@Composable
fun CompositeRadarChart(
    titles: List<String>,
    scores: List<Int>, // list of 8 scores corresponding to headers
    modifier: Modifier = Modifier
) {
    if (scores.size != 8 || titles.size != 8) return

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(scores) {
        animationTriggered = true
    }

    val animatedFraction by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(1200)
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = (size.minDimension / 2) * 0.72f

        val angleStep = (2 * Math.PI / 8) // 8 axes

        // 1. Draw web concentric background guidelines
        val levelCount = 4
        for (level in 1..levelCount) {
            val radius = maxRadius * (level.toFloat() / levelCount)
            val path = Path()
            for (i in 0..8) {
                val currentAngle = (i * angleStep) - Math.PI / 2
                val px = (centerX + radius * cos(currentAngle)).toFloat()
                val py = (centerY + radius * sin(currentAngle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path = path,
                color = Color.Gray.copy(alpha = 0.15f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // 2. Draw 8 axes lines
        for (i in 0 until 8) {
            val angle = (i * angleStep) - Math.PI / 2
            val endX = (centerX + maxRadius * cos(angle)).toFloat()
            val endY = (centerY + maxRadius * sin(angle)).toFloat()
            drawLine(
                color = Color.Gray.copy(alpha = 0.2f),
                start = Offset(centerX, centerY),
                end = Offset(endX, endY),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 3. Draw scores filled polygon path
        val scorePath = Path()
        val scorePoints = mutableListOf<Offset>()
        for (i in 0 until 8) {
            val angle = (i * angleStep) - Math.PI / 2
            val scorePercent = (scores[i] / 100f) * animatedFraction
            val radius = maxRadius * scorePercent
            val px = (centerX + radius * cos(angle)).toFloat()
            val py = (centerY + radius * sin(angle)).toFloat()
            val offset = Offset(px, py)
            scorePoints.add(offset)
            if (i == 0) scorePath.moveTo(px, py) else scorePath.lineTo(px, py)
        }
        scorePath.close()

        // Draw dynamic chart area
        drawPath(
            path = scorePath,
            color = TealAccent.copy(alpha = 0.18f)
        )
        drawPath(
            path = scorePath,
            color = TealAccent,
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw dots at points
        scorePoints.forEach { point ->
            drawCircle(
                color = AmberYellow,
                radius = 3.dp.toPx(),
                center = point
            )
        }

        // 4. Axis Labels text
        for (i in 0 until 8) {
            val angle = (i * angleStep) - Math.PI / 2
            // Extend label slightly past radius
            val labelX = (centerX + (maxRadius + 14.dp.toPx()) * cos(angle)).toFloat()
            val labelY = (centerY + (maxRadius + 10.dp.toPx()) * sin(angle)).toFloat()

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    titles[i],
                    labelX,
                    labelY,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.GRAY
                        textSize = 8.sp.toPx()
                        textAlign = when {
                            cos(angle) > 0.1 -> android.graphics.Paint.Align.LEFT
                            cos(angle) < -0.1 -> android.graphics.Paint.Align.RIGHT
                            else -> android.graphics.Paint.Align.CENTER
                        }
                    }
                )
            }
        }
    }
}
