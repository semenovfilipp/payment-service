import { useState } from 'react';
import { Card, Form, Input, Button, InputNumber, Select, message, Space, Table } from 'antd';
import apiClient from '../services/apiClient';

const { Option } = Select;

interface Booking {
  id: string;
  userId: string;
  itemId: string;
  amount: number;
  currency: string;
  status: string;
  createdAt: string;
}

const BookingPage = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [bookings, setBookings] = useState<Booking[]>([]);

  const onFinish = async (values: any) => {
    setLoading(true);
    try {
      const response = await apiClient.post('/api/bookings', values);
      message.success(`Бронирование создано: ${response.data.id}`);
      form.resetFields();
      loadBookings();
    } catch (error: any) {
      message.error(error.response?.data?.message || 'Ошибка создания бронирования');
    } finally {
      setLoading(false);
    }
  };

  const loadBookings = async () => {
    try {
      const response = await apiClient.get('/api/bookings');
      setBookings(response.data);
    } catch (error: any) {
      message.error('Ошибка загрузки бронирований');
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id' },
    { title: 'User ID', dataIndex: 'userId', key: 'userId' },
    { title: 'Item ID', dataIndex: 'itemId', key: 'itemId' },
    { title: 'Сумма', dataIndex: 'amount', key: 'amount' },
    { title: 'Валюта', dataIndex: 'currency', key: 'currency' },
    { title: 'Статус', dataIndex: 'status', key: 'status' },
    { title: 'Создано', dataIndex: 'createdAt', key: 'createdAt' },
  ];

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <Card title="Создать бронирование">
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="User ID"
            name="userId"
            rules={[{ required: true, message: 'Введите User ID' }]}
          >
            <Input placeholder="user123" />
          </Form.Item>

          <Form.Item
            label="Item ID"
            name="itemId"
            rules={[{ required: true, message: 'Введите Item ID' }]}
          >
            <Input placeholder="item456" />
          </Form.Item>

          <Form.Item
            label="Сумма"
            name="amount"
            rules={[{ required: true, message: 'Введите сумму' }]}
          >
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            label="Валюта"
            name="currency"
            rules={[{ required: true, message: 'Выберите валюту' }]}
            initialValue="RUB"
          >
            <Select>
              <Option value="RUB">RUB</Option>
              <Option value="USD">USD</Option>
              <Option value="EUR">EUR</Option>
            </Select>
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              Создать бронирование
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Card
        title="Список бронирований"
        extra={<Button onClick={loadBookings}>Обновить</Button>}
      >
        <Table dataSource={bookings} columns={columns} rowKey="id" />
      </Card>
    </Space>
  );
};

export default BookingPage;
