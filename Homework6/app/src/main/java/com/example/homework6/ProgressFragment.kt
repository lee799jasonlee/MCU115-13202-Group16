package com.example.homework6

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class ProgressFragment : Fragment(R.layout.frag_progress) {
    private val viewModel: WorkViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val progressBar = view.findViewById<ProgressBar>(R.id.circularProgressBar)
        val tvPercentage = view.findViewById<TextView>(R.id.tvPercentage)
        val tvStatus = view.findViewById<TextView>(R.id.tvProgressStatus)

        viewModel.progress.observe(viewLifecycleOwner) { value ->
            progressBar.progress = value
            tvPercentage.text = "$value%"
        }

        viewModel.progressStatus.observe(viewLifecycleOwner) { status ->
            tvStatus.text = status
        }
    }
}