package com.hamid.canvas

import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp

class CanvasViewManager : SimpleViewManager<CanvasView>() {
    
    companion object {
        const val REACT_CLASS = "CanvasView"
    }
    
    override fun getName(): String = REACT_CLASS
    
    override fun createViewInstance(reactContext: ThemedReactContext): CanvasView {
        return CanvasView(reactContext)
    }
    
    @ReactProp(name = "penColor")
    fun setPenColor(view: CanvasView, color: String?) {
        color?.let { view.setPenColor(it) }
    }
    
    @ReactProp(name = "penSize")
    fun setPenSize(view: CanvasView, size: Float) {
        view.setPenSize(size)
    }
    
    @ReactProp(name = "eraserSize")
    fun setEraserSize(view: CanvasView, size: Float) {
        view.setEraserSize(size)
    }
    
    @ReactProp(name = "isEraserMode")
    fun setIsEraserMode(view: CanvasView, enabled: Boolean) {
        view.setEraserMode(enabled)
    }
    
    @ReactProp(name = "isHandMode")
    fun setIsHandMode(view: CanvasView, enabled: Boolean) {
        view.setHandMode(enabled)
    }
    
    override fun getExportedCustomBubblingEventTypeConstants(): Map<String, Any> {
        return mapOf()
    }
}

