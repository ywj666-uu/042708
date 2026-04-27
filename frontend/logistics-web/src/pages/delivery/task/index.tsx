import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, DatePicker, message, Descriptions } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined, CheckOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface DeliveryTask {
  key: number;
  id: number;
  taskNo: string;
  orderNo: string;
  customerName: string;
  customerPhone: string;
  customerAddress: string;
  totalWeight: number;
  totalVolume: number;
  priority: number;
  status: number;
  vehicleNo: string;
  driverName: string;
  planDeliveryTime: string;
  actualDepartureTime: string;
  actualArrivalTime: string;
  signTime: string;
  routeOrder: number;
  distance: number;
}

const mockData: DeliveryTask[] = [
  {
    key: 1,
    id: 1,
    taskNo: 'DT20240111001',
    orderNo: 'ORD20240101001',
    customerName: '张三',
    customerPhone: '13800138001',
    customerAddress: '北京市朝阳区xxx路',
    totalWeight: 500,
    totalVolume: 2.5,
    priority: 8,
    status: 4,
    vehicleNo: '京A12345',
    driverName: '张三',
    planDeliveryTime: '2024-01-12 18:00:00',
    actualDepartureTime: '2024-01-12 09:15:00',
    actualArrivalTime: '2024-01-12 10:30:00',
    signTime: '2024-01-12 10:35:00',
    routeOrder: 1,
    distance: 0,
  },
  {
    key: 2,
    id: 2,
    taskNo: 'DT20240111002',
    orderNo: 'ORD20240101002',
    customerName: '李四',
    customerPhone: '13800138002',
    customerAddress: '北京市海淀区xxx路',
    totalWeight: 800,
    totalVolume: 3.2,
    priority: 7,
    status: 3,
    vehicleNo: '京A12345',
    driverName: '张三',
    planDeliveryTime: '2024-01-12 12:00:00',
    actualDepartureTime: '2024-01-12 09:15:00',
    actualArrivalTime: '',
    signTime: '',
    routeOrder: 2,
    distance: 12.5,
  },
  {
    key: 3,
    id: 3,
    taskNo: 'DT20240111003',
    orderNo: 'ORD20240101003',
    customerName: '王五',
    customerPhone: '13800138003',
    customerAddress: '北京市西城区xxx路',
    totalWeight: 300,
    totalVolume: 1.5,
    priority: 9,
    status: 1,
    vehicleNo: '',
    driverName: '',
    planDeliveryTime: '2024-01-12 14:00:00',
    actualDepartureTime: '',
    actualArrivalTime: '',
    signTime: '',
    routeOrder: 0,
    distance: 0,
  },
];

const DeliveryTaskPage: React.FC = () => {
  const getStatusTag = (status: number) => {
    switch (status) {
      case 1:
        return <Tag color="blue">待分配</Tag>;
      case 2:
        return <Tag color="orange">已分配</Tag>;
      case 3:
        return <Tag color="cyan">配送中</Tag>;
      case 4:
        return <Tag color="green">已签收</Tag>;
      case 5:
        return <Tag color="red">已取消</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const getPriorityTag = (priority: number) => {
    if (priority >= 8) {
      return <Tag color="red">高 ({priority})</Tag>;
    } else if (priority >= 5) {
      return <Tag color="orange">中 ({priority})</Tag>;
    } else {
      return <Tag color="green">低 ({priority})</Tag>;
    }
  };

  const columns: ColumnsType<DeliveryTask> = [
    {
      title: '任务编号',
      dataIndex: 'taskNo',
      key: 'taskNo',
    },
    {
      title: '订单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
    },
    {
      title: '客户名称',
      dataIndex: 'customerName',
      key: 'customerName',
    },
    {
      title: '配送地址',
      dataIndex: 'customerAddress',
      key: 'customerAddress',
      ellipsis: true,
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      key: 'priority',
      render: (priority: number) => getPriorityTag(priority),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: number) => getStatusTag(status),
    },
    {
      title: '车辆',
      dataIndex: 'vehicleNo',
      key: 'vehicleNo',
      render: (no: string) => no || '-',
    },
    {
      title: '司机',
      dataIndex: 'driverName',
      key: 'driverName',
      render: (name: string) => name || '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button type="link" icon={<EyeOutlined />}>
            详情
          </Button>
          {record.status === 3 && (
            <Button type="primary" size="small" icon={<CheckOutlined />}>
              签收
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>配送任务</h2>
      </div>
      <Card>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default DeliveryTaskPage;
