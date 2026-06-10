package com.example.listadetarefas

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var audioHelper: AudioHelper
    private lateinit var audioManager: AudioManager
    private lateinit var listView: ListView
    private lateinit var btnCheckAudio: Button
    private val audioStatusList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            updateAudioStatus()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            updateAudioStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioHelper = AudioHelper(this)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        listView = findViewById(R.id.listView)
        btnCheckAudio = findViewById(R.id.btnCheckAudio)

        // Usando layout nativo do Android para garantir que abra
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, audioStatusList)
        listView.adapter = adapter

        btnCheckAudio.setOnClickListener {
            updateAudioStatus()
            
            if (audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) || 
                audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                playSuccessSound()
            } else {
                Toast.makeText(this, "Conecte áudio Bluetooth", Toast.LENGTH_SHORT).show()
                openBluetoothSettings()
            }
        }

        updateAudioStatus()
    }

    override fun onResume() {
        super.onResume()
        // Registra o callback no resume para garantir detecção
        audioManager.registerAudioDeviceCallback(audioDeviceCallback, null)
        updateAudioStatus()
    }

    override fun onPause() {
        super.onPause()
        audioManager.unregisterAudioDeviceCallback(audioDeviceCallback)
    }

    private fun updateAudioStatus() {
        runOnUiThread {
            audioStatusList.clear()
            val isSpeaker = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
            val isBt = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

            audioStatusList.add("Alto-falante: ${if (isSpeaker) "Disponível" else "N/A"}")
            audioStatusList.add("Bluetooth: ${if (isBt) "Conectado" else "Desconectado"}")
            adapter.notifyDataSetChanged()
        }
    }

    private fun playSuccessSound() {
        try {
            MediaPlayer.create(this, Settings.System.DEFAULT_NOTIFICATION_URI)?.start()
        } catch (e: Exception) {}
    }

    private fun openBluetoothSettings() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao abrir ajustes", Toast.LENGTH_SHORT).show()
        }
    }
}