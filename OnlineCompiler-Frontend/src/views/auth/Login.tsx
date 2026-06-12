import { useDispatch, useSelector } from 'react-redux';
import { Button, Card, Form, Input, message, Typography } from 'antd';
import { UserOutlined, LockOutlined, StarOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '@/store/authSlice';
import type { RootState, AppDispatch } from '@/store';

const { Title } = Typography;

function Login() {
  const [form] = Form.useForm();
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { isLoading, error } = useSelector((state: RootState) => state.auth);

  const handleSubmit = async (values: { usernameOrEmail: string; password: string }) => {
    try {
      console.log('登录表单数据:', values);
      const result = await dispatch(login(values)).unwrap();
      console.log('登录成功结果:', result);
      message.success('登录成功 ✨');
      window.location.href = '/';
    } catch (err) {
      console.error('登录失败:', err);
      message.error(error || '登录失败');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center cute-gradient-bg p-4">
      <Card className="w-full max-w-md shadow-2xl rounded-3xl border-4 border-pink-200">
        <div className="text-center mb-6">
          <div className="inline-block p-4 bg-gradient-to-br from-pink-400 to-purple-500 rounded-full mb-4 animate-bounce-cute">
            <StarOutlined className="text-white text-4xl" />
          </div>
          <Title level={2} className="text-transparent bg-clip-text bg-gradient-to-r from-pink-500 to-purple-600 text-shadow-lg">
            ✧ 在线协同编译器 ✧
          </Title>
          <p className="text-gray-600 mt-2">可爱编程，快乐学习~ 💕</p>
        </div>
        
        <Form form={form} onFinish={handleSubmit}>
          <Form.Item
            name="usernameOrEmail"
            rules={[{ required: true, message: '请输入用户名或邮箱~' }]}
          >
            <Input
              prefix={<UserOutlined className="text-pink-400" />}
              placeholder="用户名或邮箱 🌸"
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
          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              size="large"
              className="w-full h-12 rounded-full bg-gradient-to-r from-pink-500 to-purple-600 border-none shadow-lg hover:shadow-xl hover:-translate-y-1 transition-all duration-300 text-white font-bold"
              loading={isLoading}
            >
              {isLoading ? '登录中...' : '登录 ✨'}
            </Button>
          </Form.Item>
        </Form>
        <p className="text-center text-gray-600 mt-6">
          还没有账号？ <Link to="/register" className="text-pink-500 hover:text-purple-500 font-bold transition-colors">立即注册 🎀</Link>
        </p>
        
        <div className="flex justify-center gap-2 mt-4">
          <span className="text-2xl animate-sparkle">✧</span>
          <span className="text-xl animate-sparkle" style={{animationDelay: '0.3s'}}>❀</span>
          <span className="text-2xl animate-sparkle" style={{animationDelay: '0.6s'}}>✦</span>
          <span className="text-xl animate-sparkle" style={{animationDelay: '0.9s'}}>❀</span>
          <span className="text-2xl animate-sparkle" style={{animationDelay: '1.2s'}}>✧</span>
        </div>
      </Card>
    </div>
  );
}

export default Login;