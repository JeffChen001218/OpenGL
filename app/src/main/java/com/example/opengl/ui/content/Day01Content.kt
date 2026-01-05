package com.example.opengl.ui.content

import android.opengl.GLSurfaceView
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.opengl.renderer.Day01Renderer
import com.example.opengl.tools.Persist

@Composable
fun Day01Content(
    modifier: Modifier,
    glView: GLSurfaceView,
    glRenderer: GLSurfaceView.Renderer
) {
    glRenderer as Day01Renderer
    val startColor = Day01Renderer.DefaultClearColor
    val endColor = Color(0.541f, 0.275f, 0.275f, 1.0f)

    val syncClearColor: (Float) -> Unit = {
        glView.apply {
            // 需要在GL线程设置才生效
            queueEvent {
                glRenderer.clearColor = Color(
                    startColor.red + (endColor.red - startColor.red) * it,
                    startColor.green + (endColor.green - startColor.green) * it,
                    startColor.blue + (endColor.blue - startColor.blue) * it,
                    startColor.alpha + (endColor.alpha - startColor.alpha) * it,
                )
                // 设置清屏色后，需要重绘才能生效
                requestRender()
            }
        }
    }

    val sliderValuePersist = remember { Persist("slider_value", 0f) }
    val sliderValue by sliderValuePersist.flow.collectAsState()
    LaunchedEffect(Unit) { syncClearColor(sliderValue) }
    Slider(
        value = sliderValue,
        onValueChange = {
            sliderValuePersist.value = it
            syncClearColor(it)
        },
        modifier = modifier
    )
}