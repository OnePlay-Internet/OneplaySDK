package com.example.oneplay

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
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
        OneplayGameFactory.initialize(applicationContext)
        sdkContext = OneplayGameFactory.getSdkContext()
        if (sdkContext != null) {
            session = OneplayGameFactory.createOnePlaySession(applicationContext, this)

        }
        enableEdgeToEdge()
        setContent {
            OneplayTheme {
                OneplayScreen(
                    onStartGameClick = { gameId, userId, token, partnerId, oplayId, selectedStore,onResult ->
                        if(gameId.isNotEmpty()) {
                            start_game_api(gameId, userId, token, partnerId, oplayId,selectedStore )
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

        //start_game_api("3532","","eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX3Nlc3Npb24iOiJzcDQ4NDVpaG45eTRydGF2Y2tpeXNma3V1ZHN0OGwwZSIsInNmIjoiMTgifQ.TKKiZLuBpEGZpnekOGAIRrvxa8JIcuEeaB4Egmn1O0Q","66aea1a3-7aa1-498f-9baf-debc87a1cd5c","7690ebae422f4d3f1ef15dace7733240f389e8d863d4328a7f262edff67c3296")
    }

    fun start_game_api(
        gameId: String,
        userId: String,
        sessionToken: String,
        partner: String,
        oplayId: String,
        selectedStore: String
    ) {
        val jsonObj = JSONObject().apply {
            put("resolution", "1920x720")
            put("is_vsync_enabled", true)
            put("fps", "60")
            put("bitrate", 10000)
            put("show_stats", true)
            put("fullscreen", true)
            put("onscreen_controls", false)
            put("audio_type", "stereo")
            put("stream_codec", "neverh265")
            put("video_decoder_selection", "auto")
            put("device", "android_mobile")
            put("store",
                if (gameId == "accessonespacecloudworkstationplatformbyoneplayforusersofoneplay") "oneplay" else selectedStore.lowercase(
                    Locale.getDefault()
                )
            )
        }


        if (sdkContext != null) {
            //session = OneplayGameFactory.createOnePlaySession(applicationContext, this)

            val inputData = InputData(
                partner,
                gameId,
                jsonObj.toString(),
                "1.0.0",
                applicationContext.packageName
            ).apply {
                if (userId.isNotEmpty()) {
                    Log.d("check oneplay auth","")
                    // Oneplay Authentication
                    onePlayUserId = userId
                    onePlayAuthToken = sessionToken
                } else {
                    Log.d("check own auth","")
                    // Own Authentication
                    partnerUserAuthToken = sessionToken
                    oPlayId = oplayId
                }
                //mouseSensitivity = "NONE"
                forceStart = true
                isKbmModeEnabled = true
                shooterControlsEnabled = true
                sessionTimerToast = true
                enableSystemKeyboard = true
                isSettingIconStaticVisible = true
                isGestureBasedOverlayEnabled = false
                enableOnscreenKeyboard = false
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
            Toast.makeText(applicationContext, "Game session started successfully.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(applicationContext, "SDK context is null.", Toast.LENGTH_LONG).show()
        }


    }

    override fun sendEvent(onePlayResponseData: OnePlayResponseData) {
        Log.d("OnePlayEvent", "Code: ${onePlayResponseData.code}, Message: ${onePlayResponseData.message}")
        when {
            onePlayResponseData.code in 400..599 -> {
                handleError(onePlayResponseData.message ?: "Connection / Network Error")
            }
            onePlayResponseData.code == 1000 && onePlayResponseData.isProgressed == true ->
                handleProgress(onePlayResponseData.percentage)
            onePlayResponseData.code == 1001 -> handleGameConnected()
            onePlayResponseData.code == 1002 -> handleGameDisconnected()
            onePlayResponseData.code == 1003 -> handleGameTerminated()
            onePlayResponseData.code == 801 -> handleQueue(onePlayResponseData.percentage, onePlayResponseData.message)
            else -> {
                if (onePlayResponseData.code != 1000 && onePlayResponseData.code != 1001) {
                    handleError(onePlayResponseData.message ?: "Network error occurred")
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
