/*
package com.example.oneplay

import android.content.Context
import android.content.Intent
import `in`.oneplay.GamePayload
import `in`.oneplay.sdk.OneplayCustomGameContract

class MyCustomGame : OneplayCustomGameContract {


    override fun createIntent(context: Context, payload: GamePayload): Intent {
        return Intent(context, GameCus::class.java).apply {
            putExtra(GameCus.EXTRA_HOST, payload.host)
            putExtra(GameCus.EXTRA_APP_NAME, payload.appName)
            putExtra(GameCus.EXTRA_APP_ID, payload.appId)
            putExtra(GameCus.EXTRA_APP_HDR, payload.isHdrSupported)
            putExtra(GameCus.EXTRA_UNIQUE_ID, payload.uniqueId)
            putExtra(GameCus.EXTRA_PC_UUID, payload.pcUuid)
            putExtra(GameCus.EXTRA_PC_NAME, payload.pcName)
            putExtra(GameCus.EXTRA_SERVER_CERT, payload.serverCert)
            putExtra(GameCus.EXTRA_SESSION_KEY, payload.sessionKey)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
    }

    override fun onGameFinished(
        context: Context,
        sessionId: String,
        resultCode: Int
    ) {

    }
}
*/
