package com.example.listadetarefas

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.provider.Settings
import android.widget.Button
import android.widget.ListView
import android.widget.ArrayAdapter
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var audioManager: AudioManager
    private lateinit var audioHelper: AudioHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioHelper = AudioHelper(this)
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        // Lista de funcionalidades do app
        val listView = findViewById<ListView>(R.id.listView)
        val items = listOf(
            "Leitura de mensagens em voz alta",
            "Notificações por áudio",
            "Alertas de segurança",
            "Instruções de voz"
        )
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)

        // Botão para conectar Bluetooth
        val btnBluetooth = findViewById<Button>(R.id.btnBluetooth)
        btnBluetooth.setOnClickListener {
            val isSpeaker = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
            val isBluetooth = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

            when {
                isBluetooth -> Toast.makeText(this, "Fone Bluetooth conectado!", Toast.LENGTH_SHORT).show()
                isSpeaker -> Toast.makeText(this, "Usando alto-falante integrado", Toast.LENGTH_SHORT).show()
                else -> abrirConfigBluetooth()
            }
        }

        // Detecção dinâmica de dispositivos de áudio
        audioManager.registerAudioDeviceCallback(object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                if (audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(applicationContext, "Fone Bluetooth conectado!", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                if (!audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(applicationContext, "Fone Bluetooth desconectado", Toast.LENGTH_SHORT).show()
                }
            }
        }, null)
    }

    private fun abrirConfigBluetooth() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
            putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1)
        }
        startActivity(intent)
    }
}