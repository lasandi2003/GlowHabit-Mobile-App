package com.example.GlowHabbit.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import com.example.GlowHabbit.databinding.SheetMoodEmojiBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class MoodEmojiSheet(private val onPick: (String) -> Unit) : BottomSheetDialogFragment() {

    private var _binding: SheetMoodEmojiBinding? = null
    private val binding get() = _binding!!

    private val emojis = listOf("😞","😐","🙂","😊","😄","🤩","😴","😤","😡","😭")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetMoodEmojiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(v: View, savedInstanceState: Bundle?) {
        binding.grid.columnCount = 5
        emojis.forEach { e ->
            val tv = TextView(requireContext()).apply {
                text = e
                textSize = 28f
                setPadding(24, 24, 24, 24)
                setOnClickListener {
                    onPick(e)
                    dismiss()
                }
            }
            val lp = GridLayout.LayoutParams().apply { width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f) }
            binding.grid.addView(tv, lp)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
