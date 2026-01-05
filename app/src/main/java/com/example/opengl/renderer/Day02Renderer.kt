package com.example.opengl.renderer

import android.opengl.GLES20
import android.opengl.GLES32
import android.opengl.GLSurfaceView
import com.example.opengl.tools.fragmentShader
import com.example.opengl.tools.program
import com.example.opengl.tools.readAsset
import com.example.opengl.tools.vertexShader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class Day02Renderer : GLSurfaceView.Renderer {

    // 三角形顶点
    private val vertices = floatArrayOf(
        0.0f, 0.5f, 0.0f,
        -0.5f, -0.5f, 0.0f,
        0.5f, -0.5f, 0.0f,
    )

    lateinit var vertexBuffer: FloatBuffer
    var program = 0
    var aPositionLocation = 0

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {
        GLES32.glClearColor(0f, 0f, 0f, 1f)
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        vertexBuffer.position(0)

        program = program(
            vertexShader(readAsset("day02/vertex_shader.glsl")),
            fragmentShader(readAsset("day02/fragment_shader.glsl"))
        )

        aPositionLocation = GLES32.glGetAttribLocation(program, "aPosition")
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {
        GLES32.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        // 清屏
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT)
        // 使用程序
        GLES32.glUseProgram(program)
        // 启用顶点属性
        GLES32.glEnableVertexAttribArray(aPositionLocation)


        // 传递顶点数据
        GLES20.glVertexAttribPointer(
            aPositionLocation,  // 属性位置
            3,                  // 每个顶点的分量数（x, y, z）
            GLES20.GL_FLOAT,    // 数据类型
            false,          // 是否归一化（将非浮点数映射到[-1,1]）
            0,                  // 步长（0 表示紧密排列）
            vertexBuffer        // 数据缓冲
        )

        // 绘制三角形
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3)

        // 禁用顶点属性
        GLES20.glDisableVertexAttribArray(aPositionLocation)

    }

}