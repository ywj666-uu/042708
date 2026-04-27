import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, message } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Role {
  key: number;
  id: number;
  roleName: string;
  roleCode: string;
  status: number;
  description: string;
  createTime: string;
}

const mockData: Role[] = [
  {
    key: 1,
    id: 1,
    roleName: '超级管理员',
    roleCode: 'SUPER_ADMIN',
    status: 1,
    description: '拥有系统所有权限',
    createTime: '2024-01-01 10:00:00',
  },
  {
    key: 2,
    id: 2,
    roleName: '仓库管理员',
    roleCode: 'WAREHOUSE_ADMIN',
    status: 1,
    description: '管理仓库相关操作',
    createTime: '2024-01-02 11:30:00',
  },
];

const RoleManage: React.FC = () => {
  const columns: ColumnsType<Role> = [
    {
      title: '角色名称',
      dataIndex: 'roleName',
      key: 'roleName',
    },
    {
      title: '角色编码',
      dataIndex: 'roleCode',
      key: 'roleCode',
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
      title: '描述',
      dataIndex: 'description',
      key: 'description',
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      key: 'createTime',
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
        <h2>角色管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<PlusOutlined />}>
            新增角色
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default RoleManage;
