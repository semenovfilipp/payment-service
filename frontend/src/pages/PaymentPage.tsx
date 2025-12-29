import { useState, useEffect } from 'react';
import { Card, Form, Input, Button, message, Space, Alert, Tag } from 'antd';
import { useLocation } from 'react-router-dom';
import { CreditCardOutlined, LockOutlined, CalendarOutlined } from '@ant-design/icons';
import apiClient from '../services/apiClient';

interface PaymentData {
  bookingToken: string;
  cardNumber: string;
  cardHolder: string;
  cvv: string;
  expiryDate: string;
}


const PaymentPage = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [paymentStatus, setPaymentStatus] = useState<string | null>(null);
  const location = useLocation();
  const token = location.state?.token;


  useEffect(() => {
    if (token) {
      form.setFieldsValue({ token });
    }
  }, [token, form]);

  const fillTestDataSuccess = () => {
    form.setFieldsValue({
      token: token || 'booking-123',
      cardNumber: '4111111111111111',
          cardHolder: 'IVAN IVANOV',

      cvv: '123',
      expiryDate: '12/25',
    });
  };

  const fillTestDataFailed = () => {
    form.setFieldsValue({
      token: token || 'booking-123',
      cardNumber: '4111111111110000',
      cardHolder: 'IVAN IVANOV',
      cvv: '123',
      expiryDate: '12/25',
    });
  };

  const fillTestDataPending = () => {
    form.setFieldsValue({
      token: token || 'booking-123',
      cardNumber: '4111111111119999',
      cardHolder: 'IVAN IVANOV',
      cvv: '123',
      expiryDate: '12/25',
    });
  };

  const onFinish = async (values: PaymentData) => {
    setLoading(true);
    setPaymentStatus(null);
    try {
      const response = await apiClient.post('/api/payments', {
        token: values.token,
        cardNumber: values.cardNumber,
              cardHolder: values.cardHolder,

        cvv: values.cvv,
        expiryDate: values.expiryDate,
      });

      const status = response.data.status;
      setPaymentStatus(status);

      if (status === 'SUCCESS') {
        message.success(`Платеж успешно создан! ID: ${response.data.id}`);
      } else if (status === 'PENDING') {
        message.warning(`Платеж обрабатывается. ID: ${response.data.id}`);
      } else {
        message.error(`Платеж отклонен. ID: ${response.data.id}`);
      }
    } catch (error: any) {
      message.error(error.response?.data?.message || 'Ошибка создания платежа');
      setPaymentStatus('FAILED');
    } finally {
      setLoading(false);
    }
  };

  const getStatusAlert = () => {
    if (!paymentStatus) return null;

    const statusConfig = {
      SUCCESS: { type: 'success' as const, message: 'Платеж успешно обработан!' },
      PENDING: { type: 'warning' as const, message: 'Платеж в процессе обработки...' },
      FAILED: { type: 'error' as const, message: 'Платеж отклонен!' },
    };

    const config = statusConfig[paymentStatus as keyof typeof statusConfig];
    return config ? <Alert type={config.type} message={config.message} showIcon style={{ marginBottom: 16 }} /> : null;
  };

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      minHeight: 'calc(100vh - 150px)',
    }}>
      <Card
        title="Шаг 2: Оплата бронирования"
        style={{ width: 600, boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}
      >
        {getStatusAlert()}

        <Alert
          message="Подсказка по тестовым картам"
          description={
            <div>
              <div>Карты, заканчивающиеся на <Tag color="red">0000</Tag> - отклонятся</div>
              <div>Карты, заканчивающиеся на <Tag color="orange">9999</Tag> - в обработке (PENDING)</div>
              <div>Остальные карты - <Tag color="green">успешные (SUCCESS)</Tag></div>
            </div>
          }
          type="info"
          style={{ marginBottom: 16 }}
        />

        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="Токен регистрации"
            name="token"
            rules={[{ required: true, message: 'Введите Токен регистрации' }]}
          >
            <Input
              placeholder="booking-id-123"
              size="large"
              disabled={!!token}
            />
          </Form.Item>

          <Form.Item
            label="Номер карты"
            name="cardNumber"
            rules={[
              { required: true, message: 'Введите номер карты' },
              { len: 16, message: 'Номер карты должен содержать 16 цифр' }
            ]}
          >
            <Input
              prefix={<CreditCardOutlined />}
              placeholder="4111111111111111"
              maxLength={16}
              size="large"
            />
          </Form.Item>

          <Form.Item
            label="Имя владельца карты"
            name="cardHolder"
            rules={[{ required: true, message: 'Введите имя владельца карты' }]}
          >
            <Input
              placeholder="IVAN IVANOV"
              size="large"
            />
          </Form.Item>


          <Form.Item
            label="CVV"
            name="cvv"
            rules={[
              { required: true, message: 'Введите CVV' },
              { len: 3, message: 'CVV должен содержать 3 цифры' }
            ]}
          >
            <Input
              prefix={<LockOutlined />}
              placeholder="123"
              maxLength={3}
              size="large"
            />
          </Form.Item>

          <Form.Item
            label="Срок действия (MM/YY)"
            name="expiryDate"
            rules={[{ required: true, message: 'Введите срок действия' }]}
          >
            <Input
              prefix={<CalendarOutlined />}
              placeholder="12/25"
              size="large"
            />
          </Form.Item>

          <Space direction="vertical" style={{ width: '100%' }}>
            <Button type="primary" htmlType="submit" loading={loading} block size="large">
              Оплатить
            </Button>

            <Space.Compact style={{ width: '100%' }}>
              <Button onClick={fillTestDataSuccess} style={{ flex: 1 }}>
                Успешная карта
              </Button>
              <Button onClick={fillTestDataPending} style={{ flex: 1 }}>
                Pending карта
              </Button>
              <Button onClick={fillTestDataFailed} style={{ flex: 1 }}>
                Отклоненная карта
              </Button>
            </Space.Compact>
          </Space>
        </Form>
      </Card>
    </div>
  );
};

export default PaymentPage;
