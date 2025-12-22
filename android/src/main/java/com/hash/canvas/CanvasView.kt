package com.hash.canvas

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.os.Handler
import android.os.Looper
import java.io.ByteArrayOutputStream
import java.util.*
import java.util.concurrent.ConcurrentHashMap

data class StrokeData(
    val path: Path,
    val paint: Paint,
    val isEraser: Boolean
)

class CanvasView(context: Context) : View(context) {
    companion object {
        // Static registry to map viewTag to CanvasView instances
        // This works in both bridge and bridgeless modes
        private val viewRegistry = ConcurrentHashMap<Int, CanvasView>()
        
        fun getViewByTag(viewTag: Int): CanvasView? {
            return viewRegistry[viewTag]
        }
        
        fun registerView(viewTag: Int, view: CanvasView) {
            viewRegistry[viewTag] = view
        }
        
        fun unregisterView(viewTag: Int) {
            viewRegistry.remove(viewTag)
        }
    }
    
    private val paths = mutableListOf<StrokeData>()
    private val undonePaths = mutableListOf<StrokeData>()
    
    // Get current path count (non-eraser paths only)
    fun getPathCount(): Int {
        return paths.count { !it.isEraser }
    }
    
    // Get undone path count
    fun getUndonePathCount(): Int {
        return undonePaths.count { !it.isEraser }
    }
    
    private val currentPath = Path()
    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#FF0000") // Default red
        strokeWidth = 2f
    }
    
    private val eraserPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 20f
        // Use DST_OUT to erase only from our drawing layer
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }
    
    private var isEraserMode = false
    private var isHandMode = false
    private var lastX = 0f
    private var lastY = 0f
    private var touchStartTime = 0L
    
    // Bitmap for drawing layer - this isolates our drawings from the PDF
    private var drawingBitmap: Bitmap? = null
    private var drawingCanvas: Canvas? = null
    
    // Drawing optimization
    private val handler = Handler(Looper.getMainLooper())
    private var invalidateRunnable: Runnable? = null
    private var lastInvalidateTime = 0L
    private val minInvalidateInterval = 16L // ~60fps
    
    init {
        // Use software layer to properly support blend modes
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            try {
                // Recycle old bitmap if exists
                drawingBitmap?.recycle()
                // Create bitmap for drawing layer
                drawingBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                drawingCanvas = Canvas(drawingBitmap!!)
            } catch (e: Exception) {
                e.printStackTrace()
                drawingBitmap = null
                drawingCanvas = null
            }
        }
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // If no paths, don't draw anything - return immediately
        if (paths.isEmpty() && currentPath.isEmpty()) {
            // Don't draw anything - just return, leaving canvas transparent
            return
        }
        
        // Ensure bitmap is initialized
        if (drawingBitmap == null || drawingCanvas == null) {
            val w = width
            val h = height
            if (w > 0 && h > 0) {
                try {
                    drawingBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    drawingCanvas = Canvas(drawingBitmap!!)
                } catch (e: Exception) {
                    e.printStackTrace()
                    return
                }
            } else {
                return
            }
        }
        
        val bitmap = drawingBitmap ?: return
        val drawCanvas = drawingCanvas ?: return
        
        try {
            // Clear the drawing bitmap to start fresh - ALWAYS clear it first
            // Use CLEAR mode to make it transparent
            drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            
            // Draw paths in chronological order, but handle erasers specially
            // The key is: draw pen strokes, then apply erasers, then draw new pen strokes
            var lastEraserIndex = -1
            paths.forEachIndexed { index, stroke ->
                if (stroke.isEraser) {
                    lastEraserIndex = index
                }
            }
            
            // First pass: Draw all paths up to and including the last eraser
            paths.forEachIndexed { index, stroke ->
                if (index <= lastEraserIndex) {
                    if (!stroke.isEraser) {
                        drawCanvas.drawPath(stroke.path, stroke.paint)
                    } else {
                        // Apply eraser using DST_OUT
                        drawCanvas.drawPath(stroke.path, eraserPaint)
                    }
                }
            }
            
            // Second pass: Draw all paths AFTER the last eraser (these won't be affected by erasers)
            paths.forEachIndexed { index, stroke ->
                if (index > lastEraserIndex && !stroke.isEraser) {
                    // These paths are drawn after all erasers, so they won't be erased
                    drawCanvas.drawPath(stroke.path, stroke.paint)
                }
            }
            
            // Apply current eraser path if in eraser mode
            if (!currentPath.isEmpty() && isEraserMode) {
                drawCanvas.drawPath(currentPath, eraserPaint)
            }
            
            // Draw current path AFTER all eraser paths have been applied
            // This ensures new drawings aren't erased by existing eraser paths
            if (!currentPath.isEmpty() && !isEraserMode) {
                val newPathPaint = Paint(paint).apply {
                    xfermode = null // Use default SRC_OVER to draw on top
                }
                drawCanvas.drawPath(currentPath, newPathPaint)
            }
            
            // Only draw the bitmap if there are paths to draw
            // If paths are empty, we already returned above, so this code won't execute
            val compositePaint = Paint().apply {
                isAntiAlias = true
            }
            canvas.drawBitmap(bitmap, 0f, 0f, compositePaint)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback: draw paths directly (without eraser support)
            paths.forEach { stroke ->
                if (!stroke.isEraser) {
                    canvas.drawPath(stroke.path, stroke.paint)
                }
            }
            if (!currentPath.isEmpty() && !isEraserMode) {
                canvas.drawPath(currentPath, paint)
            }
        }
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        // If hand mode is enabled, don't intercept touches - let parent handle scrolling
        if (isHandMode) {
            return false
        }
        
        val x = event.x
        val y = event.y
        
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStartTime = System.currentTimeMillis()
                lastX = x
                lastY = y
                currentPath.moveTo(x, y)
                undonePaths.clear()
                return true
            }
            
            MotionEvent.ACTION_MOVE -> {
                // Smooth curve using quadTo
                val midX = (lastX + x) / 2
                val midY = (lastY + y) / 2
                currentPath.quadTo(lastX, lastY, midX, midY)
                lastX = x
                lastY = y
                
                // Throttle invalidate calls for performance
                val now = System.currentTimeMillis()
                if (now - lastInvalidateTime >= minInvalidateInterval) {
                    invalidateRunnable?.let { handler.removeCallbacks(it) }
                    invalidate()
                    lastInvalidateTime = now
                } else {
                    invalidateRunnable?.let { handler.removeCallbacks(it) }
                    invalidateRunnable = Runnable {
                        invalidate()
                        lastInvalidateTime = System.currentTimeMillis()
                    }
                    handler.postDelayed(invalidateRunnable!!, minInvalidateInterval)
                }
                return true
            }
            
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                // Finalize the path
                if (!currentPath.isEmpty()) {
                    val finalPaint = if (isEraserMode) {
                        Paint(eraserPaint)
                    } else {
                        // Ensure new pen paths use SRC_OVER (default) to draw on top
                        Paint(paint).apply {
                            xfermode = null // Use default SRC_OVER blend mode
                        }
                    }
                    
                    paths.add(StrokeData(Path(currentPath), finalPaint, isEraserMode))
                    currentPath.reset()
                    invalidate()
                }
                
                // Handle tap for eraser (if touch duration < 300ms and no movement)
                if (isEraserMode && System.currentTimeMillis() - touchStartTime < 300) {
                    handleEraserTap(x, y)
                }
                
                return true
            }
        }
        
        return false
    }
    
    private fun handleEraserTap(x: Float, y: Float) {
        // Find and remove the path that contains this point
        val eraserRadius = eraserPaint.strokeWidth / 2
        val iterator = paths.listIterator(paths.size)
        
        while (iterator.hasPrevious()) {
            val stroke = iterator.previous()
            if (!stroke.isEraser) {
                val pathBounds = RectF()
                stroke.path.computeBounds(pathBounds, true)
                
                // Expand bounds by eraser radius
                pathBounds.inset(-eraserRadius, -eraserRadius)
                
                if (pathBounds.contains(x, y)) {
                    // Check if point is actually on the path using PathMeasure
                    val pathMeasure = PathMeasure(stroke.path, false)
                    val length = pathMeasure.length
                    
                    if (length > 0) {
                        val point = FloatArray(2)
                        val tan = FloatArray(2)
                        val stepSize = eraserRadius.coerceAtMost(length / 10)
                        var distance = 0f
                        
                        while (distance <= length) {
                            pathMeasure.getPosTan(distance, point, tan)
                            val dx = point[0] - x
                            val dy = point[1] - y
                            val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                            
                            if (dist <= eraserRadius) {
                                undonePaths.add(stroke)
                                iterator.remove()
                                invalidate()
                                return
                            }
                            distance += stepSize
                        }
                    } else {
                        // For very short paths, check the start point
                        val point = FloatArray(2)
                        pathMeasure.getPosTan(0f, point, null)
                        val dx = point[0] - x
                        val dy = point[1] - y
                        val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                        
                        if (dist <= eraserRadius) {
                            undonePaths.add(stroke)
                            iterator.remove()
                            invalidate()
                            return
                        }
                    }
                }
            }
        }
    }
    
    fun setPenColor(color: String) {
        try {
            // Try parsing rgba format first
            val rgbaMatch = Regex("rgba\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*([\\d.]+)\\s*\\)").find(color)
            if (rgbaMatch != null) {
                val r = rgbaMatch.groupValues[1].toInt().coerceIn(0, 255)
                val g = rgbaMatch.groupValues[2].toInt().coerceIn(0, 255)
                val b = rgbaMatch.groupValues[3].toInt().coerceIn(0, 255)
                val a = (rgbaMatch.groupValues[4].toFloat().coerceIn(0f, 1f) * 255).toInt()
                paint.color = Color.argb(a, r, g, b)
            } else {
                // Try standard color parsing
                paint.color = Color.parseColor(color)
            }
        } catch (e: Exception) {
            // Default to red if parsing fails
            paint.color = Color.RED
        }
    }
    
    fun setPenSize(size: Float) {
        paint.strokeWidth = size
    }
    
    fun setEraserSize(size: Float) {
        eraserPaint.strokeWidth = size
    }
    
    fun setEraserMode(enabled: Boolean) {
        isEraserMode = enabled
    }
    
    fun setHandMode(enabled: Boolean) {
        isHandMode = enabled
    }
    
    fun undo(): Boolean {
        if (paths.isNotEmpty()) {
            undonePaths.add(paths.removeAt(paths.size - 1))
            // Clear current path if exists
            currentPath.reset()
            // Cancel any pending invalidate runnable
            invalidateRunnable?.let { handler.removeCallbacks(it) }
            invalidateRunnable = null
            // Force redraw - we're already on UI thread from CanvasModule
            invalidate()
            return true
        }
        return false
    }
    
    fun redo(): Boolean {
        if (undonePaths.isNotEmpty()) {
            paths.add(undonePaths.removeAt(undonePaths.size - 1))
            // Clear current path if exists
            currentPath.reset()
            // Cancel any pending invalidate runnable
            invalidateRunnable?.let { handler.removeCallbacks(it) }
            invalidateRunnable = null
            // Force redraw - we're already on UI thread from CanvasModule
            invalidate()
            return true
        }
        return false
    }
    
    fun clear() {
        // Clear all paths first
        paths.clear()
        undonePaths.clear()
        currentPath.reset()
        
        // Cancel any pending invalidate runnable
        invalidateRunnable?.let { handler.removeCallbacks(it) }
        invalidateRunnable = null
        
        // Clear the drawing bitmap completely
        try {
            val w = width
            val h = height
            if (w > 0 && h > 0) {
                // Recreate the bitmap to ensure it's completely clean
                val oldBitmap = drawingBitmap
                drawingBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                drawingCanvas = Canvas(drawingBitmap!!)
                // The new bitmap is already transparent, but clear canvas to be sure
                drawingCanvas?.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                // Recycle old bitmap after creating new one
                oldBitmap?.recycle()
            } else {
                // If dimensions not available, clear existing canvas
                drawingCanvas?.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback: try to clear existing canvas
            try {
                drawingCanvas?.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            } catch (clearException: Exception) {
                clearException.printStackTrace()
            }
        }
        
        // Force immediate redraw multiple times to ensure it's cleared
        invalidate()
        post {
            invalidate()
        }
    }
    
    fun getBase64Image(): String? {
        return try {
            if (width == 0 || height == 0) return null
            
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            
            // Draw all paths
            paths.forEach { stroke ->
                canvas.drawPath(stroke.path, stroke.paint)
            }
            
            // Convert to base64
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            val byteArray = outputStream.toByteArray()
            val base64 = android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
            "data:image/png;base64,$base64"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun getBase64Data(): String? {
        return try {
            if (width == 0 || height == 0) return null
            
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            
            // Draw all paths
            paths.forEach { stroke ->
                canvas.drawPath(stroke.path, stroke.paint)
            }
            
            // Convert to base64
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            val byteArray = outputStream.toByteArray()
            android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Register this view with its ID (viewTag)
        val viewTag = id
        if (viewTag != View.NO_ID) {
            registerView(viewTag, this)
            android.util.Log.d("CanvasView", "Registered view with tag: $viewTag")
        }
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // Unregister this view
        val viewTag = id
        if (viewTag != View.NO_ID) {
            unregisterView(viewTag)
            android.util.Log.d("CanvasView", "Unregistered view with tag: $viewTag")
        }
        invalidateRunnable?.let { handler.removeCallbacks(it) }
        drawingBitmap?.recycle()
    }
}

