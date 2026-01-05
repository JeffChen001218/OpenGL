package com.example.opengl.ui.content

import android.opengl.GLSurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.opengl.renderer.Day02Renderer

@Composable
fun Day02Content(
    modifier: Modifier,
    glView: GLSurfaceView,
    glRenderer: GLSurfaceView.Renderer
) {
    glRenderer as Day02Renderer
    LaunchedEffect(Unit) {
        glView.apply {
            queueEvent {
                requestRender()
            }
        }
    }
}