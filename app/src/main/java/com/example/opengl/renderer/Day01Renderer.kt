package com.example.opengl.renderer

import android.opengl.GLES32
import android.opengl.GLSurfaceView
import androidx.compose.ui.graphics.Color
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class Day01Renderer : GLSurfaceView.Renderer {

    companion object {
        val DefaultClearColor = Color(0.2f, 0.3f, 0.5f, 1f)
    }

    var clearColor = DefaultClearColor
        set(value) {
            field = value
            setClearColor()
        }

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {
        setClearColor()
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {
        // 设置可视区域（全屏）
        GLES32.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        // 清空
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT/*颜色缓冲区*/)
    }

    fun setClearColor() {
        // 设置清屏颜色
        clearColor.let { (red, green, blue, alpha) ->
            GLES32.glClearColor(red, green, blue, alpha)
        }
    }

}