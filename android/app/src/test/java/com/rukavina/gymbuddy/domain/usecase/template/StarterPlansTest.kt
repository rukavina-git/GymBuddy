package com.rukavina.gymbuddy.domain.usecase.template

import com.rukavina.gymbuddy.domain.model.EntitySource
import com.rukavina.gymbuddy.domain.model.ExerciseCategory
import com.rukavina.gymbuddy.domain.model.ExerciseTrackingType
import com.rukavina.gymbuddy.domain.model.ExperienceLevel
import com.rukavina.gymbuddy.domain.model.FitnessGoal
import com.rukavina.gymbuddy.domain.model.StarterPlan
import com.rukavina.gymbuddy.domain.model.TrainingDays
import com.rukavina.gymbuddy.domain.model.TemplateExercise
import com.rukavina.gymbuddy.domain.model.WorkoutSession
import com.rukavina.gymbuddy.domain.model.WorkoutTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class StarterPlansTest {

    private val fullBody = plan("full", TrainingDays.ONE_TO_THREE, "fa", "fb", "fc")
    private val upperLower = plan("ul", TrainingDays.FOUR, "ua", "la", "ub", "lb")
    private val ppl = plan("ppl", TrainingDays.FIVE_TO_SEVEN, "push", "pull", "legs")
    private val plans = listOf(fullBody, upperLower, ppl)

    @Test
    fun `suggestPlan follows the days a week unless new to lifting`() {
        listOf(null, ExperienceLevel.SOME, ExperienceLevel.EXPERIENCED).forEach { exp ->
            assertEquals("$exp", fullBody, StarterPlans.suggestPlan(plans, TrainingDays.ONE_TO_THREE, exp))
            assertEquals("$exp", upperLower, StarterPlans.suggestPlan(plans, TrainingDays.FOUR, exp))
            assertEquals("$exp", ppl, StarterPlans.suggestPlan(plans, TrainingDays.FIVE_TO_SEVEN, exp))
        }
        (TrainingDays.entries + listOf(null)).forEach { days ->
            assertEquals("$days", fullBody, StarterPlans.suggestPlan(plans, days, ExperienceLevel.NEW))
        }
    }

    @Test
    fun `suggestPlan gives full body for not sure yet at every level`() {
        (listOf(null) + ExperienceLevel.entries).forEach { exp ->
            assertEquals("$exp", fullBody, StarterPlans.suggestPlan(plans, null, exp))
        }
    }

    @Test
    fun `finisher only for starter templates, finisher goals and no cardio yet`() {
        val categories = mapOf("squat" to ExerciseCategory.STRENGTH, "run" to ExerciseCategory.CARDIO)
        val starter = template("squat", EntitySource.DEFAULT)
        FitnessGoal.entries.forEach { goal ->
            assertEquals("$goal", goal in StarterPlans.FINISHER_GOALS, StarterPlans.wantsFinisher(starter, goal, categories::get))
        }
        assertEquals(setOf(FitnessGoal.LOSE_WEIGHT, FitnessGoal.IMPROVE_ENDURANCE), StarterPlans.FINISHER_GOALS)
        assertFalse(StarterPlans.wantsFinisher(starter, null, categories::get))
        assertFalse(StarterPlans.wantsFinisher(template("squat", EntitySource.CUSTOM), FitnessGoal.LOSE_WEIGHT, categories::get))
        assertFalse(StarterPlans.wantsFinisher(template("run", EntitySource.DEFAULT), FitnessGoal.LOSE_WEIGHT, categories::get))
        // An exercise missing from the library doesn't block it.
        assertTrue(StarterPlans.wantsFinisher(template("gone", EntitySource.DEFAULT), FitnessGoal.LOSE_WEIGHT, categories::get))
    }

    private fun template(exerciseId: String, source: EntitySource) = WorkoutTemplate(
        id = "t-$exerciseId",
        title = "t",
        source = source,
        templateExercises = listOf(
            TemplateExercise(
                id = "te", exerciseId = exerciseId, exerciseName = exerciseId,
                exerciseTrackingType = ExerciseTrackingType.WEIGHT_REPS, plannedSets = 3, orderIndex = 0,
            )
        ),
    )

    @Test
    fun `suggestPlan skips deprecated plans`() {
        val old = upperLower.copy(id = "old", deprecated = true)
        assertEquals(upperLower, StarterPlans.suggestPlan(listOf(old, upperLower), TrainingDays.FOUR, null))
        assertNull(StarterPlans.suggestPlan(listOf(old), TrainingDays.FOUR, null))
    }

    @Test
    fun `nextInPlan starts at the first template with no sessions`() {
        assertEquals("ua", StarterPlans.nextInPlan(upperLower, emptyList()))
    }

    @Test
    fun `nextInPlan follows the newest session from the plan and wraps`() {
        assertEquals("ub", StarterPlans.nextInPlan(upperLower, listOf(session("ua", 1), session("la", 2))))
        assertEquals("ua", StarterPlans.nextInPlan(upperLower, listOf(session("ub", 1), session("lb", 2))))
    }

    @Test
    fun `nextInPlan ignores sessions outside the plan and deleted ones`() {
        val sessions = listOf(
            session("ua", 1),
            session("push", 5),
            session(null, 6),
            session("ub", 7, deleted = true)
        )
        assertEquals("la", StarterPlans.nextInPlan(upperLower, sessions))
    }

    @Test
    fun `nextInPlan skips unavailable templates`() {
        val available = setOf("ua", "ub", "lb")
        assertEquals("ub", StarterPlans.nextInPlan(upperLower, listOf(session("ua", 1))) { it in available })
        assertEquals("ua", StarterPlans.nextInPlan(upperLower, listOf(session("lb", 1))) { it in available })
        assertNull(StarterPlans.nextInPlan(upperLower, emptyList()) { false })
    }

    private fun plan(id: String, days: TrainingDays, vararg templateIds: String) =
        StarterPlan(id, id, null, templateIds.toList(), days, deprecated = false)

    private fun session(templateId: String?, endedAt: Long, deleted: Boolean = false) = WorkoutSession(
        id = "s-$templateId-$endedAt",
        startedAt = endedAt - 1,
        endedAt = endedAt,
        durationSeconds = 60,
        title = "t",
        templateId = templateId,
        performedExercises = emptyList(),
        deletedAt = if (deleted) endedAt else null
    )
}
