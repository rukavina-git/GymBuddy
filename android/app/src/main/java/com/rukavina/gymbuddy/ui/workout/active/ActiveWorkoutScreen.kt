package com.rukavina.gymbuddy.ui.workout.active

import com.rukavina.gymbuddy.ui.template.relativeDay
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import java.time.format.FormatStyle
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.time.LocalDate
import java.time.Instant
import androidx.compose.foundation.layout.wrapContentWidth
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import com.rukavina.gymbuddy.ui.workout.UnsavedSet
import com.rukavina.gymbuddy.ui.design.BannerTone
import com.rukavina.gymbuddy.ui.design.Banner
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.platform.testTag
import android.provider.Settings
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import com.rukavina.gymbuddy.ui.exercises.page.ExerciseNoteEditor
import com.rukavina.gymbuddy.ui.design.AppIconButton
import com.rukavina.gymbuddy.ui.theme.FullShape
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rukavina.gymbuddy.R
import com.rukavina.gymbuddy.domain.model.Equipment
import com.rukavina.gymbuddy.domain.model.PreferredUnits
import com.rukavina.gymbuddy.ui.design.AppBottomSheet
import com.rukavina.gymbuddy.ui.design.AppLinkButton
import com.rukavina.gymbuddy.ui.design.OutlineButton
import com.rukavina.gymbuddy.ui.design.AppDialog
import com.rukavina.gymbuddy.ui.design.AppMenu
import com.rukavina.gymbuddy.ui.design.AppMenuItem
import com.rukavina.gymbuddy.ui.design.AppSnackbar
import com.rukavina.gymbuddy.ui.design.InfoRow
import com.rukavina.gymbuddy.ui.design.Keypad
import com.rukavina.gymbuddy.ui.design.KeypadInput
import com.rukavina.gymbuddy.ui.design.KeypadValue
import com.rukavina.gymbuddy.ui.design.PrimaryButton
import com.rukavina.gymbuddy.ui.design.RestLine
import com.rukavina.gymbuddy.ui.design.SetCard
import com.rukavina.gymbuddy.ui.design.SetRow
import com.rukavina.gymbuddy.ui.design.SetState
import com.rukavina.gymbuddy.ui.design.ValuePanel
import com.rukavina.gymbuddy.ui.design.WorkoutTopBar
import com.rukavina.gymbuddy.ui.design.keypadSeparator
import com.rukavina.gymbuddy.ui.exercise.equipmentLabel
import com.rukavina.gymbuddy.ui.frame.formatElapsed
import com.rukavina.gymbuddy.ui.template.clock
import com.rukavina.gymbuddy.ui.template.joinDot
import com.rukavina.gymbuddy.ui.theme.AppIcons
import com.rukavina.gymbuddy.ui.theme.Durations
import com.rukavina.gymbuddy.ui.theme.Easings
import com.rukavina.gymbuddy.ui.theme.GymBuddyTheme
import com.rukavina.gymbuddy.ui.theme.Haptic
import com.rukavina.gymbuddy.ui.theme.motionTween
import com.rukavina.gymbuddy.ui.theme.rememberHaptics
import com.rukavina.gymbuddy.ui.theme.sharedAxisIn
import com.rukavina.gymbuddy.ui.theme.sharedAxisOut
import com.rukavina.gymbuddy.ui.workout.ActiveExercise
import com.rukavina.gymbuddy.ui.workout.ActiveWorkoutUiState
import com.rukavina.gymbuddy.ui.workout.ActiveWorkoutViewModel
import com.rukavina.gymbuddy.ui.workout.FinishPreview
import com.rukavina.gymbuddy.ui.workout.SetField
import com.rukavina.gymbuddy.ui.workout.SetFields
import com.rukavina.gymbuddy.ui.workout.WorkoutDialog
import com.rukavina.gymbuddy.ui.workout.WorkoutEvent
import com.rukavina.gymbuddy.ui.workout.WorkoutKeypad
import com.rukavina.gymbuddy.ui.workout.WorkoutSet
import kotlinx.coroutines.launch

/**
 * The running workout (Plan 7 06a, Figma 67:6561): ⌄ / title / clock /
 * "3 / 15" / ⋯, exercise tabs, the exercise's sets with the current one
 * as a [SetCard], rest under the last done set, Up next, lime Done.
 * [onCollapse] minimises into the live bar (⌄ and system Back).
 */
@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    onCollapse: () -> Unit,
    onSaved: () -> Unit,
    onDiscarded: () -> Unit,
    onAddExercises: (inWorkout: List<String>) -> Unit = {},
    picked: List<String>? = null,
    onPickedHandled: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Picks from the exercise picker come back through the entry's savedStateHandle.
    LaunchedEffect(picked) {
        if (picked != null) {
            viewModel.addExercises(picked)
            onPickedHandled()
        }
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = rememberHaptics()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                WorkoutEvent.SetDone -> haptics(Haptic.Confirm)
                WorkoutEvent.Rejected -> haptics(Haptic.Reject)
                is WorkoutEvent.DoneRejected -> {
                    haptics(Haptic.Reject)
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar(context.getString(ruleRes(event.rule)))
                    }
                }
                WorkoutEvent.DraftSaveFailed -> haptics(Haptic.SaveFailed)
                is WorkoutEvent.SaveFailed -> {
                    haptics(Haptic.SaveFailed)
                    viewModel.clearError()
                    scope.launch {
                        snackbar.showSnackbar(
                            context.getString(
                                when (event.message) {
                                    ActiveWorkoutViewModel.NOTHING_LOGGED -> R.string.workout_nothing_logged
                                    ActiveWorkoutViewModel.NOTE_FAILED -> R.string.exercise_action_failed
                                    else -> R.string.workout_save_failed
                                },
                            ),
                        )
                    }
                }
                is WorkoutEvent.SetDeleted -> scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val result = snackbar.showSnackbar(
                        message = context.getString(R.string.workout_set_deleted),
                        actionLabel = context.getString(R.string.undo),
                        duration = SnackbarDuration.Indefinite,
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(event.setId)
                }
            }
        }
    }
    LaunchedEffect(state.summary != null) { if (state.summary != null) onSaved() }
    LaunchedEffect(state.workoutDiscarded) { if (state.workoutDiscarded) onDiscarded() }
    BackHandler(enabled = state.running) { onCollapse() }
    AskNotificationsOnce(running = state.running, viewModel = viewModel)

    ActiveWorkoutContent(
        state = state,
        actions = WorkoutActions(
            onCollapse = onCollapse,
            onSelectExercise = viewModel::selectExercise,
            onStep = viewModel::step,
            onOpenKeypad = viewModel::openKeypad,
            onDone = viewModel::done,
            onDelete = viewModel::deleteSet,
            onUpNext = viewModel::nextExercise,
            onFinish = viewModel::requestFinish,
            onDiscard = viewModel::requestDiscard,
            onAddExercises = { onAddExercises(state.exercises.map { it.exerciseId }) },
            onAddSet = viewModel::addSet,
            onMove = viewModel::moveExercise,
            onNote = viewModel::updateNote,
            onRest = viewModel::setRest,
            onUserNote = viewModel::saveUserNote,
            onRestBuzz = viewModel::setRestBuzz,
            onRetrySave = viewModel::retrySave,
            onStorageSettings = {
                runCatching { context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) }
            },
        ),
        snackbar = snackbar,
    )

    state.keypad?.let { keypad ->
        val separator = keypadSeparator()
        WorkoutKeypadSheet(keypad, state, viewModel.nextField(keypad)) { viewModel.keypad(it, separator) }
    }
    when (state.dialog) {
        WorkoutDialog.Finish -> FinishDialog(
            title = state.workoutTitle,
            preview = viewModel.finishPreview(),
            units = state.preferredUnits,
            onFinish = viewModel::saveWorkout,
            onKeepGoing = viewModel::dismissDialog,
        )
        WorkoutDialog.Discard -> AppDialog(
            title = stringResource(R.string.workout_discard_title),
            body = stringResource(R.string.workout_discard_body),
            confirmLabel = stringResource(R.string.workout_discard),
            onConfirm = viewModel::discardWorkout,
            dismissLabel = stringResource(R.string.workout_keep_going),
            onDismiss = viewModel::dismissDialog,
            destructive = true,
        )
        null -> Unit
    }
    state.unfinishedSince?.let { since ->
        StaleDialog(
            since = since,
            hasSets = state.doneSets > 0,
            onFinish = viewModel::finishUnfinished,
            onDiscard = viewModel::discardWorkout,
            onKeepGoing = viewModel::resumeUnfinished,
        )
    }
}

/**
 * F25: no set for 2 h. "Still training? Your last set was today at
 * 18:42." Keep going · Finish at last set; with no sets, Discard.
 */
@Composable
private fun StaleDialog(since: Long, hasSets: Boolean, onFinish: () -> Unit, onDiscard: () -> Unit, onKeepGoing: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
        .format(Instant.ofEpochMilli(since).atZone(zone))
    val day = relativeDay(since, LocalDate.now(zone), zone)
    AppDialog(
        title = stringResource(R.string.workout_stale_title),
        body = stringResource(if (hasSets) R.string.workout_stale_body else R.string.workout_stale_body_no_sets, day, time),
        confirmLabel = stringResource(if (hasSets) R.string.workout_stale_finish else R.string.workout_discard),
        onConfirm = if (hasSets) onFinish else onDiscard,
        dismissLabel = stringResource(R.string.workout_keep_going),
        onDismiss = onKeepGoing,
        destructive = !hasSets,
    )
}

internal data class WorkoutActions(
    val onCollapse: () -> Unit = {},
    val onSelectExercise: (Int) -> Unit = {},
    val onStep: (SetField, Boolean) -> Unit = { _, _ -> },
    val onOpenKeypad: (SetField) -> Unit = {},
    val onDone: () -> Unit = {},
    val onDelete: (exerciseId: String, setId: String) -> Unit = { _, _ -> },
    val onUpNext: () -> Unit = {},
    val onFinish: () -> Unit = {},
    val onDiscard: () -> Unit = {},
    val onAddExercises: () -> Unit = {},
    val onAddSet: () -> Unit = {},
    val onMove: (exerciseId: String, delta: Int) -> Unit = { _, _ -> },
    val onNote: (String) -> Unit = {},
    val onRest: (Int) -> Unit = {},
    val onRestBuzz: (Boolean) -> Unit = {},
    val onUserNote: (exerciseId: String, note: String) -> Unit = { _, _ -> },
    val onRetrySave: () -> Unit = {},
    val onStorageSettings: () -> Unit = {},
)

@Composable
internal fun ActiveWorkoutContent(
    state: ActiveWorkoutUiState,
    actions: WorkoutActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val d = GymBuddyTheme.dimens
    val exercise = state.currentExercise
    var menuOpen by remember { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf<WorkoutSheet?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                Box {
                    WorkoutTopBar(
                        title = state.workoutTitle,
                        elapsed = formatElapsed(state.elapsedSeconds),
                        progress = "${if (state.exercises.isEmpty()) 0 else state.currentExerciseIndex + 1} / ${state.exercises.size}",
                        onCollapse = actions.onCollapse,
                        onProgress = { sheet = WorkoutSheet.Exercises },
                        onMore = { menuOpen = true },
                    )
                    Box(Modifier.align(Alignment.TopEnd)) {
                        WorkoutMenu(
                            expanded = menuOpen,
                            exercise = exercise,
                            canReorder = state.exercises.size > 1,
                            onDismiss = { menuOpen = false },
                            onAddExercise = actions.onAddExercises,
                            onSheet = { sheet = it },
                            onFinish = actions.onFinish,
                            onDiscard = actions.onDiscard,
                        )
                    }
                }
                ExerciseTabs(state.exercises, state.currentExerciseIndex, actions.onSelectExercise)
            }
        },
        bottomBar = {
            Column(
                Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = d.insetScreen, vertical = d.group),
                verticalArrangement = Arrangement.spacedBy(d.stack),
            ) {
                val unsaved = state.unsaved
                if (unsaved != null) {
                    UnsavedBanner(unsaved, actions.onStorageSettings)
                    PrimaryButton(
                        text = unsaved.setNumber?.let { stringResource(R.string.workout_try_again_set, it) }
                            ?: stringResource(R.string.workout_try_again),
                        onClick = actions.onRetrySave,
                        icon = AppIcons.Ui.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    // 16:9 phones (~680dp tall) lose the set card's bottom
                    // edge behind this row; there the tabs show what's next.
                    val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
                    if (windowHeight >= SHORT_SCREEN_DP.dp) UpNextRow(state, actions.onUpNext)
                    PrimaryButton(
                        text = doneLabel(state),
                        onClick = actions.onDone,
                        icon = AppIcons.Ui.Check,
                        loading = state.isLoading,
                        enabled = exercise != null && !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) { AppSnackbar(it) } },
    ) { padding ->
        // motion.md #15: the next exercise slides in sideways with its tab.
        AnimatedContent(
            targetState = state.currentExerciseIndex,
            transitionSpec = { sharedAxisIn(targetState > initialState) togetherWith sharedAxisOut(targetState > initialState) },
            label = "exercise",
            modifier = Modifier.padding(padding),
        ) { index ->
            val shown = state.exercises.getOrNull(index)
            if (shown != null) ExerciseSets(shown, state, actions) { sheet = WorkoutSheet.YourNote } else NoExercises(actions.onAddExercises)
        }
    }

    when (sheet) {
        WorkoutSheet.Exercises, WorkoutSheet.Reorder -> ExercisesSheet(
            title = state.workoutTitle,
            exercises = state.exercises,
            currentIndex = state.currentExerciseIndex,
            reorder = sheet == WorkoutSheet.Reorder,
            onSelect = { sheet = null; actions.onSelectExercise(it) },
            onMove = actions.onMove,
            onAddExercise = { sheet = null; actions.onAddExercises() },
            onReorder = { sheet = if (it) WorkoutSheet.Reorder else WorkoutSheet.Exercises },
            onDismiss = { sheet = null },
        )
        WorkoutSheet.Note -> WorkoutNoteEditor(
            note = state.note,
            onSave = { sheet = null; actions.onNote(it) },
            onDismiss = { sheet = null },
        )
        WorkoutSheet.Rest -> exercise?.let { ex ->
            RestSheet(
                exerciseName = ex.exerciseName,
                seconds = ex.restSeconds ?: ActiveWorkoutViewModel.DEFAULT_REST_SECONDS,
                buzz = state.restBuzz,
                onBuzzChange = actions.onRestBuzz,
                onSave = { sheet = null; actions.onRest(it) },
                onDismiss = { sheet = null },
            )
        }
        WorkoutSheet.YourNote -> exercise?.let { ex ->
            ExerciseNoteEditor(
                exerciseName = ex.exerciseName,
                note = state.userNotes[ex.exerciseId],
                onSave = { sheet = null; actions.onUserNote(ex.exerciseId, it) },
                onDismiss = { sheet = null },
            )
        }
        null -> Unit
    }
}

/** ⋯ (Figma 53:3154): Add exercise, Reorder, Workout note, Rest timer · 2:00 | Finish | Discard. */
@Composable
private fun WorkoutMenu(
    expanded: Boolean,
    exercise: ActiveExercise?,
    canReorder: Boolean,
    onDismiss: () -> Unit,
    onAddExercise: () -> Unit,
    onSheet: (WorkoutSheet) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    AppMenu(expanded = expanded, onDismiss = onDismiss) {
        AppMenuItem(stringResource(R.string.workout_menu_add_exercise), { onDismiss(); onAddExercise() }, icon = AppIcons.Ui.Add)
        if (canReorder) {
            AppMenuItem(stringResource(R.string.workout_menu_reorder), { onDismiss(); onSheet(WorkoutSheet.Reorder) }, icon = AppIcons.Ui.Swap)
        }
        AppMenuItem(stringResource(R.string.workout_menu_note), { onDismiss(); onSheet(WorkoutSheet.Note) }, icon = AppIcons.Ui.Note)
        if (exercise != null) {
            AppMenuItem(
                stringResource(R.string.workout_menu_rest, clock(exercise.restSeconds ?: ActiveWorkoutViewModel.DEFAULT_REST_SECONDS)),
                { onDismiss(); onSheet(WorkoutSheet.Rest) },
                icon = AppIcons.Ui.Timer,
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        AppMenuItem(stringResource(R.string.workout_menu_finish), { onDismiss(); onFinish() })
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        AppMenuItem(stringResource(R.string.workout_menu_discard), { onDismiss(); onDiscard() }, icon = AppIcons.Ui.Delete, danger = true)
    }
}

/** Empty workout: nothing to log until an exercise is added. */
@Composable
private fun NoExercises(onAdd: () -> Unit) {
    val d = GymBuddyTheme.dimens
    Column(
        Modifier.fillMaxSize().padding(horizontal = d.insetScreen, vertical = d.section),
        verticalArrangement = Arrangement.spacedBy(d.group),
    ) {
        Text(
            stringResource(R.string.workout_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlineButton(
            text = stringResource(R.string.workout_add_exercise_button),
            onClick = onAdd,
            icon = AppIcons.Ui.Add,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseTabs(exercises: List<ActiveExercise>, selected: Int, onSelect: (Int) -> Unit) {
    if (exercises.isEmpty()) return
    val cs = MaterialTheme.colorScheme
    val d = GymBuddyTheme.dimens
    SecondaryScrollableTabRow(
        selectedTabIndex = selected.coerceIn(exercises.indices),
        containerColor = cs.background,
        contentColor = cs.onSurface,
        edgePadding = d.insetScreen,
        indicator = {
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(selected.coerceIn(exercises.indices), matchContentSize = true),
                color = GymBuddyTheme.colors.cobalt,
            )
        },
        divider = {},
    ) {
        exercises.forEachIndexed { i, ex ->
            Tab(
                selected = i == selected,
                onClick = { onSelect(i) },
                selectedContentColor = cs.onSurface,
                unselectedContentColor = cs.onSurfaceVariant,
                text = {
                    Row(horizontalArrangement = Arrangement.spacedBy(d.hairline), verticalAlignment = Alignment.CenterVertically) {
                        if (ex.allDone && ex.sets.isNotEmpty()) {
                            Icon(painterResource(AppIcons.Ui.Check), null, Modifier.size(d.iconSmall), tint = cs.primary)
                        }
                        Text(ex.exerciseName, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
            )
        }
    }
}

@Composable
private fun ExerciseSets(exercise: ActiveExercise, state: ActiveWorkoutUiState, actions: WorkoutActions, onYourNote: () -> Unit) {
    val d = GymBuddyTheme.dimens
    val current = exercise.currentSet
    val list = rememberLazyListState()
    // F19: bring the next card up when Done moves on (+1: the header item).
    // Not on first show: a fresh exercise opens at the top.
    var shownSet by remember(exercise.id) { mutableStateOf(current?.id) }
    LaunchedEffect(current?.id) {
        if (current != null && current.id != shownSet) {
            val index = exercise.sets.indexOfFirst { it.id == current.id }
            if (index >= 0) list.animateScrollToItem(index + 1)
        }
        shownSet = current?.id
    }
    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = d.insetScreen, vertical = d.group),
        verticalArrangement = Arrangement.spacedBy(d.stackTight),
    ) {
        item(key = "header") {
            ExerciseHeader(exercise, state.equipment[exercise.exerciseId], noteLine(exercise.templateNote, state.userNotes[exercise.exerciseId]), onYourNote)
        }
        items(exercise.sets, key = { it.id }) { set ->
            Column(Modifier.animateItem(), verticalArrangement = Arrangement.spacedBy(d.stackTight)) {
                SetItem(exercise, set, set.id == current?.id, state, actions)
                val rest = state.rest
                if (rest != null && rest.afterSetId == set.id && current != null) {
                    RestLine(restText(rest, state.elapsedSeconds), Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
        item(key = "addSet") {
            Box(Modifier.fillMaxWidth().animateItem(), contentAlignment = Alignment.Center) {
                AppLinkButton(stringResource(R.string.workout_add_set), actions.onAddSet)
            }
        }
    }
}

@Composable
private fun ExerciseHeader(exercise: ActiveExercise, equipment: Equipment?, note: NoteLine?, onYourNote: () -> Unit) {
    val d = GymBuddyTheme.dimens
    val cs = MaterialTheme.colorScheme
    Column(Modifier.padding(bottom = d.stackTight), verticalArrangement = Arrangement.spacedBy(d.hairline)) {
        Text(exercise.exerciseName, style = MaterialTheme.typography.headlineMedium)
        val line = joinDot(
            equipment?.let { stringResource(equipmentLabel(it)) },
            targetText(exercise.exerciseTrackingType, exercise.sets.size, exercise.plannedReps)
                ?: pluralStringResource(R.plurals.workout_sets, exercise.sets.size, exercise.sets.size),
            // The optional finisher is a single last set: no rest to show.
            if (exercise.optional) null
            else stringResource(R.string.workout_rest_target, clock(exercise.restSeconds ?: ActiveWorkoutViewModel.DEFAULT_REST_SECONDS)),
        )
        Text(line, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        if (note != null) NoteLineRow(note, onYourNote)
    }
}

/**
 * The one note line (R13-13): note glyph + text; with a plan note your
 * note sits behind the icon on the right, a cobalt dot when you have one.
 * Only your note: the line itself opens it.
 */
@Composable
private fun NoteLineRow(note: NoteLine, onYourNote: () -> Unit) {
    val d = GymBuddyTheme.dimens
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (note.icon) Modifier else Modifier.clickable(role = Role.Button, onClick = onYourNote)),
        horizontalArrangement = Arrangement.spacedBy(d.stackTight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(AppIcons.Ui.Note), null, Modifier.size(d.iconSmall), tint = cs.onSurfaceVariant)
        Text(note.text, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (note.icon) {
            Box {
                AppIconButton(
                    AppIcons.Ui.Note,
                    stringResource(if (note.dot) R.string.cd_your_note_set else R.string.cd_your_note),
                    onYourNote,
                )
                if (note.dot) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(d.stackTight)
                            .size(d.stackTight)
                            .background(GymBuddyTheme.colors.cobalt, FullShape),
                    )
                }
            }
        }
    }
}

/**
 * One set: the current one is the card, the others rows. The item swaps
 * content in place when Done lands it (motion.md #2: one node, no
 * animateBounds). Swipe left deletes; on the card, swipe right is Done.
 * No long-press delete (F21b): it fired on any hold, with no warning.
 */
@Composable
private fun SetItem(
    exercise: ActiveExercise,
    set: WorkoutSet,
    isCurrent: Boolean,
    state: ActiveWorkoutUiState,
    actions: WorkoutActions,
) {
    val label = stringResource(R.string.workout_set_n, set.setNumber)
    AnimatedContent(
        targetState = isCurrent,
        transitionSpec = {
            fadeIn(motionTween(Durations.SET_LANDS / 2, Easings.Emphasized)) togetherWith
                fadeOut(motionTween(Durations.SET_LANDS / 2, Easings.Emphasized)) using
                SizeTransform(clip = false) { _, _ -> motionTween(Durations.SET_LANDS, Easings.Emphasized) }
        },
        label = "setLands",
    ) { cardShown ->
        SwipeableSet(
            onDelete = { actions.onDelete(exercise.id, set.id) },
            onDone = if (cardShown) actions.onDone else null,
        ) {
            if (cardShown) {
                CurrentSetCard(exercise, set, label, state, actions)
            } else {
                SetRow(
                    setLabel = label,
                    value = setValueText(exercise.exerciseTrackingType, set, state.preferredUnits),
                    state = if (set.isCompleted) SetState.Done else SetState.Upcoming,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private enum class SwipeAnchor { Settled, Revealed, Deleted, Done }

/**
 * Swipe left a little: the row stops on a tappable Delete (F21a). Swipe
 * left far: deletes straight away. Undo works either way. On the card,
 * swipe right is Done.
 */
@Composable
private fun SwipeableSet(onDelete: () -> Unit, onDone: (() -> Unit)?, content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val d = GymBuddyTheme.dimens
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val revealPx = with(density) { DeleteRevealWidth.toPx() }
    val scope = rememberCoroutineScope()
    // Not saveable (F21c): the list saves item state by set id, so Undo
    // brought the set back still dismissed and it deleted itself again.
    val swipe = remember { AnchoredDraggableState(SwipeAnchor.Settled) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    val canDone = onDone != null
    LaunchedEffect(widthPx, canDone) {
        if (widthPx <= 0f) return@LaunchedEffect
        swipe.updateAnchors(
            DraggableAnchors {
                SwipeAnchor.Settled at 0f
                SwipeAnchor.Revealed at -revealPx
                SwipeAnchor.Deleted at -widthPx
                if (canDone) SwipeAnchor.Done at widthPx
            },
        )
    }
    LaunchedEffect(swipe.settledValue) {
        when (swipe.settledValue) {
            SwipeAnchor.Deleted -> { haptics(Haptic.SwipeThreshold); onDelete() }
            SwipeAnchor.Done -> { onDone?.invoke(); swipe.animateTo(SwipeAnchor.Settled) }
            SwipeAnchor.Settled, SwipeAnchor.Revealed -> Unit
        }
    }
    val deleteLabel = stringResource(R.string.workout_delete_set)
    val doneLabel = stringResource(R.string.workout_done_set_action)
    val offset = if (swipe.offset.isNaN()) 0f else swipe.offset
    val toDone = offset > 0f
    Box(
        Modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width.toFloat() }
            .semantics {
                customActions = buildList {
                    if (onDone != null) add(CustomAccessibilityAction(doneLabel) { onDone(); true })
                    add(CustomAccessibilityAction(deleteLabel) { onDelete(); true })
                }
            },
    ) {
        if (offset != 0f) {
            // Only the strip the row has uncovered: set rows are see-through (F21a).
            val exposed = with(density) { kotlin.math.abs(offset).toDp() }
            Box(
                Modifier
                    .matchParentSize()
                    .wrapContentWidth(if (toDone) Alignment.Start else Alignment.End)
                    .width(exposed)
                    .background(if (toDone) GymBuddyTheme.colors.limeTint else GymBuddyTheme.colors.dangerSwipe, MaterialTheme.shapes.medium),
                contentAlignment = if (toDone) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                if (toDone) {
                    Icon(
                        painterResource(AppIcons.Ui.Check), null,
                        Modifier.padding(horizontal = d.section).size(d.icon), tint = cs.primary,
                    )
                } else {
                    // The revealed strip is the Delete button (F21a: the icon used to be paint only).
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .width(DeleteRevealWidth)
                            .clickable(onClickLabel = deleteLabel) {
                                haptics(Haptic.SwipeThreshold)
                                scope.launch { swipe.animateTo(SwipeAnchor.Deleted) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(AppIcons.Ui.Delete), deleteLabel, Modifier.size(d.icon), tint = cs.onSurface)
                    }
                }
            }
        }
        Box(
            Modifier
                .offset { IntOffset(offset.roundToInt(), 0) }
                .anchoredDraggable(
                    state = swipe,
                    orientation = Orientation.Horizontal,
                    flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                        swipe,
                        positionalThreshold = { distance -> distance * 0.5f },
                    ),
                ),
        ) { content() }
    }
}

/** Width of the Delete strip a short swipe leaves open (F21a). */
private val DeleteRevealWidth = 88.dp

@Composable
private fun CurrentSetCard(
    exercise: ActiveExercise,
    set: WorkoutSet,
    label: String,
    state: ActiveWorkoutUiState,
    actions: WorkoutActions,
) {
    val units = state.preferredUnits
    val editing = state.keypad?.takeIf { it.setId == set.id }?.field
    val panels: List<@Composable (Modifier) -> Unit> = SetFields.of(exercise.exerciseTrackingType).map { field ->
        { modifier ->
            val word = fieldWord(field)
            val number = panelNumber(set, field)
            ValuePanel(
                number = number,
                unit = unitText(field, units, number),
                editing = editing == field,
                onClick = { actions.onOpenKeypad(field) },
                onMinus = { actions.onStep(field, false) },
                onPlus = { actions.onStep(field, true) },
                modifier = modifier,
                step = stepText(field, units),
                minusEnabled = SetFields.canStep(set, field, plus = false),
                plusEnabled = SetFields.canStep(set, field, plus = true),
                minusDescription = stringResource(R.string.workout_cd_decrease, word),
                plusDescription = stringResource(R.string.workout_cd_increase, word),
            )
        }
    }
    SetCard(
        title = label,
        panels = panels,
        hint = if (state.showHint) stringResource(R.string.workout_hint) else null,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Below this height the Up next row is dropped (Plan 10.1a). */
internal const val SHORT_SCREEN_DP = 720

@Composable
private fun UpNextRow(state: ActiveWorkoutUiState, onClick: () -> Unit) {
    // Nothing after the last exercise: Done already says "finish workout".
    val next = state.exercises.getOrNull(state.currentExerciseIndex + 1) ?: return
    InfoRow(
        label = stringResource(R.string.workout_up_next),
        value = next.exerciseName,
        onClick = onClick,
    )
}

@Composable
private fun doneLabel(state: ActiveWorkoutUiState): String {
    val set = state.currentExercise?.currentSet
    return when {
        set == null -> stringResource(R.string.workout_next_exercise)
        state.lastSetLeft -> stringResource(R.string.workout_done_finish)
        else -> stringResource(R.string.workout_done_set, set.setNumber)
    }
}

/** Titleless keypad sheet; the label names the set and value (Figma 53:2686). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkoutKeypadSheet(
    keypad: WorkoutKeypad,
    state: ActiveWorkoutUiState,
    next: SetField?,
    onInput: (KeypadInput) -> Unit,
) {
    val set = state.exercises.firstOrNull { it.id == keypad.exerciseId }?.sets?.firstOrNull { it.id == keypad.setId } ?: return
    val units = state.preferredUnits
    val rule = keypad.rule
    AppBottomSheet(onDismiss = { onInput(KeypadInput.Cancel) }, title = null) {
        Keypad(
            label = stringResource(R.string.workout_keypad_label, set.setNumber, fieldWord(keypad.field)),
            value = keypadDisplay(keypad.field, keypad.text),
            unit = unitText(keypad.field, units, keypad.text),
            onInput = onInput,
            decimalEnabled = keypad.field.kind == KeypadValue.Kind.Decimal,
            nextEnabled = rule == null,
            nextLabel = next?.let { stringResource(R.string.keypad_next_field, fieldWord(it)) }
                ?: stringResource(R.string.workout_keypad_save),
            message = rule?.let { ruleText(it) },
        )
    }
}

@Composable
private fun FinishDialog(
    title: String,
    preview: FinishPreview,
    units: PreferredUnits,
    onFinish: () -> Unit,
    onKeepGoing: () -> Unit,
) {
    val numbers = joinDot(
        stringResource(R.string.workout_minutes, preview.minutes),
        pluralStringResource(R.plurals.workout_sets, preview.sets, preview.sets),
        if (preview.lifted > 0f) "${wholeNumber(preview.lifted)} ${unitText(SetField.Weight, units)}" else null,
    )
    val left = if (preview.setsLeft > 0) pluralStringResource(R.plurals.workout_sets_left, preview.setsLeft, preview.setsLeft) else null
    AppDialog(
        title = stringResource(R.string.workout_finish_title, title),
        body = listOfNotNull(numbers, left).joinToString("\n\n"),
        confirmLabel = stringResource(R.string.workout_finish),
        onConfirm = onFinish,
        dismissLabel = stringResource(R.string.workout_keep_going),
        onDismiss = onKeepGoing,
    )
}

/**
 * POST_NOTIFICATIONS (API 33+), asked once on the first workout start
 * (06c). No = no notification; the workout and the buzz still work.
 */
@Composable
private fun AskNotificationsOnce(running: Boolean, viewModel: ActiveWorkoutViewModel) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(running) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (running && !granted) {
            viewModel.askNotificationsOnce { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }
}

/** R17-B1: a danger card above the button; an alert, so TalkBack reads it at once. */
@Composable
private fun UnsavedBanner(unsaved: UnsavedSet, onStorageSettings: () -> Unit) {
    Banner(
        tone = BannerTone.Danger,
        title = unsaved.setNumber?.let { stringResource(R.string.workout_unsaved_title, it) }
            ?: stringResource(R.string.workout_unsaved_title_any),
        body = stringResource(R.string.workout_unsaved_body),
        actionLabel = stringResource(R.string.workout_storage_settings),
        onAction = onStorageSettings,
        modifier = Modifier
            .testTag(UNSAVED_BANNER_TAG)
            .semantics { liveRegion = LiveRegionMode.Assertive },
    )
}

internal const val UNSAVED_BANNER_TAG = "workout-unsaved"
