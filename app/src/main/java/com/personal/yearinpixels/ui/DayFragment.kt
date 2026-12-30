package com.personal.yearinpixels.ui

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.personal.yearinpixels.R
import com.personal.yearinpixels.databinding.FragmentDayBinding
import com.personal.yearinpixels.databinding.ItemMoodBinding
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Moods

/** One day: pick its color, add a few words about why. Saves as you go. */
class DayFragment : Fragment() {

    private var _binding: FragmentDayBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DayViewModel by viewModels()

    private lateinit var date: String
    private var mood = 0
    private var savedNote = ""
    private var loaded = false
    private var future = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        date = arguments?.getString("date") ?: Dates.today()
        future = date > Dates.today()
        loaded = false

        binding.tvDate.text = Dates.longDate(date)
        binding.tvWhen.text = Dates.relative(requireContext(), date)
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        chips().forEachIndexed { index, chip ->
            val value = index + 1
            ViewCompat.setBackgroundTintList(chip.flChip, ColorStateList.valueOf(Moods.color(requireContext(), value)))
            chip.ivCheck.imageTintList = ColorStateList.valueOf(Moods.checkColor(requireContext(), value))
            chip.tvLabel.setText(Moods.nameRes[value])
            chip.root.isEnabled = !future
            chip.root.alpha = if (future) 0.35f else 1f
            chip.root.setOnClickListener {
                mood = value
                render()
                persist()
            }
        }

        binding.etNote.isEnabled = !future
        binding.etNote.doAfterTextChanged { renderHint() }
        binding.btnClear.setOnClickListener {
            viewModel.clear(date)
            mood = 0
            savedNote = ""
            binding.etNote.setText("")
            render()
        }

        viewModel.entry(date).observe(viewLifecycleOwner) { entry ->
            mood = entry?.mood ?: 0
            savedNote = entry?.note ?: ""
            if (!loaded) {   // fill the note once, then leave what the person types alone
                loaded = true
                binding.etNote.setText(savedNote)
            }
            render()
        }
        render()
    }

    override fun onPause() {
        super.onPause()
        if (mood != 0 && note() != savedNote) persist()   // keep a note typed after the color was picked
    }

    private fun chips(): List<ItemMoodBinding> =
        listOf(binding.mood1, binding.mood2, binding.mood3, binding.mood4, binding.mood5)

    private fun note(): String = binding.etNote.text?.toString()?.trim().orEmpty()

    private fun persist() {
        if (mood == 0 || future) return
        savedNote = note()
        viewModel.save(date, mood, savedNote)
    }

    private fun render() {
        chips().forEachIndexed { index, chip ->
            val picked = mood == index + 1
            chip.ivCheck.visibility = if (picked) View.VISIBLE else View.INVISIBLE
            chip.tvLabel.setTypeface(null, if (picked) Typeface.BOLD else Typeface.NORMAL)
            chip.tvLabel.setTextColor(
                ContextCompat.getColor(requireContext(), if (picked) R.color.text_primary else R.color.text_secondary)
            )
            chip.root.contentDescription =
                Moods.name(requireContext(), index + 1) + if (picked) ", " + getString(R.string.picked) else ""
        }
        binding.btnClear.visibility = if (mood != 0) View.VISIBLE else View.INVISIBLE
        renderHint()
    }

    private fun renderHint() {
        binding.tvHint.setText(
            when {
                future -> R.string.hint_future
                mood == 0 && note().isNotEmpty() -> R.string.hint_pick_for_note
                mood == 0 -> R.string.hint_pick
                else -> R.string.hint_saved
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
