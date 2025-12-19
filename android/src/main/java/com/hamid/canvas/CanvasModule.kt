package com.hamid.canvas

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.UiThreadUtil
import com.facebook.react.uimanager.UIManagerModule

class CanvasModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {
    
    override fun getName(): String = "CanvasModule"
    
    @ReactMethod
    fun undo(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val success = view.undo()
                        promise.resolve(success)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun redo(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val success = view.redo()
                        promise.resolve(success)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun clear(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        view.clear()
                        promise.resolve(true)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun getBase64Image(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val base64 = view.getBase64Image()
                        promise.resolve(base64)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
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
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val base64 = view.getBase64Data()
                        promise.resolve(base64)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun getPathCount(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val count = view.getPathCount()
                        promise.resolve(count)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
    
    @ReactMethod
    fun getUndonePathCount(viewTag: Int, promise: Promise) {
        UiThreadUtil.runOnUiThread {
            try {
                val uiManager = reactApplicationContext.getNativeModule(UIManagerModule::class.java)
                uiManager?.addUIBlock { nativeViewHierarchyManager ->
                    val view = nativeViewHierarchyManager.resolveView(viewTag) as? CanvasView
                    if (view != null) {
                        val count = view.getUndonePathCount()
                        promise.resolve(count)
                    } else {
                        promise.reject("VIEW_NOT_FOUND", "CanvasView not found")
                    }
                }
            } catch (e: Exception) {
                promise.reject("ERROR", e.message, e)
            }
        }
    }
}

