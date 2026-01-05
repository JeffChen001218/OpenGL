package com.example.opengl.tools

import com.example.opengl.App.Companion.app

fun readAsset(name: String): String {
    return String(app.assets.open(name).readBytes())
}