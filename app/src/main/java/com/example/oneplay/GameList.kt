package com.example.oneplay

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import `in`.oneplay.sdk.GameLaunchSession
import `in`.oneplay.sdk.InputData
import `in`.oneplay.sdk.OnePlayResponseData
import `in`.oneplay.sdk.OneplayGameFactory
import `in`.oneplay.sdk.OneplayGameSessionListener
import org.json.JSONObject

class GameList : AppCompatActivity(), OneplayGameSessionListener {
    private var session: GameLaunchSession? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        OneplayGameFactory.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    OneplayGameList { gameId, listener ->
                        val userId = intent.getStringExtra("userId") ?: "default"
                        val token = intent.getStringExtra("token") ?: "default"
                        val partnerId = intent.getStringExtra("partner") ?: "default"
                        val oplayId = intent.getStringExtra("oplayId") ?: "default"

                        Toast.makeText(this, "Starting $gameId", Toast.LENGTH_SHORT).show()
                        start_game_api(gameId, userId, token, partnerId, oplayId)
                        listener(true, "$gameId launched successfully")
                    }
                }
            }
        }
    }


    fun start_game_api(
        gameId: String,
        userId: String,
        sessionToken: String,
        partner: String,
        oplayId: String,
    ) {
        val isTv = DeviceMockManager.isTvMode(this)
        val payloadDevice = DeviceMockManager.getEffectivePayloadDevice(this)
        val resolution = DeviceMockManager.getEffectiveResolution(this)

        val jsonObj = JSONObject().apply {
            put("resolution", resolution)
            put("is_vsync_enabled", true)
            put("fps", 60)
            put("bitrate", 10000)
            put("show_stats", false)
            put("fullscreen", true)
            put("onscreen_controls", !isTv)
            put("audio_type", "stereo")
            put("stream_codec", "forceh265")
            put("video_decoder_selection", "auto")
            put("device", payloadDevice)
            put("store",
                if (gameId == "accessonespacecloudworkstationplatformbyoneplayforusersofoneplay") "oneplay" else "steam"
            )
        }

        val sdkContext = OneplayGameFactory.getSdkContext()

        if (sdkContext != null) {
            session = OneplayGameFactory.createOnePlaySession(applicationContext, this)

            val inputData = InputData(
                partner,
                gameId,
                jsonObj.toString(),
                "1.0.0",
                applicationContext.packageName
            ).apply {
                if (userId.isNotEmpty()) {
                    onePlayUserId = userId
                    onePlayAuthToken = sessionToken
                } else {
                    partnerUserAuthToken = sessionToken
                }
                forceStart = true
                isKbmModeEnabled = true
                shooterControlsEnabled = true
               /* enableSystemKeyboard = false
                enableOnscreenKeyboard = true*/
            }

            session?.setInputData(inputData)
            Toast.makeText(applicationContext, "Game session started ($payloadDevice).", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(applicationContext, "DK context is null.", Toast.LENGTH_LONG).show()
        }

        val intent = Intent(this, GameList::class.java)
        intent.putExtra("gameId", gameId)
        intent.putExtra("userId", userId)
        intent.putExtra("partner", partner)
        intent.putExtra("sessionToken", sessionToken)
        intent.putExtra("oplayId", oplayId)
        startActivity(intent)
    }

    override fun sendEvent(onePlayResponseData: OnePlayResponseData) {
        when {
            onePlayResponseData.code in 400..599 -> handleError(onePlayResponseData.message)
            onePlayResponseData.code == 1000 && onePlayResponseData.isProgressed == true ->
                handleProgress(onePlayResponseData.percentage)
            onePlayResponseData.code == 1001 -> handleGameConnected()
            onePlayResponseData.code == 1002 -> handleGameDisconnected()
            onePlayResponseData.code == 1003 -> handleGameTerminated()
            onePlayResponseData.code == 801 -> handleQueue(onePlayResponseData.percentage, onePlayResponseData.message)
            else -> {
                if (onePlayResponseData.code != 1000 && onePlayResponseData.code != 1001) {
                    handleError(onePlayResponseData.message ?: "Connection error")
                }
            }
        }
    }

    private fun handleGameTerminated() {
        runOnUiThread {
            Toast.makeText(this, "Game Terminated", Toast.LENGTH_SHORT).show()
            session?.terminateOnePlaySession()
        }
    }

    private fun handleProgress(percentage: Int) {
        runOnUiThread {
            Toast.makeText(this, "Loading.. $percentage%", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleQueue(percentage: Any, message: Any) {
        runOnUiThread {
            Toast.makeText(this, "Queue ahead $percentage user", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleGameDisconnected() {
        runOnUiThread {
            Toast.makeText(this, "Game Disconnected due to low network.", Toast.LENGTH_LONG).show()
            session?.terminateOnePlaySession()
        }
    }

    private fun handleGameConnected() {
        runOnUiThread {
            Toast.makeText(this, "Game Connected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleError(error: String?) {
        runOnUiThread {
            Toast.makeText(this, "Game Error: ${error ?: "Network timeout"}", Toast.LENGTH_LONG).show()
            session?.terminateOnePlaySession()
        }
    }
}
