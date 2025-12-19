import React, { forwardRef, useImperativeHandle, useRef } from 'react';
import { requireNativeComponent, findNodeHandle, Platform, ViewStyle } from 'react-native';
import CanvasModule from './CanvasModule';

const CanvasViewNative = requireNativeComponent<CanvasViewProps>('CanvasView');

interface CanvasViewProps {
  style?: ViewStyle;
  penColor?: string;
  penSize?: number;
  eraserSize?: number;
  isEraserMode?: boolean;
  isHandMode?: boolean;
}

export interface CanvasViewRef {
  undo: () => Promise<boolean>;
  redo: () => Promise<boolean>;
  clear: () => Promise<void>;
  readSignature: () => Promise<string | null>;
  getData: () => Promise<string | null>;
  getPathCount: () => Promise<number>;
  getUndonePathCount: () => Promise<number>;
}

const CanvasView = forwardRef<CanvasViewRef, CanvasViewProps>((props, ref) => {
  const viewRef = useRef<any>(null);

  useImperativeHandle(ref, () => ({
    undo: async (): Promise<boolean> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return false;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return false;
      return CanvasModule.undo(viewTag);
    },
    redo: async (): Promise<boolean> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return false;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return false;
      return CanvasModule.redo(viewTag);
    },
    clear: async (): Promise<void> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return;
      return CanvasModule.clear(viewTag);
    },
    readSignature: async (): Promise<string | null> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return null;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return null;
      return CanvasModule.getBase64Image(viewTag);
    },
    getData: async (): Promise<string | null> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return null;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return null;
      return CanvasModule.getBase64Data(viewTag);
    },
    getPathCount: async (): Promise<number> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return 0;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return 0;
      return CanvasModule.getPathCount(viewTag);
    },
    getUndonePathCount: async (): Promise<number> => {
      if (Platform.OS !== 'android' || !viewRef.current) {
        return 0;
      }
      const viewTag = findNodeHandle(viewRef.current);
      if (!viewTag) return 0;
      return CanvasModule.getUndonePathCount(viewTag);
    },
  }));

  return <CanvasViewNative ref={viewRef} {...props} />;
});

CanvasView.displayName = 'CanvasView';

export default CanvasView;

