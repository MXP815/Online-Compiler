import { useEffect, useCallback } from 'react';

export interface KeyBinding {
  key: string;
  ctrl?: boolean;
  shift?: boolean;
  alt?: boolean;
  meta?: boolean;
  action: () => void;
  description: string;
}

export const useKeyboardShortcuts = (bindings: KeyBinding[]) => {
  const handleKeyDown = useCallback((event: KeyboardEvent) => {
    for (const binding of bindings) {
      const ctrlPressed = binding.ctrl ? (event.ctrlKey || event.metaKey) : true;
      const shiftPressed = binding.shift ? event.shiftKey : !binding.shift;
      const altPressed = binding.alt ? event.altKey : !binding.alt;
      const metaPressed = binding.meta ? event.metaKey : !binding.meta;
      
      const keyMatches = event.key.toLowerCase() === binding.key.toLowerCase();
      
      if (ctrlPressed && shiftPressed && altPressed && metaPressed && keyMatches) {
        event.preventDefault();
        binding.action();
        break;
      }
    }
  }, [bindings]);

  useEffect(() => {
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [handleKeyDown]);
};

export const defaultShortcuts: { key: string; description: string }[] = [
  { key: 'Ctrl+S', description: '保存文件' },
  { key: 'Ctrl+Shift+S', description: '保存全部' },
  { key: 'Ctrl+B', description: '编译运行' },
  { key: 'Ctrl+Shift+F', description: '格式化代码' },
  { key: 'Ctrl+Z', description: '撤销' },
  { key: 'Ctrl+Shift+Z', description: '重做' },
  { key: 'Ctrl+N', description: '新建文件' },
  { key: 'Ctrl+O', description: '打开文件' },
  { key: 'Ctrl+P', description: '搜索文件' },
  { key: 'Ctrl+/', description: '注释代码' },
];
