import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, DatePicker, message, Descriptions } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Order {
  key: number;
  id: number;
  orderNo: string;
  customerName: string;
  customerPhone: string;
  customerAddress: string;
  totalQuantity: number;
  totalAmount: number;
  freightFee: number;
  discountAmount: number;
  payableAmount: number;
  orderStatus: number;
  deliveryStatus: number;
  createTime: string;
  expectDeliveryTime: string;
}

const mockData: Order[] = [
  {
    key: 1,
    id: 1,
    orderNo: 'ORD20240101001',
    customerName: '张三',
    customerPhone: '13800138001',
    customerAddress: '北京市朝阳区xxx路',
    totalQuantity: 10,
    totalAmount: 1250.00,
    freightFee: 50.00,
    discountAmount: 0,
    payableAmount: 1300.00,
    orderStatus: 3,
    deliveryStatus: 2,
    createTime: '2024-01-11 10:30:00',
    expectDeliveryTime: '2024-01-12 18:00:00',
  },
  {
    key: 2,
    id: 2,
    orderNo: 'ORD20240101002',
    customerName: '李四',
    customerPhone: '13800138002',
    customerAddress: '上海市浦东新区xxx路',
    totalQuantity: 5,
    totalAmount: 3200.50,
    freightFee: 80.00,
    discountAmount: 100.00,
    payableAmount: 3180.50,
    orderStatus: 2,
    deliveryStatus: 1,
    createTime: '2024-01-11 11:20:00',
    expectDeliveryTime: '2024-01-12 12:00:00',
  },
];

const OrderManage: React.FC = () => {
  const getStatusTag = (status: number) => {
    switch (status) {
      case 1:
        return <Tag color="blue">待处理</Tag>;
      case 2:
        return <Tag color="orange">已确认</Tag>;
      case 3:
        return <Tag color="cyan">备货中</Tag>;
      case 4:
        return <Tag color="green">已出库</Tag>;
      case 5:
        return <Tag color="purple">已完成</Tag>;
      case 6:
        return <Tag color="red">已取消</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const getDeliveryStatusTag = (status: number) => {
    switch (status) {
      case 0:
        return <Tag color="default">待配送</Tag>;
      case 1:
        return <Tag color="blue">已分配</Tag>;
      case 2:
        return <Tag color="orange">配送中</Tag>;
      case 3:
        return <Tag color="cyan">已送达</Tag>;
      case 4:
        return <Tag color="green">已签收</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const columns: ColumnsType<Order> = [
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
      title: '联系电话',
      dataIndex: 'customerPhone',
      key: 'customerPhone',
    },
    {
      title: '配送地址',
      dataIndex: 'customerAddress',
      key: 'customerAddress',
      ellipsis: true,
    },
    {
      title: '订单金额',
      dataIndex: 'payableAmount',
      key: 'payableAmount',
      render: (amount: number) => `¥${amount.toFixed(2)}`,
    },
    {
      title: '订单状态',
      dataIndex: 'orderStatus',
      key: 'orderStatus',
      render: (status: number) => getStatusTag(status),
    },
    {
      title: '配送状态',
      dataIndex: 'deliveryStatus',
      key: 'deliveryStatus',
      render: (status: number) => getDeliveryStatusTag(status),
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
          <Button type="link" icon={<EyeOutlined />}>
            详情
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
        <h2>订单管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<PlusOutlined />}>
            新建订单
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>
    </div>
  );
};

export default OrderManage;
