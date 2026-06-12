import { useSelector } from 'react-redux';
import { Card, Switch, Select, Button, message } from 'antd';
import { SettingOutlined, MoonOutlined, SunOutlined, GlobalOutlined } from '@ant-design/icons';
import { useState } from 'react';
import type { RootState } from '@/store';

function Settings() {
  const { user } = useSelector((state: RootState) => state.auth);
  const [darkMode, setDarkMode] = useState(false);
  const [language, setLanguage] = useState('zh-CN');
  const [autoSave, setAutoSave] = useState(true);

  const handleSave = () => {
    message.success('设置已保存');
  };

  if (!user) {
    return null;
  }

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold">系统设置</h1>
      </div>

      <div className="max-w-2xl space-y-6">
        <Card title="外观设置" className="shadow-sm">
          <div className="flex items-center justify-between py-3">
            <div className="flex items-center gap-3">
              {darkMode ? <MoonOutlined className="text-lg" /> : <SunOutlined className="text-lg" />}
              <div>
                <div className="font-medium">深色模式</div>
                <div className="text-sm text-gray-500">切换深色/浅色主题</div>
              </div>
            </div>
            <Switch checked={darkMode} onChange={setDarkMode} />
          </div>

          <div className="flex items-center justify-between py-3">
            <div className="flex items-center gap-3">
              <GlobalOutlined className="text-lg" />
              <div>
                <div className="font-medium">语言</div>
                <div className="text-sm text-gray-500">选择界面语言</div>
              </div>
            </div>
            <Select value={language} onChange={setLanguage} style={{ width: 120 }}>
              <Select.Option value="zh-CN">简体中文</Select.Option>
              <Select.Option value="en-US">English</Select.Option>
            </Select>
          </div>
        </Card>

        <Card title="编辑器设置" className="shadow-sm">
          <div className="flex items-center justify-between py-3">
            <div>
              <div className="font-medium">自动保存</div>
              <div className="text-sm text-gray-500">编辑时自动保存文件</div>
            </div>
            <Switch checked={autoSave} onChange={setAutoSave} />
          </div>
        </Card>

        <Card title="账户设置" className="shadow-sm">
          <div className="space-y-4">
            <div className="flex items-center justify-between py-3">
              <div>
                <div className="font-medium">用户名</div>
                <div className="text-sm text-gray-500">{user.username}</div>
              </div>
              <Button type="primary">修改</Button>
            </div>
            <div className="flex items-center justify-between py-3">
              <div>
                <div className="font-medium">邮箱</div>
                <div className="text-sm text-gray-500">{user.email}</div>
              </div>
              <Button type="primary">修改</Button>
            </div>
            <div className="flex items-center justify-between py-3">
              <div>
                <div className="font-medium">密码</div>
                <div className="text-sm text-gray-500">********</div>
              </div>
              <Button type="primary">修改</Button>
            </div>
          </div>
        </Card>

        <div className="flex justify-end">
          <Button type="primary" size="large" onClick={handleSave}>
            保存设置
          </Button>
        </div>
      </div>
    </div>
  );
}

export default Settings;