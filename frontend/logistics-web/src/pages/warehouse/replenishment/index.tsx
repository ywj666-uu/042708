import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, message, Descriptions } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SyncOutlined, CheckOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Replenishment {
  key: number;
  id: number;
  productCode: string;
  productName: string;
  currentQuantity: number;
  minStock: number;
  safetyStock: number;
  suggestedQuantity: number;
  priority: number;
  abcCategory: string;
  status: number;
  generateTime: string;
}

const mockData: Replenishment[] = [
  {
    key: 1,
    id: 1,
    productCode: 'P002',
    productName: 'B类商品',
    currentQuantity: 70,
    minStock: 100,
    safetyStock: 150,
    suggestedQuantity: 500,
    priority: 9,
    abcCategory: 'A类',
    status: 1,
    generateTime: '2024-01-11 09:00:00',
  },
  {
    key: 2,
    id: 2,
    productCode: 'P005',
    productName: 'C类商品',
    currentQuantity: 120,
    minStock: 200,
    safetyStock: 300,
    suggestedQuantity: 300,
    priority: 7,
    abcCategory: 'B类',
    status: 1,
    generateTime: '2024-01-11 09:00:00',
  },
];

const Replenishment: React.FC = () => {
  const columns: ColumnsType<Replenishment> = [
    {
      title: '商品编码',
      dataIndex: 'productCode',
      key: 'productCode',
    },
    {
      title: '商品名称',
      dataIndex: 'productName',
      key: 'productName',
    },
    {
      title: '当前库存',
      dataIndex: 'currentQuantity',
      key: 'currentQuantity',
    },
    {
      title: '安全库存',
      dataIndex: 'safetyStock',
      key: 'safetyStock',
    },
    {
      title: '建议补货量',
      dataIndex: 'suggestedQuantity',
      key: 'suggestedQuantity',
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      key: 'priority',
      render: (priority: number) => {
        if (priority >= 8) {
          return <Tag color="red">高 ({priority})</Tag>;
        } else if (priority >= 5) {
          return <Tag color="orange">中 ({priority})</Tag>;
        } else {
          return <Tag color="green">低 ({priority})</Tag>;
        }
      },
    },
    {
      title: 'ABC分类',
      dataIndex: 'abcCategory',
      key: 'abcCategory',
      render: (category: string) => {
        if (category === 'A类') {
          return <Tag color="red">{category}</Tag>;
        } else if (category === 'B类') {
          return <Tag color="orange">{category}</Tag>;
        } else {
          return <Tag color="green">{category}</Tag>;
        }
      },
    },
    {
      title: '操作',
      key: 'action',
      render: () => (
        <Space size="small">
          <Button type="primary" size="small" icon={<CheckOutlined />}>
            生成计划
          </Button>
          <Button type="link" icon={<EditOutlined />}>
            调整
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>补货管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<SyncOutlined />}>
            重新计算
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default Replenishment;
