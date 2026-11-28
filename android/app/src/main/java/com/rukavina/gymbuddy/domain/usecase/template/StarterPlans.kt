package com.rukavina.gymbuddy.domain.usecase.template

import com.rukavina.gymbuddy.domain.model.EntitySource
import com.rukavina.gymbuddy.domain.model.ExerciseCategory
import com.rukavina.gymbuddy.domain.model.ExperienceLevel
import com.rukavina.gymbuddy.domain.model.FitnessGoal
import com.rukavina.gymbuddy.domain.model.StarterPlan
import com.rukavina.gymbuddy.domain.model.TrainingDays
import com.rukavina.gymbuddy.domain.model.WorkoutSession
import com.rukavina.gymbuddy.domain.model.WorkoutTemplate

/** Pure plan rules (Plan 6 step 06). No storage, no Android. */
object StarterPlans {

    /**
     * The plan onboarding suggests (Plan 10 step 05c). Someone new to
     * lifting gets the 1–3 day plan (Full Body) whatever the day count,
     * and so does "Not sure yet" (null days); otherwise the plan marked
     * for [trainingDays]. Null when no live plan matches.
     */
    fun suggestPlan(
        plans: List<StarterPlan>,
        trainingDays: TrainingDays?,
        experience: ExperienceLevel?
    ): StarterPlan? {
        val bucket = if (experience == ExperienceLevel.NEW) TrainingDays.ONE_TO_THREE
        else trainingDays ?: TrainingDays.ONE_TO_THREE
        return plans.firstOrNull { !it.deprecated && it.suggestedFor == bucket }
    }

    /** Goals that get the optional cardio finisher (step 05c, owner 2026-11-28). */
    val FINISHER_GOALS = setOf(FitnessGoal.LOSE_WEIGHT, FitnessGoal.IMPROVE_ENDURANCE)

    /** Stationary Bike (exercise library 11): low skill, low impact, one time field. */
    const val FINISHER_EXERCISE_ID = "01a21950-32e5-7c61-b0d6-309e78002c0f"

    /** Planned length; the note says 15–20 min. */
    const val FINISHER_SECONDS = 15 * 60

    /**
     * Whether a workout started from [template] ends with the optional
     * cardio finisher: a starter plan (DEFAULT) template, a finisher goal,
     * and no cardio in the template already. Users' own templates never
     * get one. Undone sets aren't saved, so skipping it costs nothing.
     */
    fun wantsFinisher(
        template: WorkoutTemplate,
        goal: FitnessGoal?,
        categoryOf: (exerciseId: String) -> ExerciseCategory?
    ): Boolean =
        template.source == EntitySource.DEFAULT &&
            goal in FINISHER_GOALS &&
            template.templateExercises.none { categoryOf(it.exerciseId) == ExerciseCategory.CARDIO }

    /**
     * Owner decision 3A: the next workout is computed, never stored. It
     * is the plan template after the one used by the newest finished
     * session from this plan, wrapping at the end; with no such session,
     * the first. Templates [isAvailable] rejects (e.g. deprecated or
     * missing) are skipped. Null when none is available.
     */
    fun nextInPlan(
        plan: StarterPlan,
        sessions: List<WorkoutSession>,
        isAvailable: (templateId: String) -> Boolean = { true }
    ): String? {
        val ids = plan.templateIds
        if (ids.isEmpty()) return null
        val last = sessions
            .filter { it.deletedAt == null && it.templateId != null && it.templateId in ids }
            .maxByOrNull { it.endedAt ?: it.startedAt }
        val start = last?.let { ids.indexOf(it.templateId) + 1 } ?: 0
        return ids.indices
            .map { ids[(start + it) % ids.size] }
            .firstOrNull(isAvailable)
    }
}
