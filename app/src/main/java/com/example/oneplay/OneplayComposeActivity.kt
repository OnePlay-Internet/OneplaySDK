package com.example.oneplay

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.oneplay.ui.theme.OneplayTheme
import `in`.oneplay.sdk.GameLaunchSession
import `in`.oneplay.sdk.InputData
import `in`.oneplay.sdk.OnePlayResponseData
import `in`.oneplay.sdk.OneplayGameFactory
import `in`.oneplay.sdk.OneplayGameSessionListener
import org.json.JSONObject
import java.util.Locale

class OneplayComposeActivity : AppCompatActivity(), OneplayGameSessionListener {
    private var session: GameLaunchSession? = null
    var sdkContext: Context? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DeviceMockManager.init(applicationContext)
        OneplayGameFactory.initialize(applicationContext)
        sdkContext = OneplayGameFactory.getSdkContext()
        if (sdkContext != null) {
            session = OneplayGameFactory.createOnePlaySession(applicationContext, this)
        }

        // On TV or Leanback devices, lock to landscape automatically
        if (DeviceMockManager.isTvMode(this)) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }

        enableEdgeToEdge()
        setContent {
            OneplayTheme {
                OneplayScreen(
                    onMockChanged = { mockType ->
                        when (mockType) {
                            MockDeviceType.TV, MockDeviceType.AUTOMOTIVE -> {
                                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            }
                            MockDeviceType.MOBILE -> {
                                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            }
                            MockDeviceType.AUTO -> {
                                requestedOrientation = if (DeviceMockManager.isTvMode(this)) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                }
                            }
                        }
                    },
                    onStartGameClick = { gameId, userId, token, partnerId, oplayId, selectedStore, onResult ->
                        if (gameId.isNotEmpty()) {
                            start_game_api(gameId, userId, token, partnerId, oplayId, selectedStore)
                        } else {
                            start_game_api(
                                "accessonespacecloudworkstationplatformbyoneplayforusersofoneplay",
                                userId,
                                token,
                                partnerId,
                                oplayId,
                                selectedStore
                            )
                        }
                    },
                    onTerminateGameClick = {
                        session?.terminateOnePlaySession()
                    }
                )
            }
        }
    }

    fun start_game_api(
        gameId: String,
        userId: String,
        sessionToken: String,
        partner: String,
        oplayId: String,
        selectedStore: String
    ) {
        val isTv = DeviceMockManager.isTvMode(this)
        val payloadDevice = DeviceMockManager.getEffectivePayloadDevice(this)
        val resolution = DeviceMockManager.getEffectiveResolution(this)

        val jsonObj = JSONObject().apply {
            put("resolution", resolution)
            put("is_vsync_enabled", true)
            put("fps", 60)
            put("bitrate", 10000)
            put("show_stats", true)
            put("fullscreen", true)
            put("onscreen_controls", !isTv)
            put("audio_type", "stereo")
            put("stream_codec", "neverh265")
            put("video_decoder_selection", "auto")
            put("device", payloadDevice)
            put("store",
                if (gameId == "accessonespacecloudworkstationplatformbyoneplayforusersofoneplay") "oneplay" else selectedStore.lowercase(
                    Locale.getDefault()
                )
            )
        }

        if (sdkContext != null) {
            val inputData = InputData(
                partner,
                gameId,
                jsonObj.toString(),
                "1.0.0",
                applicationContext.packageName
            ).apply {
                if (userId.isNotEmpty()) {
                    Log.d("check oneplay auth", "")
                    onePlayUserId = userId
                    onePlayAuthToken = sessionToken
                } else {
                    Log.d("check own auth", "")
                    partnerUserAuthToken = sessionToken
                    oPlayId = oplayId
                }
                forceStart = true
                isKbmModeEnabled = true
                shooterControlsEnabled = true
                sessionTimerToast = true
                isSideDrawArrowEnabled = true
                enableSystemKeyboard = true
                themeColor = "#006400"
                /*enableSystemKeyboard = true
                isSettingIconStaticVisible = !isTv
                isGestureBasedOverlayEnabled = false
                isSideDrawArrowEnabled = !isTv
                enableOnscreenKeyboard = true
                enableSystemKeyboard = false*/
            }

            if (gameId == "list") {
                val intent = Intent(this, GameList::class.java)
                intent.putExtra("userId", userId)
                intent.putExtra("partner", partner)
                intent.putExtra("token", sessionToken)
                intent.putExtra("oplayId", oplayId)
                startActivity(intent)
            } else {
                session?.setInputData(inputData)
            }
            Toast.makeText(applicationContext, "Game session started ($payloadDevice).", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(applicationContext, "SDK context is null.", Toast.LENGTH_LONG).show()
        }
    }

    override fun sendEvent(onePlayResponseData: OnePlayResponseData) {
        Log.d("OnePlayEvent", "Code: ${onePlayResponseData.code}, Message: ${onePlayResponseData.message}")
        when {
            onePlayResponseData.code in 400..599 -> {
                //handleError(onePlayResponseData.message ?: "Connection / Network Error")
            }
            onePlayResponseData.code == 1000 && onePlayResponseData.isProgressed == true ->
                handleProgress(onePlayResponseData.percentage)
            onePlayResponseData.code == 1001 -> handleGameConnected()
            onePlayResponseData.code == 1002 -> handleGameDisconnected()
            onePlayResponseData.code == 1003 -> handleGameTerminated()
            onePlayResponseData.code == 1005 -> handleTimeRemaining(onePlayResponseData.timeRemaining!!)
            onePlayResponseData.code == 1007 -> handleTimeExhaust()
            onePlayResponseData.code == 801 -> handleQueue(onePlayResponseData.percentage, onePlayResponseData.message)
            else -> {
                if (onePlayResponseData.code != 1000 && onePlayResponseData.code != 1001) {
                    //handleError(onePlayResponseData.message ?: "Network error occurred")
                }
            }
        }
    }

    private fun handleTimeRemaining(timeRemaining: Long) {
        runOnUiThread {
            Toast.makeText(this, "Game Time Remaining $timeRemaining", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleTimeExhaust() {
        runOnUiThread {
            Toast.makeText(this, "Game Time Exhausted", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(this, "Game Disconnected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleGameConnected() {
        runOnUiThread {
            Toast.makeText(this, "Game Connected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleError(error: String) {
        runOnUiThread {
            Toast.makeText(this, "Game Error: $error", Toast.LENGTH_SHORT).show()
        }
    }
}
