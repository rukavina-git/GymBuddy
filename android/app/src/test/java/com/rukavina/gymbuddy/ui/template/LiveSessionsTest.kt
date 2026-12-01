package com.rukavina.gymbuddy.ui.template

import com.rukavina.gymbuddy.domain.model.EntitySource
import com.rukavina.gymbuddy.domain.model.WorkoutTemplate
import com.rukavina.gymbuddy.testutil.FakeWorkoutSessionRepository
import com.rukavina.gymbuddy.testutil.FakeWorkoutTemplateRepository
import com.rukavina.gymbuddy.testutil.TemplateFixtures.DAY
import com.rukavina.gymbuddy.testutil.TemplateFixtures.session
import com.rukavina.gymbuddy.testutil.TemplateFixtures.template
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LiveSessionsTest {

    private val live = template("new-a", "Full Body A", source = EntitySource.DEFAULT)

    private val sessions = FakeWorkoutSessionRepository(
        listOf(
            session("s1", "old-a", endedAt = 2 * DAY),
            session("s2", "new-a", endedAt = 3 * DAY),
            session("gone", "old-a", endedAt = DAY, deletedAt = 4 * DAY),
        )
    )

    @Test
    fun `retired starter sessions count for the live template, deleted ones drop`() = runBlocking {
        val templates = object : FakeWorkoutTemplateRepository(listOf(live)) {
            override fun getRetiredDefaultTitles(): Flow<Map<String, String>> = flowOf(mapOf("old-a" to "Full Body A"))
        }
        val result = liveSessions(sessions, templates).first()
        assertEquals(mapOf("s1" to "new-a", "s2" to "new-a"), result.associate { it.id to it.templateId })
    }

    @Test
    fun `with no retired templates sessions pass through`() = runBlocking {
        val result = liveSessions(sessions, FakeWorkoutTemplateRepository(listOf<WorkoutTemplate>(live))).first()
        assertEquals(mapOf("s1" to "old-a", "s2" to "new-a"), result.associate { it.id to it.templateId })
    }
}
