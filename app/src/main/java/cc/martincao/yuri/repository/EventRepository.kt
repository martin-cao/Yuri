package cc.martincao.yuri.repository

import cc.martincao.yuri.data.EventDao
import cc.martincao.yuri.data.EventEntity
import cc.martincao.yuri.model.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class EventRepository(
    private val eventDao: EventDao
) {
    // TODO: 使用了 Kotlin Flow 的 map 扩展函数，这是一个现代的异步数据流处理方式。
    fun getAllEvents(): Flow<List<Event>> {
        return eventDao.getAllEvents().map { entities ->
            entities.map { entity ->
                entity.toModel()
            }
        }
    }

    suspend fun getEventById(id: Long): Event? {
        val eventEntity = eventDao.getEventById(id)
        if (eventEntity != null) {
            return eventEntity.toModel()
        }
        return null
    }


    suspend fun addEvent(event: Event) {
        eventDao.insertEvent(event.toEntity())
    }

    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(event.toEntity())
    }

    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(event.toEntity())
    }
}

// TODO: 使用了 Kotlin 的扩展函数，这允许我们在不继承类的情况下为类添加新功能。
private val systemZoneId: ZoneId = ZoneId.systemDefault()

private fun EventEntity.toModel(): Event {
    val event = Event()
    event.id = this.id
    event.title = this.title
    val parsedDate = this.date.toLongOrNull()?.let { timestamp ->
        Instant.ofEpochMilli(timestamp).atZone(systemZoneId).toLocalDate()
    } ?: runCatching {
        LocalDate.parse(this.date)
    }.getOrElse {
        LocalDate.ofEpochDay(0)
    }
    event.date = parsedDate
    event.colorIndex = this.colorIndex
    event.iconResId = this.iconResId
    return event
}

// TODO: 使用了 Kotlin 的扩展函数。
private fun Event.toEntity(): EventEntity {
    return EventEntity(
        id = this.id,
        title = this.title,
        date = this.date.atStartOfDay(systemZoneId).toInstant().toEpochMilli().toString(),
        colorIndex = this.colorIndex,
        iconResId = this.iconResId
    )
}
