package com.saad.studymate.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DailyGoalProgressTest {
    private fun atDay(dayOffset: Int, hour: Int = 9): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, dayOffset)
        set(Calendar.HOUR_OF_DAY, hour)
    }.timeInMillis

    @Test
    fun emptyDayDoesNotCountAsCompleted() {
        val summary = DailyGoalProgress.summaryFor(emptyList(), atDay(0))
        assertEquals(0, summary.plannedCount)
        assertFalse(summary.isCompleted)
    }

    @Test
    fun dayCompletesOnlyWhenEveryPlannedTaskIsCheckedByDayEnd() {
        val today = atDay(0)
        val tasks = listOf(
            TaskEntity(title = "Physics", subjectId = null, dueAtMillis = today, isCompleted = true, completedAtMillis = atDay(0, 18)),
            TaskEntity(title = "Math", subjectId = null, dueAtMillis = today + 1_000, isCompleted = false)
        )
        val summary = DailyGoalProgress.summaryFor(tasks, today)
        assertEquals(2, summary.plannedCount)
        assertEquals(1, summary.completedCount)
        assertEquals(1, summary.pendingCount)
        assertFalse(summary.isCompleted)
    }

    @Test
    fun finishingTomorrowTaskEarlyCountsForItsPlannedDay() {
        val tomorrow = atDay(1)
        val tasks = listOf(
            TaskEntity(title = "Chemistry", subjectId = null, dueAtMillis = tomorrow, isCompleted = true, completedAtMillis = atDay(0, 16))
        )
        assertTrue(DailyGoalProgress.summaryFor(tasks, tomorrow).isCompleted)
    }

    @Test
    fun finishingYesterdayTaskLateDoesNotRepairYesterday() {
        val yesterday = atDay(-1)
        val task = TaskEntity(
            title = "English",
            subjectId = null,
            dueAtMillis = yesterday,
            isCompleted = true,
            completedAtMillis = atDay(0, 10)
        )
        assertFalse(DailyGoalProgress.summaryFor(listOf(task), yesterday).isCompleted)
    }

    @Test
    fun currentStreakCountsConsecutiveCompletedPlanDays() {
        val now = atDay(0, 15)
        val tasks = listOf(-2, -1, 0).map { offset ->
            val day = atDay(offset)
            TaskEntity(
                title = "Task $offset",
                subjectId = null,
                dueAtMillis = day,
                isCompleted = true,
                completedAtMillis = atDay(offset, 18)
            )
        }
        assertEquals(3, DailyGoalProgress.currentStreak(tasks, now))
    }
}
