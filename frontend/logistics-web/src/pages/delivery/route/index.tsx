import React, { useState } from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, DatePicker, message, Descriptions, List, Spin } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined, SyncOutlined, CarOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface DeliveryRoute {
  key: number;
  id: number;
  routeNo: string;
  routeDate: string;
  vehicleNo: string;
  driverName: string;
  driverPhone: string;
  totalOrderCount: number;
  totalWeight: number;
  totalDistance: number;
  status: number;
  planDepartureTime: string;
  actualDepartureTime: string;
  actualReturnTime: string;
}

interface RoutePoint {
  orderNo: string;
  customerName: string;
  address: string;
  distance: number;
  routeOrder: number;
  status: string;
}

const mockRoutes: DeliveryRoute[] = [
  {
    key: 1,
    id: 1,
    routeNo: 'RT20240111001',
    routeDate: '2024-01-11',
    vehicleNo: '京A12345',
    driverName: '张三',
    driverPhone: '13800138001',
    totalOrderCount: 5,
    totalWeight: 2500,
    totalDistance: 85.6,
    status: 2,
    planDepartureTime: '2024-01-11 09:00:00',
    actualDepartureTime: '2024-01-11 09:15:00',
    actualReturnTime: '',
  },
  {
    key: 2,
    id: 2,
    routeNo: 'RT20240111002',
    routeDate: '2024-01-11',
    vehicleNo: '京A67890',
    driverName: '李四',
    driverPhone: '13800138002',
    totalOrderCount: 3,
    totalWeight: 1800,
    totalDistance: 45.2,
    status: 3,
    planDepartureTime: '2024-01-11 08:30:00',
    actualDepartureTime: '2024-01-11 08:40:00',
    actualReturnTime: '2024-01-11 14:30:00',
  },
];

const mockRoutePoints: RoutePoint[] = [
  { orderNo: 'ORD20240101001', customerName: '张三', address: '北京市朝阳区xxx路', distance: 0, routeOrder: 1, status: '已送达' },
  { orderNo: 'ORD20240101002', customerName: '李四', address: '北京市海淀区xxx路', distance: 12.5, routeOrder: 2, status: '已送达' },
  { orderNo: 'ORD20240101003', customerName: '王五', address: '北京市西城区xxx路', distance: 8.3, routeOrder: 3, status: '配送中' },
  { orderNo: 'ORD20240101004', customerName: '赵六', address: '北京市东城区xxx路', distance: 15.2, routeOrder: 4, status: '待配送' },
  { orderNo: 'ORD20240101005', customerName: '孙七', address: '北京市丰台区xxx路', distance: 20.1, routeOrder: 5, status: '待配送' },
];

const DeliveryRoutePage: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [optimizeModalVisible, setOptimizeModalVisible] = useState(false);

  const getStatusTag = (status: number) => {
    switch (status) {
      case 1:
        return <Tag color="blue">待出发</Tag>;
      case 2:
        return <Tag color="orange">配送中</Tag>;
      case 3:
        return <Tag color="green">已完成</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const handleOptimize = () => {
    setLoading(true);
    setTimeout(() => {
      setLoading(false);
      message.success('路线优化完成');
    }, 2000);
  };

  const columns: ColumnsType<DeliveryRoute> = [
    {
      title: '路线编号',
      dataIndex: 'routeNo',
      key: 'routeNo',
    },
    {
      title: '车辆',
      dataIndex: 'vehicleNo',
      key: 'vehicleNo',
    },
    {
      title: '司机',
      dataIndex: 'driverName',
      key: 'driverName',
    },
    {
      title: '订单数',
      dataIndex: 'totalOrderCount',
      key: 'totalOrderCount',
    },
    {
      title: '总重量(kg)',
      dataIndex: 'totalWeight',
      key: 'totalWeight',
    },
    {
      title: '总距离(km)',
      dataIndex: 'totalDistance',
      key: 'totalDistance',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: number) => getStatusTag(status),
    },
    {
      title: '操作',
      key: 'action',
      render: () => (
        <Space size="small">
          <Button type="link" icon={<EyeOutlined />}>
            详情
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>路线规划</h2>
      </div>

      <Card style={{ marginBottom: 16 }}>
        <div className="table-toolbar">
          <div></div>
          <Space>
            <Button type="primary" icon={<SyncOutlined />} onClick={handleOptimize} loading={loading}>
              路线优化
            </Button>
          </Space>
        </div>
        <Table columns={columns} dataSource={mockRoutes} />
      </Card>

      <Card title="路线详情 - RT20240111001">
        <Descriptions bordered column={3} style={{ marginBottom: 16 }}>
          <Descriptions.Item label="车辆">京A12345</Descriptions.Item>
          <Descriptions.Item label="司机">张三</Descriptions.Item>
          <Descriptions.Item label="联系电话">13800138001</Descriptions.Item>
          <Descriptions.Item label="订单数">5</Descriptions.Item>
          <Descriptions.Item label="总重量">2500 kg</Descriptions.Item>
          <Descriptions.Item label="总距离">85.6 km</Descriptions.Item>
        </Descriptions>

        <h3 style={{ marginBottom: 16 }}>配送点列表</h3>
        <List
          dataSource={mockRoutePoints}
          renderItem={(item) => (
            <List.Item>
              <List.Item.Meta
                avatar={<CarOutlined style={{ fontSize: 24, color: '#1890ff' }} />}
                title={
                  <Space>
                    <span style={{ fontWeight: 'bold' }}>
                      {item.routeOrder}. {item.orderNo} - {item.customerName}
                    </span>
                    {item.status === '已送达' && <Tag color="green">{item.status}</Tag>}
                    {item.status === '配送中' && <Tag color="orange">{item.status}</Tag>}
                    {item.status === '待配送' && <Tag color="blue">{item.status}</Tag>}
                  </Space>
                }
                description={
                  <Space>
                    <span>地址: {item.address}</span>
                    {item.distance > 0 && <span>距离上一点: {item.distance} km</span>}
                  </Space>
                }
              />
            </List.Item>
          )}
        />
      </Card>
    </div>
  );
};

export default DeliveryRoutePage;
