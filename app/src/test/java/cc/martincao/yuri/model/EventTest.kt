package cc.martincao.yuri.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Test
import java.util.Date

class EventTest {
    @Test
    fun toStringIncludesAllFields() {
        val referenceDate = Date(1_700_000_000_000)
        val event = Event(id = 1, title = "Event", date = referenceDate, colorIndex = 1, iconResId = 1)

        val result = event.toString()

        assertEquals("Event(id=1, title='Event', date=Wed Nov 15 06:13:20 CST 2023, colorIndex=1, iconResId=1)", result)
    }

    @Test
    fun hasDaysToNowReturnsPositiveForFutureDate() {
        val threeDaysInMillis = 3L * 24 * 60 * 60 * 1000
        val futureDate = Date(System.currentTimeMillis() + threeDaysInMillis)
        val event = Event(id = 1, title = "Future Event", date = futureDate, colorIndex = 1, iconResId = 10)

        val result = event.hasDaysToNow()

        assertEquals(3, result)
    }

    @Test
    fun equalsAndHashCodeMatchForIdenticalEvents() {
        val referenceDate = Date(1_700_000_000_000)
        val first = Event(id = 1, title = "Event", date = referenceDate, colorIndex = 2, iconResId = 12)
        val second = Event(id = 1, title = "Event", date = referenceDate, colorIndex = 2, iconResId = 12)

        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
    }

    @Test
    fun copyCreatesDistinctInstanceWithUpdatedFields() {
        val referenceDate = Date(1_700_000_000_000)
        val original = Event(id = 1, title = "Original", date = referenceDate, colorIndex = 3, iconResId = 14)

        val copy = original.copy(title = "Copy", colorIndex = 5)

        assertNotSame(original, copy)
        assertEquals("Copy", copy.title)
        assertEquals(5, copy.colorIndex)
        assertNotEquals(original.title, copy.title)
        assertEquals(original.date, copy.date)
    }
}
