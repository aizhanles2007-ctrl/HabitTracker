package com.example.habittracker

import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.ui.NEW_HABIT_ID
import com.example.habittracker.ui.edit.EditHabitViewModel
import com.example.habittracker.ui.edit.EditResult
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.HabitTemplate
import com.example.habittracker.domain.HabitUnit
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditHabitViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dao = FakeHabitDao()

    private val reminders = mutableMapOf<Long, LocalTime?>()

    private fun viewModel(id: Long) = EditHabitViewModel(
        habitId = id,
        repository = HabitRepository(dao, Dispatchers.Unconfined),
        onReminderChange = { habitId, time -> reminders[habitId] = time },
        now = { LocalDate.of(2027, 3, 1) }
    )

    @Test
    fun `blank name shows error and is not saved`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.onNameChange("   ")
        viewModel.save()
        assertTrue(viewModel.uiState.value.showNameError)
        assertTrue(dao.habits.value.isEmpty())
    }

    @Test
    fun `new habit is trimmed and saved`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.onNameChange(" Reading ")
        viewModel.save()
        assertEquals(EditResult.SAVED, viewModel.uiState.value.result)
        val saved = dao.habits.value.single()
        assertEquals("Reading" to "2027-03-01", saved.name to saved.createdDate)
    }

    @Test
    fun `editing keeps id and created date`() {
        dao.habits.value = listOf(HabitEntity(7, "Old", "", "2027-01-01"))
        val viewModel = viewModel(7)
        viewModel.onNameChange("New")
        viewModel.save()
        assertEquals(HabitEntity(7, "New", "", "2027-01-01"), dao.habits.value.single())
    }

    @Test
    fun `color and icon are saved`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.onNameChange("Running")
        viewModel.onColorChange(HabitColor.CORAL)
        viewModel.onIconChange(HabitIcon.RUN)
        viewModel.save()
        val saved = dao.habits.value.single()
        assertEquals(HabitColor.CORAL to HabitIcon.RUN, saved.color to saved.icon)
    }

    @Test
    fun `new habit gets a color that is not used yet`() {
        dao.habits.value = listOf(HabitEntity(1, "Reading", "", "2027-01-01", HabitColor.BLUE))
        assertEquals(HabitColor.ROSE, viewModel(NEW_HABIT_ID).uiState.value.color)
    }

    @Test
    fun `editing a missing habit closes the screen`() {
        assertEquals(EditResult.DELETED, viewModel(99).uiState.value.result)
    }

    @Test
    fun `delete removes habit`() {
        dao.habits.value = listOf(HabitEntity(7, "Old", "", "2027-01-01"))
        val viewModel = viewModel(7)
        viewModel.delete()
        assertEquals(EditResult.DELETED, viewModel.uiState.value.result)
        assertTrue(dao.habits.value.isEmpty())
    }

    @Test
    fun `template fills the form and goal is saved`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.applyTemplate(HabitTemplate.WATER, "Water")
        viewModel.save()
        val saved = dao.habits.value.single()
        assertEquals(Triple(2000, HabitUnit.ML, 250), Triple(saved.goal, saved.unit, saved.step))
    }

    @Test
    fun `wrong goal shows error and is not saved`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.onNameChange("Water")
        viewModel.onUnitChange(HabitUnit.ML)
        for ((goal, step) in listOf("" to "1", "0" to "1", "100" to "250", "100" to "")) {
            viewModel.onGoalChange(goal)
            viewModel.onStepChange(step)
            viewModel.save()
            assertTrue("$goal/$step", viewModel.uiState.value.showGoalError)
        }
        assertTrue(dao.habits.value.isEmpty())
    }

    @Test
    fun `reminder is scheduled on save and cancelled on delete`() {
        val viewModel = viewModel(NEW_HABIT_ID)
        viewModel.onNameChange("Yoga")
        viewModel.onReminderChange(LocalTime.of(7, 30))
        viewModel.save()
        assertEquals("07:30", dao.habits.value.single().reminderTime)
        assertEquals(LocalTime.of(7, 30), reminders[1])
        viewModel(1).delete()
        assertEquals(null, reminders[1])
    }
}
