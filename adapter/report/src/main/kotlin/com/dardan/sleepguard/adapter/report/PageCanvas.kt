package com.dardan.sleepguard.adapter.report

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface

/** Draws text and shapes on one report page, positions in PDF points from the top left. */
internal class PageCanvas(val canvas: Canvas) {
    enum class Weight(val typeface: Typeface) {
        MEDIUM(Typeface.create(Typeface.DEFAULT, MEDIUM_WEIGHT, false)),
        SEMIBOLD(Typeface.create(Typeface.DEFAULT, SEMIBOLD_WEIGHT, false)),
        BOLD(Typeface.DEFAULT_BOLD)
    }

    /** Draws [value] with its top at [top]; returns its bottom. */
    fun text(
        value: String,
        x: Float,
        top: Float,
        size: Float,
        color: Int,
        weight: Weight = Weight.MEDIUM,
        align: Paint.Align = Paint.Align.LEFT
    ): Float {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = weight.typeface
            textAlign = align
        }
        canvas.drawText(value, x, top - paint.ascent(), paint)
        return top + paint.descent() - paint.ascent()
    }

    fun box(left: Float, top: Float, right: Float, bottom: Float, radius: Float, color: Int) {
        canvas.drawRoundRect(RectF(left, top, right, bottom), radius, radius, fill(color))
    }

    fun dot(centerX: Float, centerY: Float, radius: Float, color: Int) {
        canvas.drawCircle(centerX, centerY, radius, fill(color))
    }

    fun ring(centerX: Float, centerY: Float, radius: Float, width: Float, color: Int) {
        val paint = fill(color).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
        }
        canvas.drawCircle(centerX, centerY, radius, paint)
    }

    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private companion object {
        const val MEDIUM_WEIGHT = 500
        const val SEMIBOLD_WEIGHT = 600
    }
}
