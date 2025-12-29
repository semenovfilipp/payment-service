import { useState } from 'react';
import { Card, Form, Input, Button, InputNumber, Select, message, Space } from 'antd';
import { useNavigate } from 'react-router-dom';
import apiClient from '../services/apiClient';

const { Option } = Select;

interface BookingData {
  userId: string;
  itemId: string;
  amount: number;
  currency: string;
}

const BookingPage = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const fillTestData = () => {
    form.setFieldsValue({
      userId: 'user123',
      itemId: 'item456',
      amount: 1500,
      currency: 'RUB',
    });
  };

  const onFinish = async (values: BookingData) => {
    setLoading(true);
    try {
      const response = await apiClient.post('/api/bookings', values);
      const bookingId = response.data.token;
      message.success(`Бронирование создано: ${bookingId}`);

      setTimeout(() => {
        navigate('/payment', { state: { bookingId } });
      }, 1000);
    } catch (error: any) {
      message.error(error.response?.data?.message || 'Ошибка создания бронирования');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      minHeight: 'calc(100vh - 150px)',
    }}>
      <Card
        title="Шаг 1: Регистрация бронирования"
        style={{ width: 600, boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}
      >
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="User ID"
            name="userId"
            rules={[{ required: true, message: 'Введите User ID' }]}
          >
            <Input placeholder="user123" size="large" />
          </Form.Item>

          <Form.Item
            label="Item ID"
            name="itemId"
            rules={[{ required: true, message: 'Введите Item ID' }]}
          >
            <Input placeholder="item456" size="large" />
          </Form.Item>

          <Form.Item
            label="Сумма"
            name="amount"
            rules={[{ required: true, message: 'Введите сумму' }]}
          >
            <InputNumber min={0} style={{ width: '100%' }} size="large" />
          </Form.Item>

          <Form.Item
            label="Валюта"
            name="currency"
            rules={[{ required: true, message: 'Выберите валюту' }]}
            initialValue="RUB"
          >
            <Select size="large">
              <Option value="RUB">RUB</Option>
              <Option value="USD">USD</Option>
              <Option value="EUR">EUR</Option>
            </Select>
          </Form.Item>

          <Space direction="vertical" style={{ width: '100%' }}>
            <Button type="primary" htmlType="submit" loading={loading} block size="large">
              Перейти к оплате
            </Button>

            <Button onClick={fillTestData} block>
              Заполнить тестовыми данными
            </Button>
          </Space>
        </Form>
      </Card>
    </div>
  );
};

export default BookingPage;
