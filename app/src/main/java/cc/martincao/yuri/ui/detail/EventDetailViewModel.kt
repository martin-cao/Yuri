package cc.martincao.yuri.ui.detail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cc.martincao.yuri.R
import cc.martincao.yuri.data.AppDatabase
import cc.martincao.yuri.model.Event
import cc.martincao.yuri.repository.EventRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val DEFAULT_COLOR_INDEX = 1
private const val COLOR_INDEX_EVENT = 1
private const val COLOR_INDEX_ALARM = 2
private const val COLOR_INDEX_LABEL = 3
private val DEFAULT_ICON_RES = R.drawable.event_24px

data class EventDetailUiState(
    val isNew: Boolean,
    val title: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val iconResId: Int = DEFAULT_ICON_RES,
    val colorIndex: Int = DEFAULT_COLOR_INDEX,
    val isCountdown: Boolean = true
)

sealed interface EventDetailEvent {
    data object Saved : EventDetailEvent
}

class EventDetailViewModel(
    private val repository: EventRepository,
    private val eventId: Long?
) : ViewModel() {

    private val systemZone: ZoneId = ZoneId.systemDefault()

    private val _uiState = MutableStateFlow(EventDetailUiState(isNew = eventId == null))
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<EventDetailEvent>()
    val events: SharedFlow<EventDetailEvent> = _events.asSharedFlow()

    init {
        if (eventId != null) {
            viewModelScope.launch {
                val stored = repository.getEventById(eventId)
                if (stored != null) {
                    _uiState.update { state ->
                        val storedMillis = stored.date.toEpochMillis()
                        val today = LocalDate.now(systemZone)
                        val countdown = !stored.date.isBefore(today)
                        state.copy(
                            title = stored.title,
                            dateMillis = storedMillis,
                            iconResId = stored.iconResId,
                            colorIndex = stored.colorIndex,
                            isCountdown = countdown
                        )
                    }
                } else {
                    _uiState.update { state -> state.copy(isNew = true) }
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDate(millis: Long) {
        _uiState.update { state ->
            state.copy(dateMillis = ensureDateForMode(millis, state.isCountdown))
        }
    }

    fun updateIcon(iconResId: Int) {
        _uiState.update {
            it.copy(
                iconResId = iconResId,
                colorIndex = colorIndexForIcon(iconResId)
            )
        }
    }

    fun updateMode(isCountdown: Boolean) {
        _uiState.update { state ->
            state.copy(
                isCountdown = isCountdown,
                dateMillis = ensureDateForMode(state.dateMillis, isCountdown)
            )
        }
    }

    fun saveEvent() {
        viewModelScope.launch {
            val state = _uiState.value
            val eventIdForSave = if (state.isNew) 0 else eventId ?: 0
            val event = Event(
                id = eventIdForSave,
                title = state.title,
                date = millisToLocalDate(state.dateMillis),
                colorIndex = state.colorIndex,
                iconResId = state.iconResId
            )
            if (state.isNew) {
                repository.addEvent(event)
            } else {
                repository.updateEvent(event)
            }
            _events.emit(EventDetailEvent.Saved)
        }
    }

    private fun colorIndexForIcon(iconResId: Int): Int {
        return when (iconResId) {
            R.drawable.event_24px -> COLOR_INDEX_EVENT
            R.drawable.alarm_24px -> COLOR_INDEX_ALARM
            R.drawable.label_24px -> COLOR_INDEX_LABEL
            else -> DEFAULT_COLOR_INDEX
        }
    }

    private fun ensureDateForMode(millis: Long, isCountdown: Boolean): Long {
        val now = System.currentTimeMillis()
        return when {
            isCountdown && millis < now -> now
            !isCountdown && millis > now -> now
            else -> millis
        }
    }

    private fun millisToLocalDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis)
            .atZone(systemZone)
            .toLocalDate()
    }

    private fun LocalDate.toEpochMillis(): Long {
        return atStartOfDay(systemZone).toInstant().toEpochMilli()
    }

    companion object {
        fun provideFactory(context: Context, eventId: Long?): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(EventDetailViewModel::class.java)) {
                        val database = AppDatabase.getInstance(context.applicationContext)
                        val repository = EventRepository(database.eventDao())
                        @Suppress("UNCHECKED_CAST")
                        return EventDetailViewModel(repository, eventId) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class $modelClass")
                }
            }
        }
    }
}
