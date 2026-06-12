import { useState } from 'react';
import { FileOutlined, FolderOutlined, DeleteOutlined, EditOutlined, CheckOutlined, XOutlined } from '@ant-design/icons';
import type { File } from '@/types/model';

interface FileTreeProps {
  files: File[];
  currentFileId: string | null;
  onSelectFile: (fileId: string) => void;
  onDeleteFile: (fileId: string) => void;
  onRenameFile: (fileId: string, newName: string) => void;
}

function FileTree({ files, currentFileId, onSelectFile, onDeleteFile, onRenameFile }: FileTreeProps) {
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editValue, setEditValue] = useState('');

  const handleDoubleClick = (file: File) => {
    setEditingId(file.id);
    setEditValue(file.name);
  };

  const handleRename = (fileId: string) => {
    if (editValue.trim()) {
      onRenameFile(fileId, editValue.trim());
    }
    setEditingId(null);
    setEditValue('');
  };

  const handleCancel = () => {
    setEditingId(null);
    setEditValue('');
  };

  return (
    <div className="p-2">
      <div className="flex items-center gap-2 px-2 py-1 text-gray-400 text-sm">
        <FolderOutlined size={14} />
        <span>项目文件</span>
      </div>
      {files.map((file) => (
        <div
          key={file.id}
          className={`flex items-center justify-between px-2 py-1.5 cursor-pointer rounded transition-colors ${
            currentFileId === file.id
              ? 'bg-blue-100 text-blue-700'
              : 'hover:bg-gray-100 text-gray-700'
          }`}
          onClick={() => onSelectFile(file.id)}
          onDoubleClick={() => handleDoubleClick(file)}
        >
          <div className="flex items-center gap-2 flex-1 min-w-0">
            <FileOutlined size={14} className="text-gray-400 flex-shrink-0" />
            {editingId === file.id ? (
              <div className="flex items-center gap-1 flex-1">
                <input
                  type="text"
                  value={editValue}
                  onChange={(e) => setEditValue(e.target.value)}
                  className="flex-1 px-2 py-1 text-sm border border-blue-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
                  autoFocus
                  onKeyPress={(e) => {
                    if (e.key === 'Enter') handleRename(file.id);
                    if (e.key === 'Escape') handleCancel();
                  }}
                />
                <button
                  className="p-1 text-green-500 hover:bg-green-100 rounded transition-colors"
                  onClick={(e) => {
                    e.stopPropagation();
                    handleRename(file.id);
                  }}
                >
                  <CheckOutlined size={12} />
                </button>
                <button
                  className="p-1 text-red-500 hover:bg-red-100 rounded transition-colors"
                  onClick={(e) => {
                    e.stopPropagation();
                    handleCancel();
                  }}
                >
                  <XOutlined size={12} />
                </button>
              </div>
            ) : (
              <span className="text-sm truncate">{file.name}</span>
            )}
          </div>
          {editingId !== file.id && (
            <div className="flex items-center gap-1">
              <button
                className="opacity-0 hover:opacity-100 p-1 hover:bg-blue-100 rounded transition-all"
                onClick={(e) => {
                  e.stopPropagation();
                  setEditingId(file.id);
                  setEditValue(file.name);
                }}
              >
                <EditOutlined size={12} className="text-blue-500" />
              </button>
              <button
                className="opacity-0 hover:opacity-100 p-1 hover:bg-red-100 rounded transition-all"
                onClick={(e) => {
                  e.stopPropagation();
                  onDeleteFile(file.id);
                }}
              >
                <DeleteOutlined size={12} className="text-red-500" />
              </button>
            </div>
          )}
        </div>
      ))}
    </div>
  );
}

export default FileTree;