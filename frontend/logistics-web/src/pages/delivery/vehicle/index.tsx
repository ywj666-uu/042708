import React, { useState } from 'react';
import { Card, Table, Button, Space, Tag, Modal, Form, Input, Select, InputNumber, DatePicker, message, Descriptions, Badge } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined, CarOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';

interface Vehicle {
  key: number;
  id: number;
  vehicleNo: string;
  vehicleName: string;
  vehicleType: string;
  maxWeight: number;
  maxVolume: number;
  maxOrderCount: number;
  driverId: number;
  driverName: string;
  driverPhone: string;
  status: number;
  location: string;
  createTime: string;
}

const mockData: Vehicle[] = [
  {
    key: 1,
    id: 1,
    vehicleNo: '京A12345',
    vehicleName: '大型货车',
    vehicleType: '大型货车',
    maxWeight: 10000,
    maxVolume: 50,
    maxOrderCount: 20,
    driverId: 1,
    driverName: '张三',
    driverPhone: '13800138001',
    status: 2,
    location: '北京市朝阳区',
    createTime: '2024-01-01 10:00:00',
  },
  {
    key: 2,
    id: 2,
    vehicleNo: '京A67890',
    vehicleName: '中型货车',
    vehicleType: '中型货车',
    maxWeight: 5000,
    maxVolume: 25,
    maxOrderCount: 10,
    driverId: 2,
    driverName: '李四',
    driverPhone: '13800138002',
    status: 1,
    location: '北京市海淀区',
    createTime: '2024-01-02 11:30:00',
  },
  {
    key: 3,
    id: 3,
    vehicleNo: '京B54321',
    vehicleName: '小型货车',
    vehicleType: '小型货车',
    maxWeight: 2000,
    maxVolume: 10,
    maxOrderCount: 5,
    driverId: 3,
    driverName: '王五',
    driverPhone: '13800138003',
    status: 3,
    location: '北京市西城区',
    createTime: '2024-01-03 09:00:00',
  },
];

const VehicleManage: React.FC = () => {
  const [modalVisible, setModalVisible] = useState(false);
  const [editingVehicle, setEditingVehicle] = useState<Vehicle | null>(null);
  const [form] = Form.useForm();

  const getStatusBadge = (status: number) => {
    switch (status) {
      case 1:
        return <Badge status="success" text={<Tag color="green">空闲</Tag>} />;
      case 2:
        return <Badge status="processing" text={<Tag color="orange">配送中</Tag>} />;
      case 3:
        return <Badge status="warning" text={<Tag color="red">维修中</Tag>} />;
      default:
        return <Badge status="default" text={<Tag>未知</Tag>} />;
    }
  };

  const handleAdd = () => {
    setEditingVehicle(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record: Vehicle) => {
    setEditingVehicle(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = (record: Vehicle) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除车辆"${record.vehicleNo}"吗？`,
      onOk: () => {
        message.success('删除成功');
      },
    });
  };

  const columns: ColumnsType<Vehicle> = [
    {
      title: '车牌号',
      dataIndex: 'vehicleNo',
      key: 'vehicleNo',
    },
    {
      title: '车辆名称',
      dataIndex: 'vehicleName',
      key: 'vehicleName',
    },
    {
      title: '车辆类型',
      dataIndex: 'vehicleType',
      key: 'vehicleType',
    },
    {
      title: '最大载重(kg)',
      dataIndex: 'maxWeight',
      key: 'maxWeight',
    },
    {
      title: '最大体积(m³)',
      dataIndex: 'maxVolume',
      key: 'maxVolume',
    },
    {
      title: '最大订单数',
      dataIndex: 'maxOrderCount',
      key: 'maxOrderCount',
    },
    {
      title: '司机',
      dataIndex: 'driverName',
      key: 'driverName',
    },
    {
      title: '联系电话',
      dataIndex: 'driverPhone',
      key: 'driverPhone',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: number) => getStatusBadge(status),
    },
    {
      title: '当前位置',
      dataIndex: 'location',
      key: 'location',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button type="link" icon={<EyeOutlined />}>
            详情
          </Button>
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>车辆管理</h2>
      </div>
      <Card>
        <div className="table-toolbar">
          <div></div>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            新增车辆
          </Button>
        </div>
        <Table columns={columns} dataSource={mockData} />
      </Card>

      <Modal
        title={editingVehicle ? '编辑车辆' : '新增车辆'}
        open={modalVisible}
        onOk={() => {
          form.validateFields().then((values) => {
            message.success(editingVehicle ? '更新成功' : '创建成功');
            setModalVisible(false);
          });
        }}
        onCancel={() => setModalVisible(false)}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="vehicleNo"
            label="车牌号"
            rules={[{ required: true, message: '请输入车牌号' }]}
          >
            <Input placeholder="请输入车牌号" />
          </Form.Item>
          <Form.Item
            name="vehicleName"
            label="车辆名称"
            rules={[{ required: true, message: '请输入车辆名称' }]}
          >
            <Input placeholder="请输入车辆名称" />
          </Form.Item>
          <Form.Item
            name="vehicleType"
            label="车辆类型"
            rules={[{ required: true, message: '请选择车辆类型' }]}
          >
            <Select placeholder="请选择车辆类型">
              <Select.Option value="小型货车">小型货车</Select.Option>
              <Select.Option value="中型货车">中型货车</Select.Option>
              <Select.Option value="大型货车">大型货车</Select.Option>
              <Select.Option value="冷藏车">冷藏车</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="maxWeight"
            label="最大载重(kg)"
            rules={[{ required: true, message: '请输入最大载重' }]}
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入最大载重" />
          </Form.Item>
          <Form.Item
            name="maxVolume"
            label="最大体积(m³)"
            rules={[{ required: true, message: '请输入最大体积' }]}
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入最大体积" />
          </Form.Item>
          <Form.Item
            name="maxOrderCount"
            label="最大订单数"
            rules={[{ required: true, message: '请输入最大订单数' }]}
          >
            <InputNumber style={{ width: '100%' }} placeholder="请输入最大订单数" />
          </Form.Item>
          <Form.Item
            name="driverName"
            label="司机姓名"
          >
            <Input placeholder="请输入司机姓名" />
          </Form.Item>
          <Form.Item
            name="driverPhone"
            label="联系电话"
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>
          <Form.Item
            name="status"
            label="状态"
          >
            <Select placeholder="请选择状态">
              <Select.Option value={1}>空闲</Select.Option>
              <Select.Option value={2}>配送中</Select.Option>
              <Select.Option value={3}>维修中</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default VehicleManage;
