import React, { useState, useMemo, useEffect } from 'react';
import Layout from 'antd/es/layout';
import Menu from 'antd/es/menu';
import Dropdown from 'antd/es/dropdown';
import Avatar from 'antd/es/avatar';
import Button from 'antd/es/button';
import theme from 'antd/es/theme';
import {
  MenuUnfoldOutlined,
  MenuFoldOutlined,
  DashboardOutlined,
  TeamOutlined,
  SettingOutlined,
  WarehouseOutlined,
  FileTextOutlined,
  CarOutlined,
  UserOutlined,
  LogoutOutlined,
} from '@ant-design/icons';
import { Outlet, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useUserStore } from '../store/userStore';
import type { MenuProps } from 'antd/es/menu';

const { Header, Sider, Content } = Layout;

const getOpenKeysFromPath = (path: string): string[] => {
  const parts = path.split('/').filter(Boolean);
  if (parts.length > 1) {
    return [`/${parts[0]}`];
  }
  return [];
};

const getSelectedKeyFromPath = (path: string): string[] => {
  if (path === '/') return ['/dashboard'];
  return [path];
};

const BasicLayout: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();
  const { token, userInfo, logout } = useUserStore();

  const [openKeys, setOpenKeys] = useState<string[]>(() => {
    return getOpenKeysFromPath(location.pathname);
  });

  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  useEffect(() => {
    const newOpenKeys = getOpenKeysFromPath(location.pathname);
    setOpenKeys(newOpenKeys);
  }, [location.pathname]);

  if (!token) {
    return <Navigate to="/user/login" replace />;
  }

  const handleLogout = () => {
    logout();
    navigate('/user/login');
  };

  const userMenuItems: MenuProps['items'] = useMemo(() => [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人中心',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ], [handleLogout]);

  const menuItems: MenuProps['items'] = useMemo(() => [
    {
      key: '/dashboard',
      icon: <DashboardOutlined />,
      label: '仪表盘',
    },
    {
      key: '/system',
      icon: <SettingOutlined />,
      label: '系统管理',
      children: [
        { key: '/system/user', label: '用户管理' },
        { key: '/system/role', label: '角色管理' },
        { key: '/system/menu', label: '菜单管理' },
      ],
    },
    {
      key: '/warehouse',
      icon: <WarehouseOutlined />,
      label: '仓储管理',
      children: [
        { key: '/warehouse/warehouse', label: '仓库管理' },
        { key: '/warehouse/inventory', label: '库存管理' },
        { key: '/warehouse/replenishment', label: '补货管理' },
      ],
    },
    {
      key: '/order',
      icon: <FileTextOutlined />,
      label: '订单管理',
      children: [
        { key: '/order/manage', label: '订单列表' },
        { key: '/order/trace', label: '订单追踪' },
      ],
    },
    {
      key: '/delivery',
      icon: <CarOutlined />,
      label: '配送管理',
      children: [
        { key: '/delivery/route', label: '路线规划' },
        { key: '/delivery/task', label: '配送任务' },
        { key: '/delivery/vehicle', label: '车辆管理' },
      ],
    },
  ], []);

  const handleMenuClick: MenuProps['onClick'] = ({ key }) => {
    navigate(key);
  };

  const handleOpenChange: MenuProps['onOpenChange'] = (keys) => {
    if (keys.length > 0) {
      const latestOpenKey = keys[keys.length - 1];
      if (menuItems.some((item) => item && 'key' in item && item.key === latestOpenKey)) {
        setOpenKeys([latestOpenKey]);
      }
    } else {
      setOpenKeys([]);
    }
  };

  const selectedKeys = useMemo(() => {
    return getSelectedKeyFromPath(location.pathname);
  }, [location.pathname]);

  return (
    <Layout style={{ height: '100%' }}>
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div
          style={{
            height: 64,
            margin: 16,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            fontSize: collapsed ? 12 : 16,
            fontWeight: 'bold',
          }}
        >
          {collapsed ? '物流' : '智慧物流系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={selectedKeys}
          openKeys={openKeys}
          items={menuItems}
          onClick={handleMenuClick}
          onOpenChange={handleOpenChange}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            padding: '0 24px',
            background: colorBgContainer,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            boxShadow: '0 1px 4px rgba(0,21,41,0.08)',
          }}
        >
          <Button
            type="text"
            icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{
              fontSize: '16px',
              width: 64,
              height: 64,
            }}
          />
          <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                cursor: 'pointer',
              }}
            >
              <Avatar icon={<UserOutlined />} style={{ marginRight: 8 }} />
              <span>{userInfo?.nickname || userInfo?.username || '用户'}</span>
            </div>
          </Dropdown>
        </Header>
        <Content
          style={{
            margin: '24px',
            padding: 24,
            minHeight: 280,
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
            overflow: 'auto',
          }}
        >
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
};

export default BasicLayout;
