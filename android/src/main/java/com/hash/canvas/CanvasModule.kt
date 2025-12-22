package com.hash.canvas

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.UiThreadUtil

class CanvasModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {
    
    override fun getName(): String = "CanvasModule"
    
    @ReactMethod
    fun undo(viewTag: Int, promise: Promise) {
        android.util.Log.d("CanvasModule", "undo called with viewTag: $viewTag")
        UiThreadUtil.runOnUiThread {
            try {
                // Use static registry which works in both bridge and bridgeless modes
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    android.util.Log.d("CanvasModule", "undo: CanvasView found, calling undo()")
                    val success = view.undo()
                    android.util.Log.d("CanvasModule", "undo: result = $success, pathCount = ${view.getPathCount()}")
                    promise.resolve(success)
                } else {
                    android.util.Log.e("CanvasModule", "undo: CanvasView not found for tag $viewTag")
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found for tag $viewTag")
                }
            } catch (e: Exception) {
                android.util.Log.e("CanvasModule", "undo: exception", e)
                promise.reject("ERROR", e.message ?: "Unknown error", e)
            }
        }
    }
    
    @ReactMethod
    fun redo(viewTag: Int, promise: Promise) {
        android.util.Log.d("CanvasModule", "redo called with viewTag: $viewTag")
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    android.util.Log.d("CanvasModule", "redo: CanvasView found, calling redo()")
                    val success = view.redo()
                    android.util.Log.d("CanvasModule", "redo: result = $success, undonePathCount = ${view.getUndonePathCount()}")
                    promise.resolve(success)
                } else {
                    android.util.Log.e("CanvasModule", "redo: CanvasView not found for tag $viewTag")
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found for tag $viewTag")
                }
            } catch (e: Exception) {
                android.util.Log.e("CanvasModule", "redo: exception", e)
                promise.reject("ERROR", e.message ?: "Unknown error", e)
            }
        }
    }
    
    @ReactMethod
    fun clear(viewTag: Int, promise: Promise) {
        android.util.Log.d("CanvasModule", "clear called with viewTag: $viewTag")
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    android.util.Log.d("CanvasModule", "clear: CanvasView found, pathCount before = ${view.getPathCount()}")
                    view.clear()
                    android.util.Log.d("CanvasModule", "clear: Canvas cleared, pathCount after = ${view.getPathCount()}")
                    promise.resolve(true)
                } else {
                    android.util.Log.e("CanvasModule", "clear: CanvasView not found for tag $viewTag")
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found for tag $viewTag")
                }
            } catch (e: Exception) {
                android.util.Log.e("CanvasModule", "clear: exception", e)
                promise.reject("ERROR", e.message ?: "Unknown error", e)
            }
        }
    }
    
    @ReactMethod
    fun getBase64Image(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    val base64 = view.getBase64Image()
                    promise.resolve(base64)
                } else {
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun getBase64Data(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    val base64 = view.getBase64Data()
                    promise.resolve(base64)
                } else {
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun getPathCount(viewTag: Int, promise: Promise) {
        android.util.Log.d("CanvasModule", "getPathCount called with viewTag: $viewTag")
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    val count = view.getPathCount()
                    android.util.Log.d("CanvasModule", "getPathCount: result = $count")
                    promise.resolve(count)
                } else {
                    android.util.Log.e("CanvasModule", "getPathCount: CanvasView not found for tag $viewTag")
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found for tag $viewTag")
                }
            } catch (e: Exception) {
                android.util.Log.e("CanvasModule", "getPathCount: exception", e)
                promise.reject("ERROR", e.message ?: "Unknown error", e)
            }
        }
    }
    
    @ReactMethod
    fun getUndonePathCount(viewTag: Int, promise: Promise) {
        android.util.Log.d("CanvasModule", "getUndonePathCount called with viewTag: $viewTag")
        UiThreadUtil.runOnUiThread {
            try {
                val view = CanvasView.getViewByTag(viewTag)
                if (view != null) {
                    val count = view.getUndonePathCount()
                    android.util.Log.d("CanvasModule", "getUndonePathCount: result = $count")
                    promise.resolve(count)
                } else {
                    android.util.Log.e("CanvasModule", "getUndonePathCount: CanvasView not found for tag $viewTag")
                    promise.reject("VIEW_NOT_FOUND", "CanvasView not found for tag $viewTag")
                }
            } catch (e: Exception) {
                android.util.Log.e("CanvasModule", "getUndonePathCount: exception", e)
                promise.reject("ERROR", e.message ?: "Unknown error", e)
            }
        }
    }
}

