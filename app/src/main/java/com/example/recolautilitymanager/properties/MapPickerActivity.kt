package com.example.roomdatabase.property

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize

class MapPickerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var imageSize by remember { mutableStateOf(IntSize(1, 1)) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size -> imageSize = size }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val xNorm = offset.x / imageSize.width.toFloat()
                            val yNorm = offset.y / imageSize.height.toFloat()
                            val latitude = 90f - yNorm * 180f
                            val longitude = -180f + xNorm * 360f
                            val resultIntent = Intent().apply {
                                putExtra("selected_latitude", latitude.toDouble())
                                putExtra("selected_longitude", longitude.toDouble())
                            }
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        }
                    }
            ) {
            }
        }
    }
}
