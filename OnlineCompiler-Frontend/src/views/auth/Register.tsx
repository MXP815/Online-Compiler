import { useDispatch, useSelector } from 'react-redux';
import { Button, Card, Form, Input, message, Typography } from 'antd';
import { UserOutlined, LockOutlined, MailOutlined, HeartOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { register } from '@/store/authSlice';
import type { RootState, AppDispatch } from '@/store';

const { Title } = Typography;

function Register() {
  const [form] = Form.useForm();
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { isLoading, error } = useSelector((state: RootState) => state.auth);

  const handleSubmit = async (values: {
    username: string;
    email: string;
    password: string;
    confirmPassword: string;
  }) => {
    if (values.password !== values.confirmPassword) {
      message.error('两次输入的密码不一致~');
      return;
    }
    try {
      await dispatch(register(values)).unwrap();
      message.success('注册成功 ✨');
      navigate('/');
    } catch {
      message.error(error || '注册失败');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center cute-gradient-bg p-4">
      <Card className="w-full max-w-md shadow-2xl rounded-3xl border-4 border-pink-200">
        <div className="text-center mb-6">
          <div className="inline-block p-4 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full mb-4 animate-bounce-cute">
            <HeartOutlined className="text-white text-4xl" />
          </div>
          <Title level={2} className="text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600 text-shadow-lg">
            ✧ 创建账号 ✧
          </Title>
          <p className="text-gray-600 mt-2">加入我们，一起快乐编程~ 💕</p>
        </div>
        
        <Form form={form} onFinish={handleSubmit}>
          <Form.Item
            name="username"
            rules={[{ required: true, message: '请输入用户名~' }]}
          >
            <Input
              prefix={<UserOutlined className="text-pink-400" />}
              placeholder="用户名 🌸"
              size="large"
              className="cute-input"
            />
          </Form.Item>
          <Form.Item
            name="email"
            rules={[
              { required: true, message: '请输入邮箱~' },
              { type: 'email', message: '请输入有效的邮箱地址~' },
            ]}
          >
            <Input
              prefix={<MailOutlined className="text-blue-400" />}
              placeholder="邮箱 📧"
              size="large"
              className="cute-input"
            />
          </Form.Item>
          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码~' }]}
          >
            <Input.Password
              prefix={<LockOutlined className="text-purple-400" />}
              placeholder="密码 🔒"
              size="large"
              className="cute-input"
            />
          </Form.Item>
          <Form.Item
            name="confirmPassword"
            rules={[{ required: true, message: '请确认密码~' }]}
          >
            <Input.Password
              prefix={<LockOutlined className="text-purple-400" />}
              placeholder="确认密码 🔑"
              size="large"
              className="cute-input"
            />
          </Form.Item>
          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              size="large"
              className="w-full h-12 rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none shadow-lg hover:shadow-xl hover:-translate-y-1 transition-all duration-300 text-white font-bold"
              loading={isLoading}
            >
              {isLoading ? '注册中...' : '注册 🎀'}
            </Button>
          </Form.Item>
        </Form>
        <p className="text-center text-gray-600 mt-6">
          已有账号？ <Link to="/login" className="text-pink-500 hover:text-purple-500 font-bold transition-colors">立即登录 ✨</Link>
        </p>
        
        <div className="flex justify-center gap-2 mt-4">
          <span className="text-2xl animate-sparkle">❀</span>
          <span className="text-xl animate-sparkle" style={{animationDelay: '0.3s'}}>✧</span>
          <span className="text-2xl animate-sparkle" style={{animationDelay: '0.6s'}}>💕</span>
          <span className="text-xl animate-sparkle" style={{animationDelay: '0.9s'}}>✧</span>
          <span className="text-2xl animate-sparkle" style={{animationDelay: '1.2s'}}>❀</span>
        </div>
      </Card>
    </div>
  );
}

export default Register;