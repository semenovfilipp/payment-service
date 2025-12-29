import { useState, useEffect } from 'react';
import { Card, Table, Tag, Button, message, Space, Statistic, Row, Col } from 'antd';
import { ReloadOutlined } from '@ant-design/icons';
import apiClient from '../services/apiClient';

interface Stats {
  totalBookings: number;
  totalPayments: number;
  successfulPayments: number;
  failedPayments: number;
  pendingPayments: number;
}

interface Booking {
  id: string;
  userId: string;
  itemId: string;
  amount: number;
  currency: string;
  status: string;
  createdAt: string;
}

interface Payment {
  id: string;
  bookingId: string;
  status: string;
  provider: string;
  createdAt: string;
}

const AdminPage = () => {
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState<Stats>({
    totalBookings: 0,
    totalPayments: 0,
    successfulPayments: 0,
    failedPayments: 0,
    pendingPayments: 0,
  });

  const loadData = async () => {
    setLoading(true);
    try {
      const [bookingsRes, paymentsRes] = await Promise.all([
        apiClient.get('/api/admin/bookings'),
        apiClient.get('/api/admin/payments'),
      ]);

      setBookings(bookingsRes.data);
      setPayments(paymentsRes.data);

      setStats({
        totalBookings: bookingsRes.data.length,
        totalPayments: paymentsRes.data.length,
        successfulPayments: paymentsRes.data.filter((p: Payment) => p.status === 'SUCCESS').length,
        failedPayments: paymentsRes.data.filter((p: Payment) => p.status === 'FAILED').length,
        pendingPayments: paymentsRes.data.filter((p: Payment) => p.status === 'PENDING').length,
      });

      message.success('Данные загружены');
    } catch (error: any) {
      message.error('Ошибка загрузки данных. Проверьте права доступа (admin/admin123)');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const bookingColumns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 200 },
    { title: 'User ID', dataIndex: 'userId', key: 'userId' },
    { title: 'Item ID', dataIndex: 'itemId', key: 'itemId' },
    { title: 'Сумма', dataIndex: 'amount', key: 'amount' },
    { title: 'Валюта', dataIndex: 'currency', key: 'currency' },
    {
      title: 'Статус',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => (
        <Tag color={status === 'CONFIRMED' ? 'green' : status === 'PENDING' ? 'orange' : 'red'}>
          {status}
        </Tag>
      )
    },
  ];

  const paymentColumns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 200 },
    { title: 'Booking ID', dataIndex: 'bookingId', key: 'bookingId', width: 200 },
    {
      title: 'Статус',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => (
        <Tag color={status === 'SUCCESS' ? 'green' : status === 'FAILED' ? 'red' : 'orange'}>
          {status}
        </Tag>
      )
    },
    { title: 'Провайдер', dataIndex: 'provider', key: 'provider' },
  ];

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <Card title="Статистика">
        <Row gutter={16}>
          <Col span={8}>
            <Statistic title="Всего бронирований" value={stats.totalBookings} />
          </Col>
          <Col span={8}>
            <Statistic title="Всего платежей" value={stats.totalPayments} />
          </Col>
          <Col span={8}>
            <Statistic title="Успешных" value={stats.successfulPayments} valueStyle={{ color: '#3f8600' }} />
          </Col>
        </Row>
        <Row gutter={16} style={{ marginTop: 16 }}>
          <Col span={8}>
            <Statistic title="Ожидают" value={stats.pendingPayments} valueStyle={{ color: '#cf1322' }} />
          </Col>
          <Col span={8}>
            <Statistic title="Отклонено" value={stats.failedPayments} valueStyle={{ color: '#cf1322' }} />
          </Col>
        </Row>
      </Card>

      <Card
        title="Все бронирования"
        extra={
          <Button
            icon={<ReloadOutlined />}
            onClick={loadData}
            loading={loading}
          >
            Обновить
          </Button>
        }
      >
        <Table
          dataSource={bookings}
          columns={bookingColumns}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      <Card title="Все платежи">
        <Table
          dataSource={payments}
          columns={paymentColumns}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </Space>
  );
};

export default AdminPage;
