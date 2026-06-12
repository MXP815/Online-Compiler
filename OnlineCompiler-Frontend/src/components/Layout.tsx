import { useSelector } from 'react-redux';
import { Outlet, useNavigate } from 'react-router-dom';
import { Menu, Avatar, Dropdown } from 'antd';
import { HomeOutlined, UserOutlined, SettingOutlined, LogoutOutlined, CodeOutlined } from '@ant-design/icons';
import { useDispatch } from 'react-redux';
import { logout } from '@/store/authSlice';
import type { RootState, AppDispatch } from '@/store';

function Layout() {
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { user } = useSelector((state: RootState) => state.auth);

  const handleLogout = async () => {
    await dispatch(logout());
    navigate('/login');
  };

  const menuItems = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人中心',
      onClick: () => navigate('/profile'),
    },
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: '设置',
      onClick: () => navigate('/settings'),
    },
    {
      type: 'divider' as const,
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
      danger: true,
    },
  ];

  const sidebarItems = [
    {
      key: '/',
      icon: <HomeOutlined />,
      label: '项目列表',
      onClick: () => navigate('/'),
    },
    {
      key: '/editor',
      icon: <CodeOutlined />,
      label: '代码编辑器',
      onClick: () => {},
      disabled: true,
    },
  ];

  return (
    <div className="min-h-screen flex">
      <div className="w-64 bg-gray-800 text-white flex flex-col">
        <div className="h-16 flex items-center justify-center border-b border-gray-700">
          <CodeOutlined className="text-xl mr-2" />
          <span className="font-bold text-lg">在线编译器</span>
        </div>
        <Menu
          mode="inline"
          items={sidebarItems}
          className="flex-1 border-none"
          style={{ backgroundColor: 'transparent' }}
        />
      </div>

      <div className="flex-1 flex flex-col">
        <header className="h-14 bg-white border-b flex items-center justify-between px-4">
          <div className="flex items-center gap-4">
            <span className="font-semibold text-lg">{user?.username}</span>
          </div>
          <Dropdown menu={{ items: menuItems }}>
            <div className="flex items-center gap-2 cursor-pointer">
              <Avatar icon={<UserOutlined />} />
              <span>{user?.username}</span>
            </div>
          </Dropdown>
        </header>
        <main className="flex-1 bg-gray-100 overflow-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default Layout;