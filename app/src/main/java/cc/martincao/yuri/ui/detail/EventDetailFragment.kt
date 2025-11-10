package cc.martincao.yuri.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.util.TypedValue
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.annotation.AttrRes
import androidx.annotation.DrawableRes
import cc.martincao.yuri.R
import cc.martincao.yuri.databinding.FragmentEventDetailBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.transition.MaterialSharedAxis
import com.google.android.material.card.MaterialCardView
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.google.android.material.button.MaterialButton

class EventDetailFragment : Fragment() {

    private val eventId: Long? by lazy {
        arguments?.getLong(EVENT_ID_KEY, -1L)?.takeIf { it > 0 }
    }

    private val viewModel: EventDetailViewModel by lazy {
        ViewModelProvider(
            this,
            EventDetailViewModel.provideFactory(requireContext(), eventId)
        )[EventDetailViewModel::class.java]
    }

    private var binding: FragmentEventDetailBinding? = null
    private var lastUiState: EventDetailUiState? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEventDetailBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding?.let { binding ->
            binding.edittextDetailTitle.doOnTextChanged { text, _, _, _ ->
                viewModel.updateTitle(text?.toString().orEmpty())
            }
            binding.edittextDetailDate.setOnClickListener { showDatePicker() }
            binding.edittextDetailIcon.setOnClickListener { showIconPicker() }
            binding.root.findViewWithTag<MaterialButton>(SAVE_BUTTON_TAG)?.setOnClickListener {
                viewModel.saveEvent()
            }
            binding.detailToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (isChecked) {
                    val isCountdown = checkedId == R.id.button_detail_countdown
                    viewModel.updateMode(isCountdown)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->
                    lastUiState = state
                    binding?.let { binding ->
                        val titleCurrent = binding.edittextDetailTitle.text.toString()
                        if (titleCurrent != state.title) {
                            binding.edittextDetailTitle.setText(state.title)
                            binding.edittextDetailTitle.setSelection(binding.edittextDetailTitle.text.length)
                        }

                        val dateText = formatDate(state.dateMillis)
                        if (binding.edittextDetailDate.text.toString() != dateText) {
                            binding.edittextDetailDate.setText(dateText)
                        }

                        val iconOption = findIconOption(state.iconResId) ?: ICON_OPTIONS.first()
                        applyIconSelection(iconOption, binding)
                        applyCardColor(state.colorIndex, binding)

                        val expectedCheckedId = if (state.isCountdown) {
                            R.id.button_detail_countdown
                        } else {
                            R.id.button_detail_count
                        }
                        if (binding.detailToggleGroup.checkedButtonId != expectedCheckedId) {
                            binding.detailToggleGroup.check(expectedCheckedId)
                        }
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        EventDetailEvent.Saved -> parentFragmentManager.popBackStack()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.detail_date))
            .setSelection(lastUiState?.dateMillis ?: System.currentTimeMillis())
            .setCalendarConstraints(buildConstraints())
            .build()
        picker.addOnPositiveButtonClickListener { selection ->
            if (selection != null) {
                viewModel.updateDate(selection)
            }
        }
        picker.show(parentFragmentManager, DATE_PICKER_TAG)
    }

    private fun buildConstraints(): CalendarConstraints {
        val countdown = lastUiState?.isCountdown ?: true
        val todayUtc = MaterialDatePicker.todayInUtcMilliseconds()
        val builder = CalendarConstraints.Builder()
        val validator = if (countdown) {
            DateValidatorPointForward.now()
        } else {
            DateValidatorPointBackward.now()
        }
        builder.setValidator(validator)
        if (countdown) {
            builder.setStart(todayUtc)
        } else {
            builder.setEnd(todayUtc)
        }
        return builder.build()
    }

    private fun showIconPicker() {
    val labels = ICON_OPTIONS.map { it.label }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.detail_icon)
            .setItems(labels) { _, index ->
                val option = ICON_OPTIONS[index]
                viewModel.updateIcon(option.iconRes)
                binding?.let { applyIconSelection(option, it) }
            }
            .show()
    }

    private fun applyIconSelection(option: IconOption, binding: FragmentEventDetailBinding) {
    binding.edittextDetailIcon.setText(option.label)
        val start = ContextCompat.getDrawable(requireContext(), option.iconRes)
        binding.edittextDetailIcon.setCompoundDrawablesWithIntrinsicBounds(start, null, null, null)
        applyCardColor(option.colorIndex, binding)
    }

    private fun formatDate(millis: Long): String {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))
    }

    private fun applyCardColor(colorIndex: Int, binding: FragmentEventDetailBinding) {
        val attr = colorAttrForIndex(colorIndex)
        val cardView = (binding.detailContainer.parent as? MaterialCardView)
        val color = resolveThemeColor(cardView ?: binding.root, attr)
        cardView?.setCardBackgroundColor(color)
    }

    @AttrRes
    private fun colorAttrForIndex(colorIndex: Int): Int {
        return when (colorIndex) {
            2 -> R.attr.cardViewColor2
            3 -> R.attr.cardViewColor3
            else -> R.attr.cardViewColor1
        }
    }

    private fun resolveThemeColor(targetView: View, @AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        val theme = targetView.context.theme
        val resolved = theme.resolveAttribute(attr, typedValue, true)
        if (!resolved) {
            return ContextCompat.getColor(targetView.context, android.R.color.transparent)
        }
        return if (typedValue.resourceId != 0) {
            ContextCompat.getColor(targetView.context, typedValue.resourceId)
        } else {
            typedValue.data
        }
    }

    private fun findIconOption(iconRes: Int): IconOption? {
        return ICON_OPTIONS.firstOrNull { it.iconRes == iconRes }
    }

    private data class IconOption(
        @DrawableRes val iconRes: Int,
        val label: String,
        val colorIndex: Int
    )

    companion object {
        private const val DATE_PICKER_TAG = "event_date_picker"
        const val EVENT_ID_KEY = "event_id"
        private const val SAVE_BUTTON_TAG = "detail_save_button"
        private val ICON_OPTIONS = listOf(
            IconOption(R.drawable.event_24px, "Event icon", 1),
            IconOption(R.drawable.alarm_24px, "Alarm icon", 2),
            IconOption(R.drawable.label_24px, "Label icon", 3)
        )
    }
}