package com.three.tech.expencetracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.CategorySpend
import com.three.tech.expencetracker.domain.model.DailySpend
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.color
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.localizedName
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun HealthScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp
) {
    val finColors = LocalFinTechColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = if (score <= 0) 0f else (score / 100f).coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "healthGauge"
    )
    val gaugeColor = when {
        score <= 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        score >= 75 -> finColors.positive
        score >= 50 -> finColors.warning
        else -> finColors.negative
    }
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(gaugeColor.copy(alpha = 0.65f), gaugeColor)
                ),
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = gaugeColor
            )
            Text(
                text = stringResource(R.string.label_iq),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SpendPulseLineChart(
    dailyTrend: List<DailySpend>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = finColors.positive

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "pulseAnim"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (dailyTrend.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.chart_no_7day_activity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return
        }

        val maxVal = dailyTrend.maxOf { maxOf(it.expense, it.income) }.coerceAtLeast(10.0)
        val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = if (dailyTrend.size > 1) w / (dailyTrend.size - 1) else w

            // Subtle horizontal grid lines
            for (i in 1..3) {
                val y = h * (i / 4f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            fun pointsFor(values: List<Double>): List<Offset> = values.mapIndexed { idx, v ->
                val x = idx * stepX
                val ratio = (v / maxVal).toFloat().coerceIn(0f, 1f) * animProgress
                val y = h - (ratio * (h * 0.85f)) - h * 0.05f
                Offset(x, y)
            }

            val expensePoints = pointsFor(dailyTrend.map { it.expense })
            val incomePoints = pointsFor(dailyTrend.map { it.income })

            // Income subtle stroke
            if (incomePoints.any { it.y < h * 0.94f }) {
                val incPath = buildSmoothPath(incomePoints)
                drawPath(
                    path = incPath,
                    color = secondary.copy(alpha = 0.65f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Expense area gradient + glowing stroke
            val expPath = buildSmoothPath(expensePoints)
            val areaPath = Path().apply {
                addPath(expPath)
                lineTo(expensePoints.last().x, h)
                lineTo(expensePoints.first().x, h)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.34f), Color.Transparent)
                )
            )
            drawPath(
                path = expPath,
                color = primary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            expensePoints.forEach { pt ->
                drawCircle(
                    color = primary,
                    radius = 4.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = 1.7.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dailyTrend.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = day.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (day.expense > 0) {
                        Text(
                            text = formatCompactMoney(day.expense, currencySymbol),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private fun buildSmoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    for (i in 0 until points.size - 1) {
        val p0 = points[i]
        val p1 = points[i + 1]
        val midX = (p0.x + p1.x) / 2f
        path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
    }
    return path
}

@Composable
fun InteractiveDonutChart(
    breakdown: List<CategorySpend>,
    totalExpense: Double,
    currencySymbol: String,
    selectedCategoryIndex: Int?,
    onSelectCategory: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val animSweep by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "donutSweep"
    )

    if (breakdown.isEmpty() || totalExpense <= 0.0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.chart_no_expense_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val topSlices = breakdown.take(6)
    val selected = selectedCategoryIndex?.let { topSlices.getOrNull(it) }
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(topSlices) {
                        detectTapGestures { offset ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = offset.x - center.x
                            val dy = offset.y - center.y
                            val dist = hypot(dx, dy)
                            val outerR = size.width / 2f
                            if (dist in (outerR * 0.45f)..outerR) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                angle = (angle + 90f + 360f) % 360f
                                var cursor = 0f
                                val sumPct = topSlices.sumOf { it.percentage.toDouble() }.toFloat().coerceAtLeast(1f)
                                topSlices.forEachIndexed { index, item ->
                                    val sliceDeg = (item.percentage / sumPct) * 360f
                                    if (angle in cursor..(cursor + sliceDeg)) {
                                        onSelectCategory(if (selectedCategoryIndex == index) null else index)
                                        return@detectTapGestures
                                    }
                                    cursor += sliceDeg
                                }
                            } else {
                                onSelectCategory(null)
                            }
                        }
                    }
            ) {
                val baseStroke = 26.dp.toPx()
                val inset = baseStroke / 2f + 8.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = baseStroke)
                )

                val sumPct = topSlices.sumOf { it.percentage.toDouble() }.toFloat().coerceAtLeast(1f)
                var startAngle = -90f
                topSlices.forEachIndexed { idx, slice ->
                    val sweep = (slice.percentage / sumPct) * 360f * animSweep
                    val gap = if (topSlices.size > 1) 3f else 0f
                    val isSelected = selectedCategoryIndex == idx
                    drawArc(
                        color = slice.category.color(),
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = (sweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) baseStroke + 7.dp.toPx() else baseStroke,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += sweep
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 28.dp)
            ) {
                Text(
                    text = selected?.category?.localizedName() ?: stringResource(R.string.chart_total_spend),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = formatCompactMoney(selected?.amount ?: totalExpense, currencySymbol),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = selected?.category?.color() ?: MaterialTheme.colorScheme.onSurface
                )
                if (selected != null) {
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.1f", selected.percentage)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Interactive Legend Grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topSlices.forEachIndexed { idx, item ->
                val isSelected = selectedCategoryIndex == idx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) item.category.color().copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .clickable {
                            onSelectCategory(if (isSelected) null else idx)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(item.category.color())
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = item.category.localizedName(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.1f", item.percentage)}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = formatCompactMoney(item.amount, currencySymbol),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
