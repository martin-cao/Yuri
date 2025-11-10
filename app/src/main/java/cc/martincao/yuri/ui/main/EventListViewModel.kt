package cc.martincao.yuri.ui.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cc.martincao.yuri.data.AppDatabase
import cc.martincao.yuri.model.Event
import cc.martincao.yuri.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EventListUiState(
	val events: List<Event> = emptyList(),
	val selectedEvent: Event? = null
)

class EventListViewModel(
	private val repository: EventRepository
) : ViewModel() {

	private val selectedEvent = MutableStateFlow<Event?>(null)

	val uiState: StateFlow<EventListUiState> = combine(
		repository.getAllEvents(),
		selectedEvent
	) { events, currentSelection ->
		EventListUiState(events, currentSelection)
	}.stateIn(
		scope = viewModelScope,
		started = SharingStarted.WhileSubscribed(5_000),
		initialValue = EventListUiState()
	)

	fun selectEvent(id: Long) {
		viewModelScope.launch {
			selectedEvent.value = repository.getEventById(id)
		}
	}

	fun clearSelection() {
		selectedEvent.value = null
	}

	fun addEvent(event: Event) {
		viewModelScope.launch {
			repository.addEvent(event)
		}
	}

	fun updateEvent(event: Event) {
		viewModelScope.launch {
			repository.updateEvent(event)
		}
	}

	fun deleteEvent(event: Event) {
		viewModelScope.launch {
			repository.deleteEvent(event)
			if (selectedEvent.value?.id == event.id) {
				selectedEvent.value = null
			}
		}
	}

	companion object {
		fun provideFactory(context: Context): ViewModelProvider.Factory {
			return object : ViewModelProvider.Factory {
				override fun <T : ViewModel> create(modelClass: Class<T>): T {
					if (modelClass.isAssignableFrom(EventListViewModel::class.java)) {
						val database = AppDatabase.getInstance(context.applicationContext)
						val repository = EventRepository(database.eventDao())
						@Suppress("UNCHECKED_CAST")
						return EventListViewModel(repository) as T
					}
					throw IllegalArgumentException("Unknown ViewModel class ${'$'}modelClass")
				}
			}
		}
	}
}