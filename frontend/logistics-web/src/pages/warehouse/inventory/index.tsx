import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, message, Progress } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ExportOutlined, InboxOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Inventory {
  key: number;
  id: number;
  warehouseName: string;
  productCode: string;
  productName: string;
  specification: string;
  unit: string;
  quantity: number;
  lockedQuantity: number;
  availableQuantity: number;
  minStock: number;
  maxStock: number;
  safetyStock: number;
  status: string;
  lastInboundTime: string;
  lastOutboundTime: string;
}

const mockData: Inventory[] = [
  {
    key: 1,
    id: 1,
    warehouseName: '北京中心仓库',
    productCode: 'P001',
    productName: 'A类商品',
    specification: '规格1',
    unit: '件',
    quantity: 500,
    lockedQuantity: 50,
    availableQuantity: 450,
    minStock: 100,
    maxStock: 1000,
    safetyStock: 200,
    status: '正常',
    lastInboundTime: '2024-01-10 10:30:00',
    lastOutboundTime: '2024-01-11 14:20:00',
  },
  {
    key: 2,
    id: 2,
    warehouseName: '北京中心仓库',
    productCode: 'P002',
    productName: 'B类商品',
    specification: '规格2',
    unit: '箱',
    quantity: 80,
    lockedQuantity: 10,
    availableQuantity: 70,
    minStock: 100,
    maxStock: 500,
    safetyStock: 150,
    status: '库存不足',
    lastInboundTime: '2024-01-05 09:00:00',
    lastOutboundTime: '2024-01-10 16:45:00',
  },
];

const InventoryManage: React.FC = () => {
  const columns: ColumnsType<Inventory> = [
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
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
      title: '规格',
      dataIndex: 'specification',
      key: 'specification',
    },
    {
      title: '库存数量',
      key: 'inventory',
      render: (_, record) => (
        <div>
          <div>可用: {record.availableQuantity} / 总库存: {record.quantity}</div>
          <Progress 
            percent={Math.round((record.availableQuantity / record.maxStock) * 100)} 
            size="small"
            status={record.availableQuantity < record.minStock ? 'exception' : 'normal'}
          />
        </div>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => {
        if (status === '正常') {
          return <Tag color="green">{status}</Tag>;
        } else if (status === '库存不足') {
          return <Tag color="red">{status}</Tag>;
        } else {
          return <Tag color="orange">{status}</Tag>;
        }
      },
    },
    {
      title: '操作',
      key: 'action',
      render: () => (
        <Space size="small">
          <Button type="link" icon={<InboxOutlined />}>
            入库
          </Button>
          <Button type="link" icon={<ExportOutlined />}>
            出库
          </Button>
          <Button type="link" icon={<EditOutlined />}>
            编辑
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>库存管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Space>
            <Button icon={<InboxOutlined />}>
              入库
            </Button>
            <Button icon={<ExportOutlined />}>
              出库
            </Button>
          </Space>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default InventoryManage;
