import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Table, Tag, Space } from 'antd';
import {
  FileTextOutlined,
  CarOutlined,
  WarehouseOutlined,
  TeamOutlined,
} from '@ant-design/icons';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts';

const orderTrendData = [
  { name: '周一', 订单数: 40, 完成数: 24 },
  { name: '周二', 订单数: 30, 完成数: 13 },
  { name: '周三', 订单数: 50, 完成数: 40 },
  { name: '周四', 订单数: 45, 完成数: 35 },
  { name: '周五', 订单数: 60, 完成数: 50 },
  { name: '周六', 订单数: 35, 完成数: 28 },
  { name: '周日', 订单数: 25, 完成数: 20 },
];

const inventoryData = [
  { name: '日用品', value: 400 },
  { name: '电子产品', value: 300 },
  { name: '食品', value: 300 },
  { name: '服装', value: 200 },
];

const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042'];

const recentOrders = [
  {
    key: '1',
    orderNo: 'ORD20240101001',
    customerName: '张三',
    address: '北京市朝阳区xxx街道',
    status: 1,
    amount: 1250.00,
    createTime: '2024-01-01 10:30:00',
  },
  {
    key: '2',
    orderNo: 'ORD20240101002',
    customerName: '李四',
    address: '上海市浦东新区xxx路',
    status: 2,
    amount: 3200.50,
    createTime: '2024-01-01 11:20:00',
  },
  {
    key: '3',
    orderNo: 'ORD20240101003',
    customerName: '王五',
    address: '广州市天河区xxx大道',
    status: 3,
    amount: 890.00,
    createTime: '2024-01-01 14:15:00',
  },
  {
    key: '4',
    orderNo: 'ORD20240101004',
    customerName: '赵六',
    address: '深圳市南山区xxx街',
    status: 4,
    amount: 2100.00,
    createTime: '2024-01-01 15:45:00',
  },
];

const Dashboard: React.FC = () => {
  const getStatusTag = (status: number) => {
    switch (status) {
      case 1:
        return <Tag color="blue">待处理</Tag>;
      case 2:
        return <Tag color="orange">已确认</Tag>;
      case 3:
        return <Tag color="cyan">配送中</Tag>;
      case 4:
        return <Tag color="green">已完成</Tag>;
      case 5:
        return <Tag color="red">已取消</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const columns = [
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
      dataIndex: 'address',
      key: 'address',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: number) => getStatusTag(status),
    },
    {
      title: '金额',
      dataIndex: 'amount',
      key: 'amount',
      render: (amount: number) => `¥${amount.toFixed(2)}`,
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      key: 'createTime',
    },
  ];

  return (
    <div>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <div className="stat-card">
              <div className="stat-icon icon-blue">
                <FileTextOutlined />
              </div>
              <div className="stat-info">
                <div className="stat-title">今日订单</div>
                <div className="stat-value">128</div>
              </div>
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <div className="stat-card">
              <div className="stat-icon icon-green">
                <CarOutlined />
              </div>
              <div className="stat-info">
                <div className="stat-title">配送中</div>
                <div className="stat-value">45</div>
              </div>
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <div className="stat-card">
              <div className="stat-icon icon-orange">
                <WarehouseOutlined />
              </div>
              <div className="stat-info">
                <div className="stat-title">库存预警</div>
                <div className="stat-value">12</div>
              </div>
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <div className="stat-card">
              <div className="stat-icon icon-purple">
                <TeamOutlined />
              </div>
              <div className="stat-info">
                <div className="stat-title">活跃用户</div>
                <div className="stat-value">156</div>
              </div>
            </div>
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} lg={16}>
          <Card title="订单趋势">
            <ResponsiveContainer width="100%" height={350}>
              <LineChart data={orderTrendData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="订单数" stroke="#1890ff" strokeWidth={2} />
                <Line type="monotone" dataKey="完成数" stroke="#52c41a" strokeWidth={2} />
              </LineChart>
            </ResponsiveContainer>
          </Card>
        </Col>
        <Col xs={24} lg={8}>
          <Card title="库存分布">
            <ResponsiveContainer width="100%" height={350}>
              <PieChart>
                <Pie
                  data={inventoryData}
                  cx="50%"
                  cy="50%"
                  labelLine={false}
                  label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                  outerRadius={100}
                  fill="#8884d8"
                  dataKey="value"
                >
                  {inventoryData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      <Row style={{ marginTop: 16 }}>
        <Col span={24}>
          <Card title="最近订单">
            <Table
              columns={columns}
              dataSource={recentOrders}
              pagination={false}
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
