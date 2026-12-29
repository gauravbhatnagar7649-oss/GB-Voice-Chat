package com.gb.voicechat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.callback.IZegoEventHandler
import im.zego.zegoexpress.callback.IZegoRoomLoginCallback
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.entity.ZegoRoomConfig
import im.zego.zegoexpress.entity.ZegoUser

class MainActivity : ComponentActivity() {
    companion object {
        private const val APP_ID: Long = 415336157L
        private const val APP_SIGN = BuildConfig.APP_SIGN
    }

    private lateinit var roomInput: EditText
    private lateinit var joinButton: Button
    private lateinit var muteButton: Button
    private lateinit var statusView: TextView
    private var roomJoined = false
    private var muted = false
    private var engineCreated = false

    private val microphonePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) joinRoom() else statusView.text = "Microphone permission is required."
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        roomInput = findViewById(R.id.roomInput)
        joinButton = findViewById(R.id.joinButton)
        muteButton = findViewById(R.id.muteButton)
        statusView = findViewById(R.id.statusView)

        joinButton.setOnClickListener {
            if (roomJoined) leaveRoom() else requestPermissionAndJoin()
        }
        muteButton.setOnClickListener {
            if (!roomJoined) return@setOnClickListener
            try {
                muted = !muted
                ZegoExpressEngine.getEngine()?.muteMicrophone(muted)
                muteButton.text = if (muted) "Unmute" else "Mute"
            } catch (error: Throwable) {
                muted = !muted
                statusView.text = "Microphone control failed."
            }
        }
    }

    private fun requestPermissionAndJoin() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            joinRoom()
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun joinRoom() {
        val roomId = roomInput.text.toString().trim()
        if (roomId.length < 3) {
            statusView.text = "Enter a room name with at least 3 characters."
            return
        }

        if (APP_SIGN.isBlank()) {
            statusView.text = "App sign is not configured."
            return
        }

        try {
            if (!engineCreated) {
                ZegoExpressEngine.createEngine(
                    APP_ID,
                    APP_SIGN,
                    true,
                    ZegoScenario.COMMUNICATION,
                    application,
                    object : IZegoEventHandler() {},
                )
                engineCreated = ZegoExpressEngine.getEngine() != null
            }
            if (!engineCreated) {
                statusView.text = "Voice engine could not be started."
                return
            }
        } catch (error: Throwable) {
            engineCreated = false
            statusView.text = "Voice engine could not be started."
            return
        }

        val model = Build.MODEL.replace(Regex("[^A-Za-z0-9_]"), "_")
        val userId = "GB-$model-${System.currentTimeMillis() % 100000}"
        try {
            ZegoExpressEngine.getEngine()?.loginRoom(
                roomId,
                ZegoUser(userId, "Guest"),
                ZegoRoomConfig(),
                IZegoRoomLoginCallback { errorCode, _ ->
                    runOnUiThread {
                        if (errorCode == 0) {
                            roomJoined = true
                            ZegoExpressEngine.getEngine()?.muteMicrophone(false)
                            ZegoExpressEngine.getEngine()?.enableCamera(false)
                            joinButton.text = "Leave Room"
                            muteButton.isEnabled = true
                            muteButton.text = "Mute"
                            muted = false
                            statusView.text = "Connected to room: $roomId"
                        } else {
                            statusView.text = "Unable to join room (error $errorCode)."
                        }
                    }
                },
            )
        } catch (error: Throwable) {
            statusView.text = "Unable to join room."
            return
        }
        statusView.text = "Joining $roomId..."
    }

    private fun leaveRoom() {
        try {
            ZegoExpressEngine.getEngine()?.logoutRoom()
        } catch (_: Throwable) {
            // The UI can remain usable even if SDK teardown fails.
        } finally {
            roomJoined = false
            muteButton.isEnabled = false
            joinButton.text = "Join Room"
            statusView.text = "Disconnected"
        }
    }

    override fun onDestroy() {
        try {
            if (roomJoined) ZegoExpressEngine.getEngine()?.logoutRoom()
            if (engineCreated) ZegoExpressEngine.destroyEngine(null)
        } catch (_: Throwable) {
            // Do not crash process teardown if the native SDK is unavailable.
        }
        super.onDestroy()
    }
}
