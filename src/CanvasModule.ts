import { NativeModules, Platform } from 'react-native';

const { CanvasModule } = NativeModules;

interface CanvasModuleInterface {
  undo: (viewTag: number) => Promise<boolean>;
  redo: (viewTag: number) => Promise<boolean>;
  clear: (viewTag: number) => Promise<void>;
  getBase64Image: (viewTag: number) => Promise<string | null>;
  getBase64Data: (viewTag: number) => Promise<string | null>;
  getPathCount: (viewTag: number) => Promise<number>;
  getUndonePathCount: (viewTag: number) => Promise<number>;
}

// Since we're using ViewManager methods, we need to create a wrapper
// that uses UIManager to call the methods
const CanvasModuleWrapper: CanvasModuleInterface = {
  undo: async (viewTag: number): Promise<boolean> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return false;
    }
    return CanvasModule.undo(viewTag);
  },
  redo: async (viewTag: number): Promise<boolean> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return false;
    }
    return CanvasModule.redo(viewTag);
  },
  clear: async (viewTag: number): Promise<void> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return;
    }
    return CanvasModule.clear(viewTag);
  },
  getBase64Image: async (viewTag: number): Promise<string | null> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return null;
    }
    return CanvasModule.getBase64Image(viewTag);
  },
  getBase64Data: async (viewTag: number): Promise<string | null> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return null;
    }
    return CanvasModule.getBase64Data(viewTag);
  },
  getPathCount: async (viewTag: number): Promise<number> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return 0;
    }
    return CanvasModule.getPathCount(viewTag) || 0;
  },
  getUndonePathCount: async (viewTag: number): Promise<number> => {
    if (Platform.OS !== 'android' || !CanvasModule) {
      return 0;
    }
    return CanvasModule.getUndonePathCount(viewTag) || 0;
  },
};

export default CanvasModuleWrapper;

