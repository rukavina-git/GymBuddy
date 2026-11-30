package com.rukavina.gymbuddy.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rukavina.gymbuddy.domain.model.FitnessGoal
import com.rukavina.gymbuddy.ui.template.TemplateSources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The profile's goal for starting a workout (step 05c: the optional
 * cardio finisher). Read at start time, so a goal changed in Profile
 * applies to the next workout.
 */
@HiltViewModel
class WorkoutGoalViewModel @Inject constructor(sources: TemplateSources) : ViewModel() {
    val goal: StateFlow<FitnessGoal?> = sources.goal
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
