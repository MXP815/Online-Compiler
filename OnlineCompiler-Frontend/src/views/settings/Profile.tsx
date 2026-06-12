import { useState, useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { Button, Card, Input, Upload, message, Modal, Form, Divider } from 'antd';
import { LogoutOutlined, UserOutlined, MailOutlined, CalendarOutlined, EditOutlined, LockOutlined, CameraOutlined, CheckOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { logout } from '@/store/authSlice';
import { userApi } from '@/api/user';
import type { RootState, AppDispatch } from '@/store';
import type { UpdateUserRequest, ChangePasswordRequest } from '@/types/api';

function Profile() {
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { user } = useSelector((state: RootState) => state.auth);
  const [profile, setProfile] = useState<{ username: string; email: string; avatarUrl?: string; createdAt?: string } | null>(null);
  const [isEditing, setIsEditing] = useState(false);
  const [showChangePasswordModal, setShowChangePasswordModal] = useState(false);
  const [form] = Form.useForm();
  const [passwordForm] = Form.useForm();
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      const response = await userApi.getCurrentUser();
      setProfile({
        username: response.username,
        email: response.email,
        avatarUrl: response.avatarUrl,
        createdAt: response.createdAt,
      });
    } catch (error) {
      message.error('获取用户信息失败');
    }
  };

  const handleLogout = async () => {
    await dispatch(logout());
    navigate('/login');
  };

  const handleSave = async () => {
    if (!profile) return;
    setIsLoading(true);
    try {
      const data: UpdateUserRequest = {};
      const values = form.getFieldsValue();
      if (values.username && values.username !== profile.username) {
        data.username = values.username;
      }
      if (values.email && values.email !== profile.email) {
        data.email = values.email;
      }
      
      if (Object.keys(data).length > 0) {
        const response = await userApi.updateUser(data);
        setProfile({
          username: response.username,
          email: response.email,
          avatarUrl: response.avatarUrl,
        });
        message.success('资料更新成功 ✨');
      }
      setIsEditing(false);
    } catch (error) {
      message.error('更新失败');
    } finally {
      setIsLoading(false);
    }
  };

  const handleAvatarUpload = async (file: File) => {
    try {
      const response = await userApi.uploadAvatar(file);
      setProfile(prev => ({
        ...prev!,
        avatarUrl: response.avatarUrl,
      }));
      message.success('头像上传成功 ✨');
    } catch (error) {
      message.error('头像上传失败');
    }
  };

  const handleChangePassword = async () => {
    try {
      const values = passwordForm.getFieldsValue() as ChangePasswordRequest;
      await userApi.changePassword(values);
      message.success('密码修改成功 ✨');
      setShowChangePasswordModal(false);
      passwordForm.resetFields();
    } catch (error) {
      message.error('密码修改失败');
    }
  };

  if (!user || !profile) {
    return (
      <div className="flex justify-center items-center h-screen cute-gradient-bg">
        <div className="text-center">
          <div className="w-16 h-16 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full flex items-center justify-center mx-auto mb-4 animate-bounce-cute">
            <UserOutlined className="text-white text-3xl" />
          </div>
          <p className="text-gray-500">加载中...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600">
          💕 个人中心 💕
        </h1>
        <Button
          danger
          icon={<LogoutOutlined />}
          onClick={handleLogout}
          className="rounded-full px-6"
        >
          退出登录
        </Button>
      </div>

      <Card className="max-w-2xl shadow-xl rounded-2xl border-2 border-pink-100">
        {/* 头像区域 */}
        <div className="flex items-center gap-6 mb-6 pb-6 border-b border-pink-100">
          <div className="relative">
            <div className="w-24 h-24 rounded-full overflow-hidden border-4 border-pink-200 shadow-lg">
              {profile.avatarUrl ? (
                <img
                  src={`http://localhost:8081${profile.avatarUrl}`}
                  alt="头像"
                  className="w-full h-full object-cover"
                />
              ) : (
                <div className="w-full h-full bg-gradient-to-br from-pink-300 to-purple-300 flex items-center justify-center">
                  <UserOutlined className="text-white text-4xl" />
                </div>
              )}
            </div>
            <Upload
              accept="image/*"
              showUploadList={false}
              beforeUpload={(file) => {
                handleAvatarUpload(file);
                return false;
              }}
              className="absolute -bottom-2 -right-2"
            >
              <Button
                icon={<CameraOutlined />}
                size="small"
                className="rounded-full bg-pink-500 hover:bg-pink-600 text-white border-none shadow-lg"
              />
            </Upload>
          </div>
          <div>
            <h2 className="text-xl font-bold text-gray-800">{profile.username}</h2>
            <p className="text-gray-500 flex items-center gap-1">
              <MailOutlined className="text-pink-400" />
              {profile.email}
            </p>
          </div>
        </div>

        {/* 基本信息 */}
        <div className="mb-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-semibold text-gray-700 flex items-center gap-2">
              <EditOutlined className="text-pink-500" />
              基本信息
            </h3>
            {isEditing ? (
              <div className="flex gap-2">
                <Button
                  onClick={() => {
                    setIsEditing(false);
                    form.resetFields();
                  }}
                  className="rounded-full"
                >
                  取消
                </Button>
                <Button
                  type="primary"
                  onClick={handleSave}
                  loading={isLoading}
                  className="rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none"
                >
                  保存 ✨
                </Button>
              </div>
            ) : (
              <Button
                onClick={() => {
                  form.setFieldsValue({
                    username: profile.username,
                    email: profile.email,
                  });
                  setIsEditing(true);
                }}
                icon={<EditOutlined />}
                className="rounded-full bg-pink-50 hover:bg-pink-100 text-pink-600 border-2 border-pink-200"
              >
                编辑资料
              </Button>
            )}
          </div>

          <Form form={form} layout="vertical">
            <div className="grid grid-cols-2 gap-4">
              <Form.Item
                label="用户名 🌸"
                name="username"
                rules={[{ required: true, message: '请输入用户名' }]}
              >
                <Input
                  disabled={!isEditing}
                  className="cute-input"
                  prefix={<UserOutlined className="text-pink-400" />}
                  placeholder="请输入用户名"
                />
              </Form.Item>
              <Form.Item
                label="邮箱 📧"
                name="email"
                rules={[{ required: true, type: 'email', message: '请输入有效的邮箱' }]}
              >
                <Input
                  disabled={!isEditing}
                  className="cute-input"
                  prefix={<MailOutlined className="text-pink-400" />}
                  placeholder="请输入邮箱"
                />
              </Form.Item>
            </div>
          </Form>

          <div className="mt-4 pt-4 border-t border-gray-100">
            {profile?.createdAt && (
              <div className="flex items-center gap-2 text-gray-500">
                <CalendarOutlined className="text-purple-400" />
                <span>注册时间：{new Date(profile.createdAt).toLocaleString()}</span>
              </div>
            )}
          </div>
        </div>

        <Divider className="my-4" />

        {/* 修改密码 */}
        <div>
          <h3 className="font-semibold text-gray-700 flex items-center gap-2 mb-4">
            <LockOutlined className="text-pink-500" />
            安全设置
          </h3>
          <Button
            onClick={() => setShowChangePasswordModal(true)}
            className="w-full rounded-full bg-gradient-to-r from-purple-500 to-pink-600 hover:shadow-lg transition-all duration-300 text-white font-medium"
          >
            修改密码 🔐
          </Button>
        </div>
      </Card>

      {/* 修改密码弹窗 */}
      <Modal
        title={
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600 font-bold">
            ✧ 修改密码 ✧
          </span>
        }
        open={showChangePasswordModal}
        onCancel={() => {
          setShowChangePasswordModal(false);
          passwordForm.resetFields();
        }}
        footer={[
          <Button key="back" onClick={() => setShowChangePasswordModal(false)} className="rounded-full">
            取消 ❌
          </Button>,
          <Button
            key="submit"
            type="primary"
            onClick={handleChangePassword}
            className="rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none"
          >
            确认修改 ✨
          </Button>,
        ]}
        className="rounded-2xl"
      >
        <Form form={passwordForm} layout="vertical">
          <Form.Item
            label="旧密码"
            name="oldPassword"
            rules={[{ required: true, message: '请输入旧密码' }]}
          >
            <Input.Password
              className="cute-input"
              placeholder="请输入旧密码"
            />
          </Form.Item>
          <Form.Item
            label="新密码"
            name="newPassword"
            rules={[
              { required: true, message: '请输入新密码' },
              { min: 6, message: '密码长度至少为6位' },
            ]}
          >
            <Input.Password
              className="cute-input"
              placeholder="请输入新密码（至少6位）"
            />
          </Form.Item>
          <Form.Item
            label="确认密码"
            name="confirmPassword"
            dependencies={['newPassword']}
            rules={[
              { required: true, message: '请确认密码' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('newPassword') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致'));
                },
              }),
            ]}
          >
            <Input.Password
              className="cute-input"
              placeholder="请再次输入新密码"
            />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default Profile;
