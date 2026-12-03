package com.dardan.sleepguard.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.NightRepositoryContract
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The Room adapter keeps the same promises as the fake ([NightRepositoryContract]),
 * on an in-memory database with the driver that ships ([AndroidSQLiteDriver]).
 */
@RunWith(RobolectricTestRunner::class)
class RoomNightRepositoryTest : NightRepositoryContract() {
    private var database: NightDatabase? = null

    override fun createRepository(): NightRepository = RoomNightRepository(openDatabase().nightDao())

    @After
    fun closeDatabase() {
        database?.close()
    }

    @Test
    fun `the score version is stored beside the summary`() = runTest {
        val dao = openDatabase().nightDao()
        val night = Sample.night()

        RoomNightRepository(dao).save(night, night.summary(), "2-abc")

        assertEquals("2-abc", dao.nightWithEvents(night.id.value)?.night?.scoreVersion)
    }

    @Test
    fun `a save that fails leaves the stored night as it was`() = runTest {
        val dao = openDatabase().nightDao()
        val repository = RoomNightRepository(dao)
        val night = Sample.night(events = listOf(Sample.event(at = 60.seconds)))
        repository.save(night, night.summary(), "1")
        // Two events with one id: the second insert fails inside the transaction.
        val twin = Sample.event(at = 120.seconds).copy(id = NightEventId("twin"))
        val broken = night.copy(events = listOf(twin, twin.copy(start = Sample.at(180.seconds))))

        assertFails { repository.save(broken, broken.summary().copy(score = 1), "2") }

        assertEquals(night, repository.night(night.id))
        assertEquals("1", dao.nightWithEvents(night.id.value)?.night?.scoreVersion)
    }

    private fun openDatabase(): NightDatabase =
        Room.inMemoryDatabaseBuilder<NightDatabase>(ApplicationProvider.getApplicationContext<Context>())
            .setDriver(AndroidSQLiteDriver())
            .build()
            .also { database = it }
}
