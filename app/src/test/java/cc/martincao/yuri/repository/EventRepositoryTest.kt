package cc.martincao.yuri.repository

import cc.martincao.yuri.data.EventDao
import cc.martincao.yuri.data.EventEntity
import cc.martincao.yuri.model.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class EventRepositoryTest {

    private val fakeDao = FakeEventDao()
    private val repository = EventRepository(fakeDao)
    private val zone: ZoneId = ZoneId.systemDefault()

    @Test
    fun getAllEventsMapsEntitiesToModels() = runTest {
        val referenceDate = 1_700_000_000_000
        fakeDao.insertEvent(
            EventEntity(
                id = 0,
                title = "Stored",
                date = referenceDate.toString(),
                colorIndex = 2,
                iconResId = 42
            )
        )

        val events = repository.getAllEvents().first()

        assertEquals(1, events.size)
        val event = events.first()
        assertEquals("Stored", event.title)
        val expectedDate = Instant.ofEpochMilli(referenceDate).atZone(zone).toLocalDate()
        assertEquals(expectedDate, event.date)
        assertEquals(2, event.colorIndex)
        assertEquals(42, event.iconResId)
    }

    @Test
    fun addEventPersistsThroughDao() = runTest {
        val referenceDate = LocalDate.parse("2026-01-01")
        val model = Event(id = 0, title = "New", date = referenceDate, colorIndex = 3, iconResId = 50)

        repository.addEvent(model)

        val stored = fakeDao.events.firstOrNull()
        requireNotNull(stored)
        assertEquals("New", stored.title)
        val expectedStoredMillis = referenceDate.atStartOfDay(zone).toInstant().toEpochMilli()
        assertEquals(expectedStoredMillis.toString(), stored.date)
        assertEquals(3, stored.colorIndex)
        assertEquals(50, stored.iconResId)
    }

    @Test
    fun updateEventModifiesExistingEntity() = runTest {
        val dateMillis = 1_700_000_000_000
        val id = fakeDao.insertEvent(
            EventEntity(
                id = 0,
                title = "Original",
                date = dateMillis.toString(),
                colorIndex = 1,
                iconResId = 10
            )
        )

        val updatedDate = Instant.ofEpochMilli(dateMillis).atZone(zone).toLocalDate()
        val updated = Event(id = id, title = "Updated", date = updatedDate, colorIndex = 5, iconResId = 15)
        repository.updateEvent(updated)

        val stored = fakeDao.events.first { it.id == id }
        assertEquals("Updated", stored.title)
        assertEquals(5, stored.colorIndex)
        assertEquals(15, stored.iconResId)
    }

    @Test
    fun deleteEventRemovesEntityFromDao() = runTest {
        val id = fakeDao.insertEvent(
            EventEntity(
                id = 0,
                title = "Temp",
                date = 1_700_000_000_000.toString(),
                colorIndex = 2,
                iconResId = 20
            )
        )

        val storedDate = Instant.ofEpochMilli(1_700_000_000_000).atZone(zone).toLocalDate()
        repository.deleteEvent(Event(id = id, title = "Temp", date = storedDate, colorIndex = 2, iconResId = 20))

        assertNull(fakeDao.getEventById(id))
    }

    private class FakeEventDao : EventDao {
        private var nextId = 1L
        private val backing = mutableListOf<EventEntity>()
        private val flow = MutableStateFlow<List<EventEntity>>(emptyList())

        val events: List<EventEntity>
            get() = backing.toList()

        override fun getAllEvents(): Flow<List<EventEntity>> = flow

        override suspend fun insertEvent(event: EventEntity): Long {
            val assigned = if (event.id == 0L) {
                val generated = event.copy(id = nextId++)
                backing.add(generated)
                generated
            } else {
                backing.add(event)
                event
            }
            flow.value = backing.toList()
            return assigned.id
        }

        override suspend fun updateEvent(event: EventEntity) {
            val index = backing.indexOfFirst { it.id == event.id }
            if (index >= 0) {
                backing[index] = event
                flow.value = backing.toList()
            }
        }

        override suspend fun deleteEvent(event: EventEntity) {
            backing.removeAll { it.id == event.id }
            flow.value = backing.toList()
        }

        override suspend fun getEventById(id: Long): EventEntity? = backing.firstOrNull { it.id == id }
    }
}
