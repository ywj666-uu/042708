import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, message } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Warehouse {
  key: number;
  id: number;
  warehouseCode: string;
  warehouseName: string;
  address: string;
  totalCapacity: number;
  usedCapacity: number;
  status: number;
  contactPerson: string;
  contactPhone: string;
  createTime: string;
}

const mockData: Warehouse[] = [
  {
    key: 1,
    id: 1,
    warehouseCode: 'WH001',
    warehouseName: '北京中心仓库',
    address: '北京市朝阳区xxx路',
    totalCapacity: 10000,
    usedCapacity: 6500,
    status: 1,
    contactPerson: '张三',
    contactPhone: '13800138001',
    createTime: '2024-01-01 10:00:00',
  },
  {
    key: 2,
    id: 2,
    warehouseCode: 'WH002',
    warehouseName: '上海分仓库',
    address: '上海市浦东新区xxx路',
    totalCapacity: 8000,
    usedCapacity: 3200,
    status: 1,
    contactPerson: '李四',
    contactPhone: '13800138002',
    createTime: '2024-01-02 11:30:00',
  },
];

const WarehouseManage: React.FC = () => {
  const columns: ColumnsType<Warehouse> = [
    {
      title: '仓库编码',
      dataIndex: 'warehouseCode',
      key: 'warehouseCode',
    },
    {
      title: '仓库名称',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '地址',
      dataIndex: 'address',
      key: 'address',
    },
    {
      title: '容量',
      key: 'capacity',
      render: (_, record) => (
        <span>
          {record.usedCapacity} / {record.totalCapacity} ({Math.round((record.usedCapacity / record.totalCapacity) * 100)}%
        </span>
      ),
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
      title: '联系人',
      dataIndex: 'contactPerson',
      key: 'contactPerson',
    },
    {
      title: '联系电话',
      dataIndex: 'contactPhone',
      key: 'contactPhone',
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
        <h2>仓库管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<PlusOutlined />}>
            新增仓库
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default WarehouseManage;
