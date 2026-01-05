package com.example.opengl

import android.opengl.GLSurfaceView
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.opengl.renderer.Day01Renderer
import com.example.opengl.renderer.Day02Renderer
import com.example.opengl.tools.Persist
import com.example.opengl.ui.content.Day01Content
import com.example.opengl.ui.content.Day02Content
import com.example.opengl.ui.theme.OpenGLTheme

class MainActivity : ComponentActivity() {

    val dayXPersist = Persist("day_x", 1)

    val renderList: List<GLSurfaceView.Renderer> = listOf(
        Day01Renderer(),
        Day02Renderer()
    )

    var glRenderer = dayXPersist.flow.value.let { renderList[it - 1] }
    private val glView by lazy {
        GLSurfaceView(this).apply {
            // 注意最高版本为3，但需要判断设备是否支持
            setEGLContextClientVersion(3)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpenGLTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val dayX by dayXPersist.flow.collectAsState()
                    AndroidView(
                        factory = { context ->
                            glView.setRenderer(glRenderer)
                            glView
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                            .padding(top = 60.dp)
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .background(Color(1f, 1f, 1f, 1f))
                                .padding(vertical = 12.dp)
                        ) {
                            List(renderList.size) { index ->
                                Box(
                                    Modifier
                                        .padding(horizontal = 10.dp)
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .shadow(1.dp, RoundedCornerShape(5.dp))
                                        .background(
                                            if (dayX == index + 1) Color(1.0f, 0.596f, 0.0f, 1.0f)
                                            else Color(1.0f, 0.792f, 0.498f, 1.0f)
                                        )
                                        .clickable {
                                            dayXPersist.value = index + 1
                                            glRenderer = renderList[index]
                                            recreate()
                                        }
                                ) {
                                    Text(
                                        "Day ${"%02d".format(index + 1)}",
                                        style = TextStyle(
                                            fontSize = 10.sp,
                                            color = Color(1f, 1f, 1f, 1f)
                                        ),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                        }

                        CtrlContent(
                            Modifier
                                .padding(25.dp)
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun CtrlContent(modifier: Modifier) {
        val dayX by dayXPersist.flow.collectAsState()
        when (dayX) {
            1 -> {
                Day01Content(modifier, glView, glRenderer)
            }

            2 -> {
                Day02Content(modifier, glView, glRenderer)
            }
        }
    }

}