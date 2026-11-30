package com.example.webviewtest

import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.PaintDrawable

/**
 * 用于 WebView 周围留白区域的背景，方便和网页内容区分开。
 * 用法：StripedBackground.rainbow() 或 StripedBackground.zebra()
 */
object StripedBackground {

    // 彩虹斜条纹颜色（依次循环重复）
    private val RAINBOW = intArrayOf(
        0xFFFF6B6B.toInt(), // 红
        0xFFFFC93D.toInt(), // 黄
        0xFF6BCB77.toInt(), // 绿
        0xFF4D96FF.toInt(), // 蓝
        0xFFB57EDC.toInt()  // 紫
    )

    // 斑马纹（深灰 / 浅灰交替）
    private val ZEBRA = intArrayOf(
        0xFF333333.toInt(),
        0xFF333333.toInt(),
        0xFFDDDDDD.toInt(),
        0xFFDDDDDD.toInt()
    )

    fun rainbow(stripeSizePx: Float = 24f): PaintDrawable = create(RAINBOW, stripeSizePx)

    fun zebra(stripeSizePx: Float = 24f): PaintDrawable = create(ZEBRA, stripeSizePx)

    private fun create(colors: IntArray, stripeSizePx: Float): PaintDrawable =
        PaintDrawable().apply {
            paint.shader = LinearGradient(
                0f, 0f, stripeSizePx, stripeSizePx,
                colors, null, Shader.TileMode.REPEAT
            )
        }
}
