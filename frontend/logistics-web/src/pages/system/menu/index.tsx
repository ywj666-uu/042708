import React from 'react';
import { Card, Table, Button, Space, Tag, Tree, message } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { DataNode } from 'antd/es/tree';

interface Menu {
  key: number;
  id: number;
  menuName: string;
  menuCode: string;
  parentId: number | null;
  path: string;
  icon: string;
  menuType: number;
  status: number;
  sort: number;
}

const mockData: Menu[] = [
  {
    key: 1,
    id: 1,
    menuName: '仪表盘',
    menuCode: 'dashboard',
    parentId: null,
    path: '/dashboard',
    icon: 'DashboardOutlined',
    menuType: 1,
    status: 1,
    sort: 1,
  },
  {
    key: 2,
    id: 2,
    menuName: '系统管理',
    menuCode: 'system',
    parentId: null,
    path: '/system',
    icon: 'SettingOutlined',
    menuType: 1,
    status: 1,
    sort: 2,
  },
];

const treeData: DataNode[] = [
  {
    title: '仪表盘',
    key: '1',
  },
  {
    title: '系统管理',
    key: '2',
    children: [
      { title: '用户管理', key: '2-1' },
      { title: '角色管理', key: '2-2' },
      { title: '菜单管理', key: '2-3' },
    ],
  },
];

const MenuManage: React.FC = () => {
  const columns: ColumnsType<Menu> = [
    {
      title: '菜单名称',
      dataIndex: 'menuName',
      key: 'menuName',
    },
    {
      title: '菜单编码',
      dataIndex: 'menuCode',
      key: 'menuCode',
    },
    {
      title: '路径',
      dataIndex: 'path',
      key: 'path',
    },
    {
      title: '类型',
      dataIndex: 'menuType',
      key: 'menuType',
      render: (type: number) => {
        switch (type) {
          case 1:
            return <Tag color="blue">目录</Tag>;
          case 2:
            return <Tag color="green">菜单</Tag>;
          case 3:
            return <Tag color="orange">按钮</Tag>;
          default:
            return <Tag>未知</Tag>;
        }
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: number) =>
        status === 1 ? (
          <Tag color="green">启用</Tag>
        ) : (
          <Tag color="red">禁用</Tag>
        ),
    },
    {
      title: '排序',
      dataIndex: 'sort',
      key: 'sort',
    },
    {
      title: '操作',
      key: 'action',
      render: () => (
        <Space size="small">
          <Button type="link" icon={<EditOutlined />}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>菜单管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<PlusOutlined />}>
            新增菜单
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default MenuManage;
