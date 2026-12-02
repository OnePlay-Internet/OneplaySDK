package com.example.oneplay

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OneplayGameList(
    onStartListGameClick: (
        gameId: String,
        listener: (Boolean, String) -> Unit
    ) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color.White),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Game 1 Box
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    onStartListGameClick("1f940464ed30dd36e0030005a15481a5dffcdbf0ae9f39497560ac55b5931b99") { success, message ->
                        Log.d("GameStart", "Success: $success, Message: $message")
                    }
                }
                .border(width = 2.dp, color = Color.Gray, shape = RoundedCornerShape(8.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_jio),
                    contentDescription = "Fortnite",
                    modifier = Modifier
                        .size(100.dp)
                        .padding(bottom = 8.dp)
                )
                Text(text = "Fortnite", style = MaterialTheme.typography.bodyLarge)
            }
        }

        // Game 2 Box
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    onStartListGameClick("9e2964b5aa6387d868c5c8b69b20162e371762bb9a3a4ffa8f469b4363f0c8f7") { success, message ->
                        Log.d("GameStart", "Success: $success, Message: $message")
                    }
                }
                .border(width = 2.dp, color = Color.Gray, shape = RoundedCornerShape(8.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_jio),
                    contentDescription = "Rocket league",
                    modifier = Modifier
                        .size(100.dp)
                        .padding(bottom = 8.dp)
                )
                Text(text = "Rocket league", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun PreviewOneplayGameList() {
    OneplayGameList(onStartListGameClick = { _, _ -> })
}