package com.example.opengl.tools

import android.opengl.GLES32

fun vertexShader(shaderCode: String): Int {
    return shader(GLES32.GL_VERTEX_SHADER, shaderCode)
}

fun fragmentShader(shaderCode: String): Int {
    return shader(GLES32.GL_FRAGMENT_SHADER, shaderCode)
}

fun shader(shaderType: Int, shaderCode: String): Int {
    val shader = GLES32.glCreateShader(shaderType)
    GLES32.glShaderSource(shader, shaderCode)
    GLES32.glCompileShader(shader)
    return shader
}

fun program(vararg shaders: Int): Int {
    return program(shaders.toList())
}

fun program(shaders: Collection<Int>): Int {
    val program = GLES32.glCreateProgram()
    shaders.forEach {
        GLES32.glAttachShader(program, it)
    }
    GLES32.glLinkProgram(program)
    return program
}