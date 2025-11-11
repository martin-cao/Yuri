package cc.martincao.yuri.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import cc.martincao.yuri.databinding.FragmentEventListBinding
import cc.martincao.yuri.R
import cc.martincao.yuri.model.Event
import cc.martincao.yuri.ui.detail.EventDetailFragment
import com.google.android.material.transition.MaterialSharedAxis
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class EventListFragment : Fragment() {

    private val viewModel: EventListViewModel by lazy {
        ViewModelProvider(
            this,
            EventListViewModel.provideFactory(requireContext())
        )[EventListViewModel::class.java]
    }

    private var binding: FragmentEventListBinding? = null
    private val eventAdapter by lazy {
        EventAdapter(
            onItemClick = { event ->
                viewModel.selectEvent(event.id)
                navigateToDetail(event.id)
            },
            onItemLongPress = { event, anchor ->
                showEventContextMenu(anchor, event)
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Use binding safely to configure views and lifecycle-aware collectors.
        binding?.let { binding ->
            binding.recyclerviewEventList.apply {
                layoutManager = LinearLayoutManager(requireContext())
                adapter = eventAdapter
            }

            binding.buttonCreateEvent.setOnClickListener {
                viewModel.clearSelection()
                navigateToDetail(null)
            }

            viewLifecycleOwner.lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.uiState.collectLatest { state ->
                        eventAdapter.submitList(state.events)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    private fun navigateToDetail(eventId: Long?) {
        val fragment = EventDetailFragment().apply {
            arguments = Bundle().apply {
                eventId?.let { putLong(EventDetailFragment.EVENT_ID_KEY, it) }
            }
        }
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container_view, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showEventContextMenu(anchor: View, event: Event) {
        PopupMenu(requireContext(), anchor).apply {
            menu.add(Menu.NONE, MENU_ID_DELETE, Menu.NONE, getString(R.string.action_delete))
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_ID_DELETE -> {
                        viewModel.deleteEvent(event)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    companion object {
        private const val MENU_ID_DELETE = 1
    }
}