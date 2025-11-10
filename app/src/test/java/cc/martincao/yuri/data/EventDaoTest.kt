package cc.martincao.yuri.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class EventDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var eventDao: EventDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        eventDao = database.eventDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetEventById() = runTest {
        val entity = EventEntity(
            title = "Launch",
            date = System.currentTimeMillis().toString(),
            colorIndex = 1,
            iconResId = 100
        )

        val id = eventDao.insertEvent(entity)
        val stored = eventDao.getEventById(id)

        assertTrue(id > 0)
        assertEquals("Launch", stored?.title)
        assertEquals(1, stored?.colorIndex)
        assertEquals(100, stored?.iconResId)
    }

    @Test
    fun getAllEventsReturnsInsertedItems() = runTest {
        val first = EventEntity(
            title = "First",
            date = System.currentTimeMillis().toString(),
            colorIndex = 1,
            iconResId = 101
        )
        val second = EventEntity(
            title = "Second",
            date = System.currentTimeMillis().toString(),
            colorIndex = 2,
            iconResId = 102
        )

        eventDao.insertEvent(first)
        eventDao.insertEvent(second)

        val results = eventDao.getAllEvents().first()

        assertEquals(2, results.size)
        assertEquals("First", results[0].title)
        assertEquals("Second", results[1].title)
    }

    @Test
    fun updateEventPersistsChanges() = runTest {
        val entity = EventEntity(
            title = "Original",
            date = System.currentTimeMillis().toString(),
            colorIndex = 1,
            iconResId = 103
        )
        val id = eventDao.insertEvent(entity)
        val stored = eventDao.getEventById(id)!!

        val updated = stored.copy(title = "Updated", colorIndex = 3)
        eventDao.updateEvent(updated)

        val reloaded = eventDao.getEventById(id)
        assertEquals("Updated", reloaded?.title)
        assertEquals(3, reloaded?.colorIndex)
    }

    @Test
    fun deleteEventRemovesEntry() = runTest {
        val entity = EventEntity(
            title = "Temp",
            date = System.currentTimeMillis().toString(),
            colorIndex = 2,
            iconResId = 104
        )
        val id = eventDao.insertEvent(entity)
        val stored = eventDao.getEventById(id)!!

        eventDao.deleteEvent(stored)

        val all = eventDao.getAllEvents().first()
        assertTrue(all.isEmpty())
        assertNull(eventDao.getEventById(id))
    }
}
