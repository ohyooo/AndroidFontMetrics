package net.studymongolian.fontmetrics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.text.TextPaint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class FontMetricsView : View {
    private var mText = "My text line"

    private val mAscentPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.ascent)
        strokeWidth = STROKE_WIDTH
    }

    private val mTopPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.top)
        strokeWidth = STROKE_WIDTH
    }

    private val mBaselinePaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.baseline)
        strokeWidth = STROKE_WIDTH
    }

    private val mDescentPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.descent)
        strokeWidth = STROKE_WIDTH
    }

    private val mBottomPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.bottom)
        strokeWidth = STROKE_WIDTH
    }

    private val mMeasuredWidthPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.measured_width)
        strokeWidth = STROKE_WIDTH
    }

    private val mTextBoundsPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.text_bounds)
        strokeWidth = STROKE_WIDTH
        style = Paint.Style.STROKE
    }

    private val mTextPaint = TextPaint().apply {
        isAntiAlias = true
        textSize = DEFAULT_FONT_SIZE_PX.toFloat()
        color = Color.BLACK
    }

    private val mBounds = Rect()

    private var mIsTopVisible = true
    private var mIsAscentVisible = true
    private var mIsBaselineVisible = true
    private var mIsDescentVisible = true
    private var mIsBottomVisible = true
    private var mIsBoundsVisible = true
    private var mIsWidthVisible = true

    // getters
    val fontMetrics: Paint.FontMetrics get() = mTextPaint.fontMetrics

    val textBounds: Rect
        get() {
            mTextPaint.getTextBounds(mText, 0, mText.length, mBounds)
            return mBounds
        }

    val measuredTextWidth: Float get() = mTextPaint.measureText(mText)

    var onMetricsChanged: (() -> Unit)? = null

    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes)

    fun setText(text: String?) {
        val next = text.orEmpty()
        if (mText == next) return
        mText = next
        metricsChanged()
    }

    fun setSize(size: String?) {
        val pixels = size?.toIntOrNull()?.takeIf { it > 0 }?.toFloat() ?: return
        if (mTextPaint.textSize == pixels) return
        mTextPaint.textSize = pixels
        metricsChanged()
    }

    fun setTopVisible(isVisible: Boolean) {
        mIsTopVisible = isVisible
        invalidate()
    }

    fun setAscentVisible(isVisible: Boolean) {
        mIsAscentVisible = isVisible
        invalidate()
    }

    fun setBaselineVisible(isVisible: Boolean) {
        mIsBaselineVisible = isVisible
        invalidate()
    }

    fun setDescentVisible(isVisible: Boolean) {
        mIsDescentVisible = isVisible
        invalidate()
    }

    fun setBottomVisible(isVisible: Boolean) {
        mIsBottomVisible = isVisible
        invalidate()
    }

    fun setBoundsVisible(isVisible: Boolean) {
        mIsBoundsVisible = isVisible
        invalidate()
    }

    fun setWidthVisible(isVisible: Boolean) {
        mIsWidthVisible = isVisible
        invalidate()
    }

    fun setTypeface(typeface: Typeface) {
        if (mTextPaint.typeface == typeface) return
        mTextPaint.typeface = typeface
        metricsChanged()
    }

    private fun metricsChanged() {
        invalidate()
        onMetricsChanged?.invoke()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val fontMetrics = mTextPaint.fontMetrics
        val contentTop = paddingTop.toFloat()
        val contentBottom = (height - paddingBottom).toFloat()
        val contentHeight = contentBottom - contentTop
        val baseline = contentTop + (contentHeight - (fontMetrics.bottom - fontMetrics.top)) / 2f - fontMetrics.top

        val left = paddingLeft.toFloat()
        val right = (width - paddingRight).toFloat()

        canvas.drawText(mText, left, baseline, mTextPaint)

        if (mIsTopVisible) drawMetric(canvas, left, right, baseline + fontMetrics.top, mTopPaint)
        if (mIsAscentVisible) drawMetric(canvas, left, right, baseline + fontMetrics.ascent, mAscentPaint)
        if (mIsBaselineVisible) drawMetric(canvas, left, right, baseline, mBaselinePaint)
        if (mIsDescentVisible) drawMetric(canvas, left, right, baseline + fontMetrics.descent, mDescentPaint)
        if (mIsBottomVisible) drawMetric(canvas, left, right, baseline + fontMetrics.bottom, mBottomPaint)
        if (mIsBoundsVisible) {
            val bounds = textBounds
            canvas.drawRect(
                bounds.left + left, baseline + bounds.top,
                bounds.right + left, baseline + bounds.bottom,
                mTextBoundsPaint
            )
        }
        if (mIsWidthVisible) {
            // Advance width is measured from the text origin, not from the glyph bounding box.
            val end = left + measuredTextWidth
            canvas.drawLine(left, contentTop, left, contentBottom, mMeasuredWidthPaint)
            canvas.drawLine(end, contentTop, end, contentBottom, mMeasuredWidthPaint)
        }
    }

    private fun drawMetric(canvas: Canvas, left: Float, right: Float, y: Float, paint: Paint) {
        canvas.drawLine(left, y, right, y, paint)
    }

    companion object {
        const val DEFAULT_FONT_SIZE_PX = 50

        private const val STROKE_WIDTH = 5.0F
    }
}
