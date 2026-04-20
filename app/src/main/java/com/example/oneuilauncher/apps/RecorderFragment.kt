package com.example.oneuilauncher.apps

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Chronometer
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.oneuilauncher.R
import com.example.oneuilauncher.databinding.FragmentRecorderBinding
import java.io.File
import java.io.IOException

class RecorderFragment : Fragment() {

    private var _binding: FragmentRecorderBinding? = null
    private val binding get() = _binding!!
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false
    private var fileName: String = ""
    private var chronometer: Chronometer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecorderBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun stopRecording() {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        isRecording = false
        binding.btnRecord.background.setTint(0xFFFF3B30.toInt()) // Red
        binding.timerText.text = "Saved"
        loadRecordings()
    }

    private fun loadRecordings() {
        val dir = requireContext().externalCacheDir
        val files = dir?.listFiles { _, name -> name.endsWith(".3gp") }?.toList() ?: emptyList()
        
        binding.recordingsList.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        binding.recordingsList.adapter = RecordingAdapter(files) { file ->
            playRecording(file)
        }
    }

    private fun playRecording(file: File) {
        val mediaPlayer = android.media.MediaPlayer().apply {
            setDataSource(file.absolutePath)
            prepare()
            start()
        }
        Toast.makeText(context, "Playing: ${file.name}", Toast.LENGTH_SHORT).show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        fileName = "${requireContext().externalCacheDir?.absolutePath}/audiorecordtest_${System.currentTimeMillis()}.3gp"

        binding.btnRecord.setOnClickListener {
            if (isRecording) {
                stopRecording()
            } else {
                if (checkPermission()) {
                    fileName = "${requireContext().externalCacheDir?.absolutePath}/Recording_${System.currentTimeMillis()}.3gp"
                    startRecording()
                } else {
                    Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnList.setOnClickListener {
            if (binding.recordingsList.visibility == View.VISIBLE) {
                binding.recordingsList.visibility = View.GONE
            } else {
                binding.recordingsList.visibility = View.VISIBLE
                loadRecordings()
            }
        }
    }

    class RecordingAdapter(private val files: List<File>, private val onClick: (File) -> Unit) : 
        androidx.recyclerview.widget.RecyclerView.Adapter<RecordingAdapter.ViewHolder>() {
        
        class ViewHolder(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
            val name: android.widget.TextView = view.findViewById(R.id.recordingName)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recording, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val file = files[position]
            holder.name.text = file.name
            holder.itemView.setOnClickListener { onClick(file) }
        }

        override fun getItemCount() = files.size
    }

    private fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    private fun startRecording() {
        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(requireContext())
        } else {
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setOutputFile(fileName)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            try {
                prepare()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            start()
        }

        isRecording = true
        binding.btnRecord.background.setTint(0xFF000000.toInt()) // Change color to indicate stop
        binding.timerText.text = "Recording..."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (isRecording) {
            stopRecording()
        }
        _binding = null
    }
}
