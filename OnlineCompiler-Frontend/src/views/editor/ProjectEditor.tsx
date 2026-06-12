import { useEffect, useRef, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useParams } from 'react-router-dom';
import { fetchProjectById } from '@/store/projectSlice';
import { fetchFiles, createFile, deleteFile, updateFile, updateFileContent } from '@/store/editorSlice';
import type { RootState, AppDispatch } from '@/store';
import FileTree from '@/components/FileTree';
import Editor from '@/components/Editor';
import Terminal from '@/components/Terminal';
import UserList from '@/components/UserList';
import { Button, Input, message, Modal, Select, Table } from 'antd';
import { PlusOutlined, PlayCircleOutlined, SaveOutlined, CodeOutlined, HeartOutlined, BookOutlined, UploadOutlined, ShareAltOutlined, CopyOutlined, DashOutlined, LinkOutlined, AlignLeftOutlined, HistoryOutlined, TagOutlined, UndoOutlined, ClockCircleOutlined, KeyOutlined, MacCommandOutlined } from '@ant-design/icons';
import { compileApi } from '@/api/compile';
import { templateApi, type Template } from '@/api/template';
import { uploadApi } from '@/api/upload';
import { shareApi, type ShareInfo } from '@/api/share';
import { formatApi } from '@/api/format';
import { versionApi, type VersionInfo } from '@/api/version';
import { useKeyboardShortcuts, type KeyBinding } from '@/hooks/useKeyboardShortcuts';
import { useTheme } from '@/context/ThemeContext';
import { type ThemeConfig, type ThemeName } from '@/config/themes';

function ProjectEditor() {
  const dispatch = useDispatch<AppDispatch>();
  const { id } = useParams<{ id: string }>();
  const { currentProject } = useSelector((state: RootState) => state.project);
  const { files, currentFile, isLoading } = useSelector((state: RootState) => state.editor);
  const [showCreateFileModal, setShowCreateFileModal] = useState(false);
  const [newFileName, setNewFileName] = useState('');
  const [terminalOutput, setTerminalOutput] = useState('');
  const [isCompiling, setIsCompiling] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [templates, setTemplates] = useState<Template[]>([]);
  const [selectedTemplate, setSelectedTemplate] = useState<string | null>(null);
  const [showTemplateTab, setShowTemplateTab] = useState(false);
  const [isUploading, setIsUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);
  
  // 分享功能状态
  const [showShareModal, setShowShareModal] = useState(false);
  const [shareList, setShareList] = useState<ShareInfo[]>([]);
  const [sharePermission, setSharePermission] = useState('READ_ONLY');
  const [expireHours, setExpireHours] = useState<number | undefined>(undefined);
  const [copiedShareUrl, setCopiedShareUrl] = useState<string | null>(null);
  
  // 格式化功能状态
  const [isFormatting, setIsFormatting] = useState(false);
  
  // 历史版本功能状态
  const [showVersionModal, setShowVersionModal] = useState(false);
  const [versionList, setVersionList] = useState<VersionInfo[]>([]);
  const [versionDescription, setVersionDescription] = useState('');
  const [isCreatingVersion, setIsCreatingVersion] = useState(false);
  const [isRestoringVersion, setIsRestoringVersion] = useState(false);
  
  // 快捷键功能状态
  const [showShortcutsModal, setShowShortcutsModal] = useState(false);
  
  // 主题切换功能状态
  const { currentTheme, setTheme, availableThemes, themeName } = useTheme();
  const [showThemeModal, setShowThemeModal] = useState(false);

  useEffect(() => {
    if (id) {
      dispatch(fetchProjectById(id));
      dispatch(fetchFiles(id));
    }
  }, [id, dispatch]);

  useEffect(() => {
    if (showCreateFileModal) {
      loadTemplates();
    }
  }, [showCreateFileModal]);

  const loadTemplates = async () => {
    try {
      const projectLanguage = currentProject?.language || 'java';
      const templateList = await templateApi.getTemplatesByLanguage(projectLanguage);
      setTemplates(templateList);
    } catch (error) {
      console.error('Failed to load templates:', error);
    }
  };

  const handleCreateFile = async () => {
    if (!newFileName.trim()) {
      message.error('请输入文件名~');
      return;
    }
    try {
      const language = (currentProject?.language || 'java').toUpperCase();
      let content = '';
      
      // 如果选择了模板，获取模板内容
      if (selectedTemplate) {
        const className = newFileName.replace(/\.[^/.]+$/, ''); // 去掉扩展名
        const templateContent = await templateApi.getTemplateContent(selectedTemplate, className);
        content = templateContent.content;
      }
      
      await dispatch(createFile({ 
        projectId: id!, 
        data: { 
          name: newFileName, 
          path: '/' + newFileName, 
          language,
          content 
        } 
      })).unwrap();
      message.success('文件创建成功 ✨');
      setShowCreateFileModal(false);
      setNewFileName('');
      setSelectedTemplate(null);
      setShowTemplateTab(false);
    } catch {
      message.error('文件创建失败');
    }
  };

  const handleRenameFile = async (fileId: string, newName: string) => {
    if (!newName.trim()) {
      message.error('请输入文件名~');
      return;
    }
    try {
      await dispatch(updateFile({ fileId, name: newName, path: '/' + newName })).unwrap();
      message.success('文件重命名成功 ✨');
    } catch {
      message.error('文件重命名失败');
    }
  };

  const handleDeleteFile = async (fileId: string) => {
    try {
      await dispatch(deleteFile(fileId)).unwrap();
      message.success('文件删除成功 ✨');
    } catch {
      message.error('文件删除失败');
    }
  };

  const handleFileUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const targetFiles = event.target.files;
    if (!targetFiles || targetFiles.length === 0) return;
    
    const filesArray = Array.from(targetFiles);
    setIsUploading(true);
    
    try {
      await uploadApi.uploadFiles(id!, filesArray);
      await dispatch(fetchFiles(id!));
      message.success(`成功上传 ${filesArray.length} 个文件 ✨`);
    } catch (error) {
      message.error('文件上传失败');
      console.error('Upload error:', error);
    } finally {
      setIsUploading(false);
      if (fileInputRef.current) {
        fileInputRef.current.value = '';
      }
    }
  };

  // 分享功能处理
  const loadShareList = async () => {
    try {
      const shares = await shareApi.getProjectShares(id!);
      setShareList(shares);
    } catch (error) {
      console.error('Failed to load shares:', error);
    }
  };

  const handleCreateShare = async () => {
    try {
      await shareApi.createShare(id!, sharePermission, expireHours);
      message.success('分享链接创建成功 ✨');
      await loadShareList();
      setSharePermission('READ_ONLY');
      setExpireHours(undefined);
    } catch (error) {
      message.error('创建分享链接失败');
    }
  };

  const handleCopyShareUrl = async (shareUrl: string) => {
    try {
      await navigator.clipboard.writeText(shareUrl);
      setCopiedShareUrl(shareUrl);
      message.success('链接已复制到剪贴板 ✨');
      setTimeout(() => setCopiedShareUrl(null), 2000);
    } catch (error) {
      message.error('复制失败');
    }
  };

  const handleDeleteShare = async (shareId: number) => {
    try {
      await shareApi.deleteShare(shareId);
      message.success('分享链接已删除');
      await loadShareList();
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleFormatCode = async () => {
    if (!currentFile) {
      message.error('请选择一个文件进行格式化~');
      return;
    }
    setIsFormatting(true);
    try {
      const language = (currentFile.language || currentProject?.language || 'java').toUpperCase();
      const result = await formatApi.formatCode(currentFile.content || '', language);
      dispatch(updateFileContent({ fileId: currentFile.id, content: result.formattedCode }));
      message.success('代码格式化成功 ✨');
    } catch (error) {
      message.error('代码格式化失败');
      console.error('Format error:', error);
    } finally {
      setIsFormatting(false);
    }
  };

  // 历史版本功能处理
  const loadVersionList = async () => {
    if (!currentFile) return;
    try {
      const versions = await versionApi.getFileVersions(currentFile.id);
      setVersionList(versions);
    } catch (error) {
      console.error('Failed to load versions:', error);
    }
  };

  const handleCreateVersion = async () => {
    if (!currentFile) {
      message.error('请选择一个文件~');
      return;
    }
    setIsCreatingVersion(true);
    try {
      await versionApi.createVersion(currentFile.id, versionDescription, false);
      message.success('版本创建成功 ✨');
      await loadVersionList();
      setVersionDescription('');
    } catch (error) {
      message.error('版本创建失败');
    } finally {
      setIsCreatingVersion(false);
    }
  };

  const handleRestoreVersion = async (versionNumber: number) => {
    if (!currentFile) return;
    setIsRestoringVersion(true);
    try {
      await versionApi.restoreVersion(currentFile.id, versionNumber);
      await dispatch(updateFile({ fileId: currentFile.id, content: '' }));
      await dispatch(fetchFiles(id!));
      message.success(`已恢复到版本 ${versionNumber} ✨`);
      await loadVersionList();
    } catch (error) {
      message.error('版本恢复失败');
    } finally {
      setIsRestoringVersion(false);
    }
  };

  const handleDeleteVersion = async (versionNumber: number) => {
    if (!currentFile) return;
    try {
      await versionApi.deleteVersion(currentFile.id, versionNumber);
      message.success(`版本 ${versionNumber} 已删除`);
      await loadVersionList();
    } catch (error) {
      message.error('版本删除失败');
    }
  };

  const handleCompile = async () => {
    if (!currentFile) {
      message.error('请选择一个文件进行编译~');
      return;
    }
    setIsCompiling(true);
    setTerminalOutput('');
    try {
      const language = (currentFile.language || currentProject?.language || 'java').toUpperCase();
      const result = await compileApi.compile({ projectId: id!, mainFileId: currentFile.id, language });
      setTerminalOutput(result.executionOutput || result.compileOutput || result.errorOutput || result.errorMessage || '无输出');
      message.success(result.exitCode === 0 ? '编译成功 ✨' : '编译完成，存在错误');
    } catch (error) {
      setTerminalOutput('编译失败: ' + (error as Error).message);
      message.error('编译失败');
    } finally {
      setIsCompiling(false);
    }
  };

  const handleContentChange = (content: string) => {
    if (currentFile) {
      dispatch(updateFileContent({ fileId: currentFile.id, content }));
    }
  };

  const handleSave = async () => {
    if (!currentFile) return;
    setIsSaving(true);
    try {
      await dispatch(updateFile({ fileId: currentFile.id, content: currentFile.content })).unwrap();
      message.success('文件保存成功 ✨');
    } catch {
      message.error('文件保存失败');
    } finally {
      setIsSaving(false);
    }
  };

  // 快捷键绑定
  const shortcuts: KeyBinding[] = [
    { key: 's', ctrl: true, action: handleSave, description: '保存文件' },
    { key: 'b', ctrl: true, action: () => { if (!isCompiling) handleCompile(); }, description: '编译运行' },
    { key: 'f', ctrl: true, shift: true, action: handleFormatCode, description: '格式化代码' },
    { key: 'n', ctrl: true, action: () => setShowCreateFileModal(true), description: '新建文件' },
    { key: 'h', ctrl: true, action: () => { loadVersionList(); setShowVersionModal(true); }, description: '历史版本' },
    { key: 'k', ctrl: true, action: () => setShowShortcutsModal(true), description: '显示快捷键' },
  ];

  useKeyboardShortcuts(shortcuts);

  if (isLoading || !currentProject) {
    return (
      <div className="flex justify-center items-center h-screen cute-gradient-bg">
        <div className="animate-bounce-cute">
          <div className="w-20 h-20 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full flex items-center justify-center shadow-xl">
            <CodeOutlined className="text-white text-4xl" />
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="h-screen flex flex-col bg-gradient-to-br from-pink-50 via-white to-purple-50">
      <div className="h-16 bg-white/80 backdrop-blur-md border-b-2 border-pink-100 flex items-center justify-between px-6 shadow-sm">
        <div className="flex items-center gap-4">
          <div className="flex items-center gap-2">
            <div className="p-2 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full">
              <CodeOutlined className="text-white text-xl" />
            </div>
            <h2 className="text-xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600">
              {currentProject.name}
            </h2>
            <span className="text-sm text-gray-400">💕</span>
          </div>
          <Button
            icon={<SaveOutlined className="text-pink-500" />}
            onClick={handleSave}
            loading={isSaving}
            className="h-10 px-4 rounded-full bg-pink-50 hover:bg-pink-100 border-2 border-pink-200 text-pink-600 font-medium hover:shadow-md transition-all duration-300"
          >
            {isSaving ? '保存中...' : '保存 💾'}
          </Button>
          <Button
            icon={<PlayCircleOutlined className="text-purple-500" />}
            onClick={handleCompile}
            loading={isCompiling}
            className="h-10 px-4 rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none text-white font-medium hover:shadow-lg hover:-translate-y-0.5 transition-all duration-300"
          >
            {isCompiling ? '编译中...' : '编译运行 ▶'}
          </Button>
          <Button
            icon={<AlignLeftOutlined className="text-cyan-500" />}
            onClick={handleFormatCode}
            loading={isFormatting}
            className="h-10 px-4 rounded-full bg-cyan-50 hover:bg-cyan-100 border-2 border-cyan-200 text-cyan-600 font-medium hover:shadow-md transition-all duration-300"
          >
            {isFormatting ? '格式化中...' : '格式化 🎨'}
          </Button>
          <Button
            icon={<HistoryOutlined className="text-orange-500" />}
            onClick={() => {
              loadVersionList();
              setShowVersionModal(true);
            }}
            className="h-10 px-4 rounded-full bg-orange-50 hover:bg-orange-100 border-2 border-orange-200 text-orange-600 font-medium hover:shadow-md transition-all duration-300"
          >
            历史版本 📜
          </Button>
          <Button
            icon={<KeyOutlined className="text-indigo-500" />}
            onClick={() => setShowShortcutsModal(true)}
            className="h-10 px-4 rounded-full bg-indigo-50 hover:bg-indigo-100 border-2 border-indigo-200 text-indigo-600 font-medium hover:shadow-md transition-all duration-300"
          >
            快捷键 ⌨️
          </Button>
        </div>
        <div className="flex items-center gap-3">
          <Button
            icon={<PlusOutlined className="text-pink-500" />}
            onClick={() => setShowCreateFileModal(true)}
            className="h-10 px-4 rounded-full bg-pink-50 hover:bg-pink-100 border-2 border-pink-200 text-pink-600 font-medium hover:shadow-md transition-all duration-300"
          >
            新建文件 📁
          </Button>
          <Button
            icon={<UploadOutlined className="text-purple-500" />}
            onClick={() => fileInputRef.current?.click()}
            loading={isUploading}
            className="h-10 px-4 rounded-full bg-purple-50 hover:bg-purple-100 border-2 border-purple-200 text-purple-600 font-medium hover:shadow-md transition-all duration-300"
          >
            {isUploading ? '上传中...' : '上传文件 📤'}
          </Button>
          <input
            ref={fileInputRef}
            type="file"
            multiple
            accept=".java,.py,.js,.ts,.cpp,.go,.rs,.txt"
            onChange={handleFileUpload}
            className="hidden"
          />
          <Button
            icon={<ShareAltOutlined className="text-green-500" />}
            onClick={() => {
              loadShareList();
              setShowShareModal(true);
            }}
            className="h-10 px-4 rounded-full bg-green-50 hover:bg-green-100 border-2 border-green-200 text-green-600 font-medium hover:shadow-md transition-all duration-300"
          >
            分享项目 🔗
          </Button>
          <Button
            onClick={() => setShowThemeModal(true)}
            className="h-10 px-4 rounded-full border-2 hover:shadow-md transition-all duration-300"
            style={{
              backgroundColor: currentTheme.gradientStart,
              borderColor: currentTheme.borderColor,
              color: currentTheme.textColor,
            }}
          >
            🎨 主题
          </Button>
          <div className="flex items-center gap-1 px-3 py-1 bg-purple-50 rounded-full">
            <HeartOutlined className="text-pink-500" />
            <span className="text-sm text-purple-600 font-medium">在线</span>
          </div>
        </div>
      </div>

      <div className="flex flex-1 overflow-hidden">
        <div className="w-72 bg-white/60 backdrop-blur-sm border-r border-pink-100 flex flex-col shadow-sm">
          <div className="p-4 border-b border-pink-100">
            <div className="flex items-center gap-2">
              <span className="text-lg">📂</span>
              <span className="font-bold text-gray-700">文件结构</span>
              <span className="text-sm text-gray-400">({files.length})</span>
            </div>
          </div>
          <div className="flex-1 overflow-y-auto p-2">
            <FileTree
              files={files}
              currentFileId={currentFile?.id || null}
              onSelectFile={(fileId) => {
                dispatch({ type: 'editor/setActiveTab', payload: fileId });
              }}
              onDeleteFile={handleDeleteFile}
              onRenameFile={handleRenameFile}
            />
          </div>
        </div>

        <div className="flex-1 flex flex-col">
          <div className="flex-1 bg-white/40 backdrop-blur-sm m-3 rounded-2xl shadow-lg overflow-hidden border border-pink-100">
            <Editor file={currentFile} onChange={handleContentChange} />
          </div>
          <div className="h-52 mx-3 mb-3 bg-white/60 backdrop-blur-sm rounded-2xl shadow-lg overflow-hidden border border-pink-100">
            <Terminal output={terminalOutput} />
          </div>
        </div>

        <div className="w-52 bg-white/60 backdrop-blur-sm border-l border-pink-100 shadow-sm">
          <UserList />
        </div>
      </div>

      <Modal
        title={
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600 font-bold">
            ✧ 新建文件 ✧
          </span>
        }
        open={showCreateFileModal}
        onCancel={() => {
          setShowCreateFileModal(false);
          setShowTemplateTab(false);
          setSelectedTemplate(null);
          setNewFileName('');
        }}
        footer={[
          <Button key="back" onClick={() => {
            setShowCreateFileModal(false);
            setShowTemplateTab(false);
            setSelectedTemplate(null);
            setNewFileName('');
          }} className="rounded-full">
            取消 ❌
          </Button>,
          <Button 
            key="submit" 
            type="primary" 
            onClick={handleCreateFile}
            className="rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none"
          >
            创建 ✨
          </Button>,
        ]}
        className="rounded-2xl"
        width={500}
      >
        {/* 标签切换 */}
        <div className="flex gap-2 mb-4">
          <Button
            type={!showTemplateTab ? 'primary' : 'default'}
            onClick={() => {
              setShowTemplateTab(false);
              setSelectedTemplate(null);
            }}
            className={`rounded-full ${!showTemplateTab ? 'bg-pink-500 text-white' : 'bg-gray-100'}`}
          >
            空白文件
          </Button>
          <Button
            type={showTemplateTab ? 'primary' : 'default'}
            onClick={() => setShowTemplateTab(true)}
            icon={<BookOutlined />}
            className={`rounded-full ${showTemplateTab ? 'bg-gradient-to-r from-pink-500 to-purple-600 text-white' : 'bg-gray-100'}`}
          >
            从模板创建
          </Button>
        </div>

        {showTemplateTab ? (
          <div className="space-y-3">
            <label className="block text-sm font-medium text-gray-700">选择模板 🌸</label>
            <Select
              value={selectedTemplate}
              onChange={(value) => setSelectedTemplate(value)}
              placeholder="请选择一个模板"
              className="cute-input"
              showSearch
              optionFilterProp="children"
            >
              {templates.map((template) => (
                <Select.Option key={template.id} value={template.id}>
                  <div className="flex items-center justify-between">
                    <span>{template.name}</span>
                    <span className="text-xs text-gray-400 ml-4">{template.description}</span>
                  </div>
                </Select.Option>
              ))}
            </Select>
            {selectedTemplate && (
              <div className="mt-2 p-3 bg-pink-50 rounded-lg">
                <p className="text-xs text-gray-500">
                  提示：选择模板后，文件名将作为类名使用（如：Hello.java → 类名 Hello）
                </p>
              </div>
            )}
          </div>
        ) : (
          <div className="space-y-2">
            <label className="block text-sm font-medium text-gray-700">文件名 * 🌸</label>
            <Input
              value={newFileName}
              onChange={(e) => setNewFileName(e.target.value)}
              placeholder="请输入文件名~"
              className="cute-input"
            />
            <p className="text-xs text-gray-400">支持 .java, .py, .js, .ts 等格式</p>
          </div>
        )}

        {/* 文件名输入始终显示 */}
        <div className={`space-y-2 mt-4 ${showTemplateTab ? '' : ''}`}>
          <label className="block text-sm font-medium text-gray-700">文件名 * 📝</label>
          <Input
            value={newFileName}
            onChange={(e) => setNewFileName(e.target.value)}
            placeholder="请输入文件名~"
            className="cute-input"
          />
          <p className="text-xs text-gray-400">支持 .java, .py, .js, .ts 等格式</p>
        </div>
      </Modal>

      {/* 分享项目模态框 */}
      <Modal
        title={
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-green-500 to-blue-600 font-bold">
            ✧ 分享项目 ✧
          </span>
        }
        open={showShareModal}
        onCancel={() => setShowShareModal(false)}
        footer={null}
        className="rounded-2xl"
        width={700}
      >
        <div className="space-y-6">
          {/* 创建新分享链接 */}
          <div className="p-4 bg-green-50 rounded-xl">
            <h4 className="font-bold text-green-700 mb-3">🔗 创建新分享链接</h4>
            <div className="space-y-3">
              <div className="flex items-center gap-3">
                <label className="w-24 text-sm font-medium text-gray-600">权限</label>
                <Select
                  value={sharePermission}
                  onChange={(value) => setSharePermission(value)}
                  className="w-40"
                >
                  <Select.Option value="READ_ONLY">只读权限</Select.Option>
                  <Select.Option value="READ_WRITE">读写权限</Select.Option>
                </Select>
              </div>
              <div className="flex items-center gap-3">
                <label className="w-24 text-sm font-medium text-gray-600">有效期</label>
                <Select
                  value={expireHours}
                  onChange={(value) => setExpireHours(value)}
                  placeholder="永久有效"
                  className="w-40"
                >
                  <Select.Option value={1}>1小时</Select.Option>
                  <Select.Option value={24}>24小时</Select.Option>
                  <Select.Option value={168}>7天</Select.Option>
                  <Select.Option value={720}>30天</Select.Option>
                </Select>
              </div>
              <Button
                type="primary"
                onClick={handleCreateShare}
                className="rounded-full bg-gradient-to-r from-green-500 to-blue-600 border-none"
              >
                创建分享链接 ✨
              </Button>
            </div>
          </div>

          {/* 已创建的分享链接列表 */}
          <div>
            <h4 className="font-bold text-gray-700 mb-3">📋 已创建的分享链接</h4>
            {shareList.length === 0 ? (
              <p className="text-center text-gray-400 py-4">暂无分享链接</p>
            ) : (
              <Table
                dataSource={shareList}
                pagination={false}
                bordered={false}
                className="cute-table"
                columns={[
                  {
                    title: '链接',
                    dataIndex: 'shareUrl',
                    key: 'shareUrl',
                    render: (url: string) => (
                      <div className="flex items-center gap-2">
                        <LinkOutlined className="text-blue-500" />
                        <span className="text-sm text-blue-600 truncate max-w-[200px]">{url}</span>
                      </div>
                    ),
                  },
                  {
                    title: '权限',
                    dataIndex: 'permission',
                    key: 'permission',
                    render: (permission: string) => (
                      <span className={`text-xs px-2 py-1 rounded-full ${permission === 'READ_ONLY' ? 'bg-gray-100 text-gray-600' : 'bg-green-100 text-green-600'}`}>
                        {permission === 'READ_ONLY' ? '只读' : '读写'}
                      </span>
                    ),
                  },
                  {
                    title: '有效期',
                    dataIndex: 'expireTime',
                    key: 'expireTime',
                    render: (expireTime: string | null) => (
                      <span className="text-sm text-gray-500">
                        {expireTime ? new Date(expireTime).toLocaleString() : '永久'}
                      </span>
                    ),
                  },
                  {
                    title: '访问次数',
                    dataIndex: 'visitCount',
                    key: 'visitCount',
                    render: (count: number) => (
                      <span className="text-sm text-gray-500">👁️ {count}</span>
                    ),
                  },
                  {
                    title: '操作',
                    key: 'actions',
                    render: (_, record: ShareInfo) => (
                      <div className="flex items-center gap-2">
                        <Button
                          icon={<CopyOutlined />}
                          size="small"
                          onClick={() => handleCopyShareUrl(record.shareUrl)}
                          className={`rounded-full ${copiedShareUrl === record.shareUrl ? 'bg-green-100 text-green-600' : 'bg-blue-50 text-blue-600'}`}
                        >
                          {copiedShareUrl === record.shareUrl ? '已复制' : '复制'}
                        </Button>
                        <Button
                          icon={<DashOutlined />}
                          size="small"
                          onClick={() => handleDeleteShare(record.id)}
                          className="rounded-full bg-red-50 text-red-600"
                        >
                          删除
                        </Button>
                      </div>
                    ),
                  },
                ]}
              />
            )}
          </div>
        </div>
      )</Modal>

      {/* 快捷键帮助模态框 */}
      <Modal
        title={
          <div className="flex items-center gap-2">
            <KeyOutlined className="text-indigo-500" />
            <span className="text-lg font-bold text-gray-800">快捷键帮助</span>
            <span className="text-sm text-gray-400">⌨️</span>
          </div>
        }
        open={showShortcutsModal}
        onCancel={() => setShowShortcutsModal(false)}
        width={500}
        className="cute-modal"
      >
        <div className="space-y-4">
          {[
            { keys: ['Ctrl', 'S'], description: '保存文件' },
            { keys: ['Ctrl', 'B'], description: '编译运行' },
            { keys: ['Ctrl', 'Shift', 'F'], description: '格式化代码' },
            { keys: ['Ctrl', 'N'], description: '新建文件' },
            { keys: ['Ctrl', 'H'], description: '历史版本' },
            { keys: ['Ctrl', 'K'], description: '显示快捷键' },
          ].map((shortcut, index) => (
            <div key={index} className="flex items-center justify-between py-3 border-b border-gray-100">
              <span className="text-gray-600">{shortcut.description}</span>
              <div className="flex items-center gap-1">
                {shortcut.keys.map((key, i) => (
                  <span key={i}>
                    <kbd className="px-3 py-1.5 bg-gray-100 text-gray-700 rounded-lg text-sm font-medium border border-gray-200 shadow-sm">
                      {key}
                    </kbd>
                    {i < shortcut.keys.length - 1 && (
                      <span className="mx-1 text-gray-400">+</span>
                    )}
                  </span>
                ))}
              </div>
            </div>
          ))}
        </div>
      </Modal>

      {/* 主题切换模态框 */}
      <Modal
        title={
          <div className="flex items-center gap-2">
            <span className="text-2xl">🎨</span>
            <span className="text-lg font-bold text-gray-800">主题选择</span>
            <span className="text-sm text-gray-400">更换你的编辑器外观</span>
          </div>
        }
        open={showThemeModal}
        onCancel={() => setShowThemeModal(false)}
        width={600}
        className="cute-modal"
      >
        <div className="grid grid-cols-2 gap-4">
          {availableThemes.map((theme: ThemeConfig) => (
            <div
              key={theme.name}
              onClick={() => {
                setTheme(theme.name as ThemeName);
                setShowThemeModal(false);
              }}
              className={`p-4 rounded-xl cursor-pointer transition-all duration-300 hover:scale-105 ${
                themeName === theme.name ? 'ring-4 ring-offset-2' : ''
              }`}
              style={{
                backgroundColor: theme.backgroundColor,
                borderColor: theme.borderColor,
                borderWidth: '2px',
                borderStyle: 'solid',
                boxShadow: themeName === theme.name ? `0 0 0 4px ${theme.primaryColor}40` : 'none',
              }}
            >
              <div className="flex items-center gap-3 mb-2">
                <div
                  className="w-10 h-10 rounded-full flex items-center justify-center"
                  style={{
                    background: `linear-gradient(135deg, ${theme.primaryColor} 0%, ${theme.secondaryColor} 100%)`,
                  }}
                >
                  <span className="text-white text-lg">✦</span>
                </div>
                <div>
                  <h4
                    className="font-bold"
                    style={{ color: theme.textColor }}
                  >
                    {theme.displayName}
                  </h4>
                  <p
                    className="text-sm"
                    style={{ color: theme.textColor }}
                  >
                    {theme.description}
                  </p>
                </div>
              </div>
              {themeName === theme.name && (
                <div className="flex items-center gap-1 text-sm" style={{ color: theme.successColor }}>
                  <span>✓</span>
                  <span>当前使用</span>
                </div>
              )}
            </div>
          ))}
        </div>
      </Modal>

      {/* 历史版本模态框 */}
      <Modal
        title={
          <div className="flex items-center gap-2">
            <HistoryOutlined className="text-orange-500" />
            <span className="text-lg font-bold text-gray-800">历史版本管理</span>
            <span className="text-sm text-gray-400">📜</span>
          </div>
        }
        open={showVersionModal}
        onCancel={() => setShowVersionModal(false)}
        width={800}
        className="cute-modal"
      >
        <div className="space-y-6">
          {/* 创建新版本 */}
          <div className="p-4 bg-orange-50 rounded-xl">
            <h4 className="font-bold text-gray-700 mb-3 flex items-center gap-2">
              <TagOutlined className="text-orange-500" />
              创建新版本
            </h4>
            <div className="flex gap-3">
              <Input
                placeholder="添加版本描述（可选）"
                value={versionDescription}
                onChange={(e) => setVersionDescription(e.target.value)}
                className="flex-1 rounded-full"
              />
              <Button
                type="primary"
                onClick={handleCreateVersion}
                loading={isCreatingVersion}
                className="rounded-full bg-gradient-to-r from-orange-500 to-red-500 border-none"
              >
                {isCreatingVersion ? '创建中...' : '创建版本 ✨'}
              </Button>
            </div>
          </div>

          {/* 版本列表 */}
          <div>
            <h4 className="font-bold text-gray-700 mb-3">📋 版本历史</h4>
            {versionList.length === 0 ? (
              <p className="text-center text-gray-400 py-8">暂无版本记录</p>
            ) : (
              <Table
                dataSource={versionList}
                pagination={false}
                bordered={false}
                className="cute-table"
                columns={[
                  {
                    title: '版本号',
                    dataIndex: 'versionNumber',
                    key: 'versionNumber',
                    render: (num: number, record: VersionInfo) => (
                      <div className="flex items-center gap-2">
                        <span className={`text-lg font-bold ${record.isMajor ? 'text-red-500' : 'text-gray-600'}`}>
                          v{num}
                        </span>
                        {record.isMajor && (
                          <TagOutlined className="text-red-500" />
                        )}
                      </div>
                    ),
                  },
                  {
                    title: '描述',
                    dataIndex: 'description',
                    key: 'description',
                    render: (desc: string) => (
                      <span className="text-sm text-gray-500">
                        {desc || '无描述'}
                      </span>
                    ),
                  },
                  {
                    title: '修改者',
                    dataIndex: 'modifiedBy',
                    key: 'modifiedBy',
                    render: (user: string) => (
                      <span className="text-sm text-gray-600">{user}</span>
                    ),
                  },
                  {
                    title: '时间',
                    dataIndex: 'createdAt',
                    key: 'createdAt',
                    render: (time: string) => (
                      <div className="flex items-center gap-1 text-sm text-gray-500">
                        <ClockCircleOutlined />
                        {new Date(time).toLocaleString('zh-CN')}
                      </div>
                    ),
                  },
                  {
                    title: '操作',
                    key: 'actions',
                    render: (_, record: VersionInfo) => (
                      <div className="flex items-center gap-2">
                        <Button
                          icon={<UndoOutlined />}
                          size="small"
                          onClick={() => handleRestoreVersion(record.versionNumber)}
                          loading={isRestoringVersion}
                          className="rounded-full bg-green-50 text-green-600"
                        >
                          恢复
                        </Button>
                        <Button
                          icon={<DashOutlined />}
                          size="small"
                          onClick={() => handleDeleteVersion(record.versionNumber)}
                          className="rounded-full bg-red-50 text-red-600"
                        >
                          删除
                        </Button>
                      </div>
                    ),
                  },
                ]}
              />
            )}
          </div>
        </div>
      </Modal>
    </div>
  );
}

export default ProjectEditor;
