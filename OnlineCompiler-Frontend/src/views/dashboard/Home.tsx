import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Button, Card, Col, Empty, Input, message, Modal, Row, Tag } from 'antd';
import { PlusOutlined, SearchOutlined, FolderOpenOutlined, UserOutlined, CalendarOutlined, StarOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { fetchProjects, createProject } from '@/store/projectSlice';
import type { RootState, AppDispatch } from '@/store';
import type { CreateProjectRequest } from '@/types/api';
import type { Project } from '@/types/model';

const LANGUAGES = [
  { value: 'java', label: 'Java', color: '#FF6B9D' },
  { value: 'python', label: 'Python', color: '#7B68EE' },
  { value: 'javascript', label: 'JavaScript', color: '#FFD93D' },
  { value: 'typescript', label: 'TypeScript', color: '#00D4FF' },
];

function Home() {
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { projects, isLoading } = useSelector((state: RootState) => state.project);
  const [searchTerm, setSearchTerm] = useState('');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [formData, setFormData] = useState<CreateProjectRequest>({
    name: '',
    description: '',
    language: 'java',
  });

  useEffect(() => {
    dispatch(fetchProjects());
  }, [dispatch]);

  const filteredProjects = projects.filter((project: Project) =>
    project.name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const handleCreateProject = async () => {
    if (!formData.name.trim()) {
      message.error('请输入项目名称~');
      return;
    }
    try {
      console.log('创建项目请求数据:', formData);
      const result = await dispatch(createProject(formData)).unwrap();
      console.log('创建项目成功:', result);
      message.success('项目创建成功 ✨');
      setShowCreateModal(false);
      setFormData({ name: '', description: '', language: 'java' });
    } catch (error) {
      console.error('创建项目失败:', error);
      message.error('项目创建失败: ' + (error as Error).message);
    }
  };

  const getLanguageTag = (language: string) => {
    const lang = LANGUAGES.find((l) => l.value === language);
    return lang ? (
      <Tag style={{ backgroundColor: lang.color, color: lang.color === '#FFD93D' ? '#333' : 'white', borderRadius: '12px', padding: '4px 12px', fontWeight: 'bold' }}>
        {lang.label}
      </Tag>
    ) : null;
  };

  return (
    <div className="p-6 cute-gradient-bg min-h-screen">
      <div className="flex justify-between items-center mb-6">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full">
            <StarOutlined className="text-white text-xl" />
          </div>
          <div>
            <h1 className="text-3xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600">
              ✧ 我的项目 ✧
            </h1>
            <p className="text-gray-600 text-sm">开启你的编程之旅~ 💕</p>
          </div>
        </div>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setShowCreateModal(true)}
          className="h-12 px-6 rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none shadow-lg hover:shadow-xl hover:-translate-y-1 transition-all duration-300 text-white font-bold"
        >
          创建项目 🎀
        </Button>
      </div>

      <Input
        placeholder="搜索项目~ 🔍"
        prefix={<SearchOutlined className="text-pink-400" />}
        value={searchTerm}
        onChange={(e) => setSearchTerm(e.target.value)}
        className="mb-6 cute-input"
      />

      {isLoading ? (
        <div className="flex justify-center py-12">
          <div className="animate-bounce-cute">
            <div className="w-16 h-16 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full flex items-center justify-center">
              <StarOutlined className="text-white text-3xl" />
            </div>
          </div>
        </div>
      ) : filteredProjects.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-16">
          <div className="mb-4">
            <Empty 
              description={
                <span className="text-gray-500">
                  暂无项目~ <br />
                  <span className="text-pink-500 font-bold">点击右上角创建你的第一个项目吧！✨</span>
                </span>
              } 
            />
          </div>
          <div className="flex gap-2">
            <span className="text-2xl animate-sparkle">❀</span>
            <span className="text-xl animate-sparkle" style={{animationDelay: '0.3s'}}>✧</span>
            <span className="text-2xl animate-sparkle" style={{animationDelay: '0.6s'}}>💕</span>
          </div>
        </div>
      ) : (
        <Row gutter={[16, 16]}>
          {filteredProjects.map((project: Project, index) => (
            <Col key={project.id} xs={24} sm={12} lg={8} xl={6}>
              <Card
                hoverable
                className="cursor-pointer shadow-xl rounded-2xl border-2 border-pink-100 hover:border-pink-300 transition-all duration-300 hover:-translate-y-2 overflow-hidden"
                onClick={() => navigate(`/projects/${project.id}`)}
                style={{animationDelay: `${index * 0.1}s`}}
              >
                <div className="relative">
                  <div className="absolute top-0 right-0 opacity-20">
                    <StarOutlined className="text-4xl text-pink-400" />
                  </div>
                  <div className="flex items-start justify-between mb-3">
                    <div className="p-3 bg-gradient-to-br from-pink-100 to-purple-100 rounded-xl">
                      <FolderOpenOutlined className="text-xl text-pink-500" />
                    </div>
                    {getLanguageTag(project.language)}
                  </div>
                  <h3 className="font-bold text-lg mb-2 text-gray-800">{project.name}</h3>
                  <p className="text-gray-500 text-sm mb-4 line-clamp-2">{project.description}</p>
                  <div className="flex items-center gap-4 text-xs text-gray-400">
                    <span className="flex items-center gap-1">
                      <UserOutlined className="text-pink-400" />
                      <span className="font-medium">{(project.collaborators?.length || 0) + 1} 人</span>
                    </span>
                    <span className="flex items-center gap-1">
                      <CalendarOutlined className="text-purple-400" />
                      {new Date(project.createdAt).toLocaleDateString()}
                    </span>
                  </div>
                </div>
              </Card>
            </Col>
          ))}
        </Row>
      )}

      <Modal
        title={
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600 font-bold">
            ✧ 创建新项目 ✧
          </span>
        }
        open={showCreateModal}
        onCancel={() => setShowCreateModal(false)}
        footer={[
          <Button key="back" onClick={() => setShowCreateModal(false)} className="rounded-full">
            取消 ❌
          </Button>,
          <Button 
            key="submit" 
            type="primary" 
            onClick={handleCreateProject}
            className="rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none"
          >
            创建 ✨
          </Button>,
        ]}
        className="rounded-2xl"
      >
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-2 text-gray-700">项目名称 * 🌸</label>
            <Input
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              placeholder="请输入项目名称~"
              className="cute-input"
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-2 text-gray-700">项目描述 📝</label>
            <Input.TextArea
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              placeholder="描述一下你的项目吧~"
              rows={3}
              className="cute-input resize-none"
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-2 text-gray-700">编程语言 💻</label>
            <div className="flex flex-wrap gap-3">
              {LANGUAGES.map((lang) => (
                <Tag
                  key={lang.value}
                  style={{ 
                    backgroundColor: formData.language === lang.value ? lang.color : '#ffe4ec', 
                    color: formData.language === lang.value ? (lang.color === '#FFD93D' ? '#333' : 'white') : '#ff6b9d',
                    borderRadius: '16px', 
                    padding: '6px 16px', 
                    fontWeight: 'bold',
                    cursor: 'pointer',
                    border: formData.language === lang.value ? 'none' : '2px solid #ffb6c1',
                    transition: 'all 0.3s ease'
                  }}
                  onClick={() => setFormData({ ...formData, language: lang.value })}
                  className={formData.language === lang.value ? 'scale-110 shadow-lg' : 'hover:scale-105'}
                >
                  {lang.label}
                </Tag>
              ))}
            </div>
          </div>
        </div>
      </Modal>
    </div>
  );
}

export default Home;