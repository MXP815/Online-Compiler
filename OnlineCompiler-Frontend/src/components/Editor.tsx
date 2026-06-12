import { useEffect, useRef } from 'react';
import * as monaco from 'monaco-editor';
import type { File } from '@/types/model';

interface EditorProps {
  file: File | null;
  onChange?: (content: string) => void;
}

function Editor({ file, onChange }: EditorProps) {
  const editorContainerRef = useRef<HTMLDivElement>(null);
  const editorRef = useRef<monaco.editor.IStandaloneCodeEditor | null>(null);
  const isExternalUpdate = useRef(false);

  useEffect(() => {
    if (!editorContainerRef.current) return;

    if (!editorRef.current) {
      editorRef.current = monaco.editor.create(editorContainerRef.current, {
        value: file?.content || '',
        language: getLanguage(file?.name),
        theme: 'vs-dark',
        fontSize: 14,
        fontFamily: 'Monaco, "Courier New", monospace',
        minimap: { enabled: false },
        automaticLayout: true,
        scrollBeyondLastLine: false,
        cursorBlinking: 'smooth',
        cursorSmoothCaretAnimation: 'on',
        tabSize: 4,
        wordWrap: 'on',
      });

      // 监听编辑器内容变化
      editorRef.current.onDidChangeModelContent(() => {
        if (!isExternalUpdate.current && onChange) {
          const value = editorRef.current?.getValue() || '';
          onChange(value);
        }
      });
    } else {
      if (file) {
        const currentValue = editorRef.current.getValue();
        if (currentValue !== file.content) {
          isExternalUpdate.current = true;
          editorRef.current.setValue(file.content);
          isExternalUpdate.current = false;
        }
        const language = getLanguage(file.name);
        monaco.editor.setModelLanguage(editorRef.current.getModel()!, language);
      }
    }

    return () => {
      if (editorRef.current) {
        editorRef.current.dispose();
        editorRef.current = null;
      }
    };
  }, [file, onChange]);

  const getLanguage = (filename?: string): string => {
    if (!filename) return 'plaintext';
    const ext = filename.split('.').pop()?.toLowerCase() || '';
    const languageMap: Record<string, string> = {
      java: 'java',
      py: 'python',
      js: 'javascript',
      ts: 'typescript',
      html: 'html',
      css: 'css',
      json: 'json',
      md: 'markdown',
    };
    return languageMap[ext] || 'plaintext';
  };

  if (!file) {
    return (
      <div className="h-full flex items-center justify-center bg-gray-900 text-gray-500">
        <p>请选择一个文件进行编辑</p>
      </div>
    );
  }

  return (
    <div className="h-full bg-gray-900">
      <div ref={editorContainerRef} className="h-full"></div>
    </div>
  );
}

export default Editor;