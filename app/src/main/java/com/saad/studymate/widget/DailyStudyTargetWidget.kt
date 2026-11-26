package com.saad.studymate.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.saad.studymate.MainActivity
import com.saad.studymate.data.DailyGoalDay
import com.saad.studymate.data.DailyGoalProgress
import com.saad.studymate.data.StudyMateDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val WidgetGreen = Color(0xFF39D98A)
private val WidgetMint = Color(0xFF6EE7C8)
private val WidgetMuted = Color(0xFF9EACBC)
private val WidgetDim = Color(0xFF536171)
private val WidgetSurface = Color(0xFF151C27)

class DailyStudyTargetWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val database = StudyMateDatabase.get(context)
            val now = System.currentTimeMillis()
            val today = DailyGoalProgress.startOfDay(now)
            val historyStart = DailyGoalProgress.addDays(today, -370)
            val rangeEnd = DailyGoalProgress.addDays(today, 8)
            val tasks = database.taskDao().getDueBetween(historyStart, rangeEnd)
            val week = DailyGoalProgress.currentWeek(tasks, now)
            val todaySummary = DailyGoalProgress.summaryFor(tasks, now)
            val tomorrowSummary = DailyGoalProgress.summaryFor(
                tasks,
                DailyGoalProgress.addDays(today, 1)
            )
            WidgetSnapshot(
                streak = DailyGoalProgress.currentStreak(tasks, now),
                today = todaySummary,
                week = week,
                tomorrowPlanned = tomorrowSummary.plannedCount,
                todayStart = today
            )
        }
        val openAppIntent = Intent(context, MainActivity::class.java)
        provideContent { StreakWidgetContent(snapshot, openAppIntent) }
    }

    companion object {
        suspend fun refresh(context: Context) {
            DailyStudyTargetWidget().updateAll(context.applicationContext)
        }
    }
}

class DailyStudyTargetWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyStudyTargetWidget()
}

private data class WidgetSnapshot(
    val streak: Int,
    val today: DailyGoalDay,
    val week: List<DailyGoalDay>,
    val tomorrowPlanned: Int,
    val todayStart: Long
)

@androidx.compose.runtime.Composable
private fun StreakWidgetContent(snapshot: WidgetSnapshot, openAppIntent: Intent) {
    val allDone = snapshot.today.isCompleted
    val doneBlocks = if (snapshot.today.plannedCount == 0) 0 else
        ((snapshot.today.completedCount.toFloat() / snapshot.today.plannedCount) * 14).toInt().coerceIn(0, 14)
    val progressBlocks = if (snapshot.today.plannedCount == 0) "Plan your day in StudyMate" else
        "▰".repeat(doneBlocks) + "▱".repeat(14 - doneBlocks)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(WidgetSurface))
            .clickable(actionStartActivity(openAppIntent))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Vertical.Top,
        horizontalAlignment = Alignment.Horizontal.Start
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(text = "🔥", style = TextStyle(fontSize = 25.sp))
            Column(modifier = GlanceModifier.padding(start = 9.dp)) {
                Text(
                    text = "STREAK",
                    style = TextStyle(color = ColorProvider(WidgetMuted), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                )
                Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = snapshot.streak.toString(),
                        style = TextStyle(color = ColorProvider(Color.White), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (snapshot.streak == 1) " DAY" else " DAYS",
                        style = TextStyle(color = ColorProvider(Color(0xFFE1E8F0)), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = if (allDone) "✓ DONE" else "DAILY GOAL",
                style = TextStyle(color = ColorProvider(if (allDone) WidgetGreen else WidgetMuted), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
            val labels = listOf("M", "T", "W", "T", "F", "S", "S")
            snapshot.week.forEachIndexed { index, day ->
                val isToday = day.startMillis == snapshot.todayStart
                val isFuture = day.startMillis > snapshot.todayStart
                val mark = when {
                    day.isCompleted -> "✓"
                    isToday -> "○"
                    isFuture && day.plannedCount == 0 -> "·"
                    day.plannedCount > 0 -> "•"
                    else -> "·"
                }
                val markColor = when {
                    day.isCompleted -> WidgetGreen
                    isToday -> WidgetMint
                    isFuture || day.plannedCount == 0 -> WidgetDim
                    else -> WidgetMuted
                }
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                ) {
                    Text(text = labels[index], style = TextStyle(color = ColorProvider(WidgetMuted), fontSize = 9.sp))
                    Text(text = mark, style = TextStyle(color = ColorProvider(markColor), fontSize = 18.sp, fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(GlanceModifier.height(6.dp))
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
            Text(
                text = when {
                    snapshot.today.plannedCount == 0 -> "TODAY'S PLAN"
                    allDone -> "ALL TARGETS COMPLETE"
                    else -> "TODAY'S TARGETS"
                },
                style = TextStyle(color = ColorProvider(WidgetMuted), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = if (snapshot.today.plannedCount == 0) "—" else "${snapshot.today.completedCount}/${snapshot.today.plannedCount}",
                style = TextStyle(color = ColorProvider(if (allDone) WidgetGreen else Color.White), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
        }
        Spacer(GlanceModifier.height(3.dp))
        Text(
            text = progressBlocks,
            style = TextStyle(color = ColorProvider(WidgetGreen), fontSize = if (snapshot.today.plannedCount == 0) 11.sp else 14.sp, fontWeight = FontWeight.Bold)
        )
        if (snapshot.tomorrowPlanned > 0) {
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = "Tomorrow · ${snapshot.tomorrowPlanned} planned",
                style = TextStyle(color = ColorProvider(WidgetMuted), fontSize = 9.sp)
            )
        }
    }
}
