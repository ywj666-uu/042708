import React from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, DatePicker, message, Timeline, Descriptions } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface OrderTrace {
  key: number;
  id: number;
  orderNo: string;
  traceName: string;
  description: string;
  operatorName: string;
  operateTime: string;
  location: string;
}

const mockTraces: OrderTrace[] = [
  {
    key: 1,
    id: 1,
    orderNo: 'ORD20240101001',
    traceName: '订单创建',
    description: '订单已创建，等待处理',
    operatorName: '系统',
    operateTime: '2024-01-11 10:30:00',
    location: '',
  },
  {
    key: 2,
    id: 2,
    orderNo: 'ORD20240101001',
    traceName: '订单确认',
    description: '订单已确认，开始备货',
    operatorName: '操作员',
    operateTime: '2024-01-11 11:00:00',
    location: '北京中心仓库',
  },
  {
    key: 3,
    id: 3,
    orderNo: 'ORD20240101001',
    traceName: '备货完成',
    description: '商品已备货完成，等待出库',
    operatorName: '仓管员',
    operateTime: '2024-01-11 14:30:00',
    location: '北京中心仓库',
  },
  {
    key: 4,
    id: 4,
    orderNo: 'ORD20240101001',
    traceName: '已出库',
    description: '商品已出库，等待配送',
    operatorName: '仓管员',
    operateTime: '2024-01-11 16:00:00',
    location: '北京中心仓库',
  },
  {
    key: 5,
    id: 5,
    orderNo: 'ORD20240101001',
    traceName: '配送中',
    description: '司机已出发，正在配送中',
    operatorName: '张三司机',
    operateTime: '2024-01-12 09:00:00',
    location: '北京市朝阳区',
  },
];

const OrderTracePage: React.FC = () => {
  return (
    <div className="page-container">
      <div className="page-header">
        <h2>订单追踪</h2>
      </div>
      
      <Card style={{ marginBottom: 16 }}>
        <Form layout="inline">
          <Form.Item label="订单号">
            <Input placeholder="请输入订单号" style={{ width: 200 }} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" icon={<SearchOutlined />}>
              查询
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Card title="订单基本信息" style={{ marginBottom: 16 }}>
        <Descriptions bordered column={3}>
          <Descriptions.Item label="订单号">ORD20240101001</Descriptions.Item>
          <Descriptions.Item label="客户名称">张三</Descriptions.Item>
          <Descriptions.Item label="联系电话">13800138001</Descriptions.Item>
          <Descriptions.Item label="配送地址">北京市朝阳区xxx路</Descriptions.Item>
          <Descriptions.Item label="订单金额">¥1,300.00</Descriptions.Item>
          <Descriptions.Item label="当前状态">
            <Tag color="orange">配送中</Tag>
          </Descriptions.Item>
        </Descriptions>
      </Card>

      <Card title="订单轨迹">
        <Timeline mode="left">
          <Timeline.Item color="green">
            <p style={{ fontWeight: 'bold' }}>配送中</p>
            <p>司机已出发，正在配送中</p>
            <p style={{ color: '#666 }}>操作人：张三司机</p>
            <p style={{ color: '#999' }}>2024-01-12 09:00:00 | 北京市朝阳区</p>
          </Timeline.Item>
          <Timeline.Item>
            <p style={{ fontWeight: 'bold' }}>已出库</p>
            <p>商品已出库，等待配送</p>
            <p style={{ color: '#666' }}>操作人：仓管员</p>
            <p style={{ color: '#999' }}>2024-01-11 16:00:00 | 北京中心仓库</p>
          </Timeline.Item>
          <Timeline.Item>
            <p style={{ fontWeight: 'bold' }}>备货完成</p>
            <p>商品已备货完成，等待出库</p>
            <p style={{ color: '#666' }}>操作人：仓管员</p>
            <p style={{ color: '#999' }}>2024-01-11 14:30:00 | 北京中心仓库</p>
          </Timeline.Item>
          <Timeline.Item>
            <p style={{ fontWeight: 'bold' }}>订单确认</p>
            <p>订单已确认，开始备货</p>
            <p style={{ color: '#666' }}>操作人：操作员</p>
            <p style={{ color: '#999' }}>2024-01-11 11:00:00 | 北京中心仓库</p>
          </Timeline.Item>
          <Timeline.Item>
            <p style={{ fontWeight: 'bold' }}>订单创建</p>
            <p>订单已创建，等待处理</p>
            <p style={{ color: '#666' }}>操作人：系统</p>
            <p style={{ color: '#999' }}>2024-01-11 10:30:00</p>
          </Timeline.Item>
        </Timeline>
      </Card>
    </div>
  );
};

export default OrderTracePage;
