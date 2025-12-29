import { useState } from 'react';
import { Card, Form, Input, Button, Select, message, Space, Table, Tag } from 'antd';
import apiClient from '../services/apiClient';

const { Option } = Select;

interface Payment {
  id: string;
  bookingId: string;
  cardNumber: string;
  status: string;
  provider: string;
  createdAt: string;
}

const PaymentPage = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [payments, setPayments] = useState<Payment[]>([]);

  const onFinish = async (values: any) => {
    setLoading(true);
    try {
      const response = await apiClient.post('/api/payments', {
        bookingId: values.bookingId,
        cardNumber: values.cardNumber,
        cvv: values.cvv,
        expiryDate: values.expiryDate,
      });
      message.success(`Платеж создан: ${response.data.id}, статус: ${response.data.status}`);
      form.resetFields();
      loadPayments();
    } catch (error: any) {
      message.error(error.response?.data?.message || 'Ошибка создания платежа');
    } finally {
      setLoading(false);
    }
  };

  const loadPayments = async () => {
    try {
      const response = await apiClient.get('/api/payments');
      setPayments(response.data);
    } catch (error: any) {
      message.error('Ошибка загрузки платежей');
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'SUCCESS': return 'green';
      case 'FAILED': return 'red';
      case 'PENDING': return 'orange';
      default: return 'default';
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id' },
    { title: 'Booking ID', dataIndex: 'bookingId', key: 'bookingId' },
    { title: 'Карта', dataIndex: 'cardNumber', key: 'cardNumber' },
    {
      title: 'Статус',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => <Tag color={getStatusColor(status)}>{status}</Tag>
    },
    { title: 'Провайдер', dataIndex: 'provider', key: 'provider' },
    { title: 'Создано', dataIndex: 'createdAt', key: 'createdAt' },
  ];

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <Card title="Создать платеж">
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="Booking ID"
            name="bookingId"
            rules={[{ required: true, message: 'Введите Booking ID' }]}
          >
            <Input placeholder="booking-id-123" />
          </Form.Item>

          <Form.Item
            label="Номер карты"
            name="cardNumber"
            rules={[{ required: true, message: 'Введите номер карты' }]}
            extra="Карты на 0000 - отклонятся, на 9999 - PENDING, остальные - SUCCESS"
          >
            <Input placeholder="4111111111111111" maxLength={16} />
          </Form.Item>

          <Form.Item
            label="CVV"
            name="cvv"
            rules={[{ required: true, message: 'Введите CVV' }]}
          >
            <Input placeholder="123" maxLength={3} />
          </Form.Item>

          <Form.Item
            label="Срок действия (MM/YY)"
            name="expiryDate"
            rules={[{ required: true, message: 'Введите срок действия' }]}
          >
            <Input placeholder="12/25" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              Создать платеж
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Card
        title="Список платежей"
        extra={<Button onClick={loadPayments}>Обновить</Button>}
      >
        <Table dataSource={payments} columns={columns} rowKey="id" />
      </Card>
    </Space>
  );
};

export default PaymentPage;
