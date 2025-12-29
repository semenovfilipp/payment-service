import { useState } from 'react';
import { Card, Form, Input, Button, message, Tabs } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import { useAuth } from '../contexts/AuthContext';

const LoginPage = () => {
  const [loginForm] = Form.useForm();
  const [registerForm] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();

  const fillTestData = (formType: 'login' | 'register') => {
    if (formType === 'login') {
      loginForm.setFieldsValue({
        username: 'user',
        password: 'password',
      });
    } else {
      registerForm.setFieldsValue({
        username: 'newuser',
        password: 'password',
        confirmPassword: 'password',
      });
    }
  };

  const fillAdminData = () => {
    loginForm.setFieldsValue({
      username: 'admin',
      password: 'admin123',
    });
  };

  const handleLogin = async (values: any) => {
    setLoading(true);
    try {
      const isAdmin = values.username === 'admin' && values.password === 'admin123';
      message.success(isAdmin ? 'Вход выполнен как администратор' : 'Вход выполнен');
      login(values.username, values.password, isAdmin);
    } catch (error) {
      message.error('Ошибка входа');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (values: any) => {
    setLoading(true);
    try {
      if (values.password !== values.confirmPassword) {
        message.error('Пароли не совпадают');
        setLoading(false);
        return;
      }
      message.success('Регистрация успешна! Вход выполнен.');
      login(values.username, values.password, false);
    } catch (error) {
      message.error('Ошибка регистрации');
    } finally {
      setLoading(false);
    }
  };

  const loginTab = (
    <Form form={loginForm} onFinish={handleLogin} layout="vertical">
      <Form.Item
        name="username"
        rules={[{ required: true, message: 'Введите имя пользователя' }]}
      >
        <Input
          prefix={<UserOutlined />}
          placeholder="Имя пользователя"
          size="large"
        />
      </Form.Item>

      <Form.Item
        name="password"
        rules={[{ required: true, message: 'Введите пароль' }]}
      >
        <Input.Password
          prefix={<LockOutlined />}
          placeholder="Пароль"
          size="large"
        />
      </Form.Item>

      <Form.Item style={{ marginBottom: '8px' }}>
        <Button type="primary" htmlType="submit" loading={loading} block size="large">
          Войти
        </Button>
      </Form.Item>

      <Form.Item>
        <Button onClick={() => fillTestData('login')} block>
          Заполнить тестовыми данными (user)
        </Button>
      </Form.Item>

      <Form.Item>
        <Button onClick={fillAdminData} block type="dashed">
          Заполнить данными админа
        </Button>
      </Form.Item>
    </Form>
  );

  const registerTab = (
    <Form form={registerForm} onFinish={handleRegister} layout="vertical">
      <Form.Item
        name="username"
        rules={[{ required: true, message: 'Введите имя пользователя' }]}
      >
        <Input
          prefix={<UserOutlined />}
          placeholder="Имя пользователя"
          size="large"
        />
      </Form.Item>

      <Form.Item
        name="password"
        rules={[{ required: true, message: 'Введите пароль' }]}
      >
        <Input.Password
          prefix={<LockOutlined />}
          placeholder="Пароль"
          size="large"
        />
      </Form.Item>

      <Form.Item
        name="confirmPassword"
        rules={[{ required: true, message: 'Подтвердите пароль' }]}
      >
        <Input.Password
          prefix={<LockOutlined />}
          placeholder="Подтвердите пароль"
          size="large"
        />
      </Form.Item>

      <Form.Item style={{ marginBottom: '8px' }}>
        <Button type="primary" htmlType="submit" loading={loading} block size="large">
          Зарегистрироваться
        </Button>
      </Form.Item>

      <Form.Item>
        <Button onClick={() => fillTestData('register')} block>
          Заполнить тестовыми данными
        </Button>
      </Form.Item>
    </Form>
  );

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      minHeight: '100vh',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    }}>
      <Card
        style={{ width: 450, boxShadow: '0 4px 12px rgba(0,0,0,0.15)' }}
        title={
          <div style={{ textAlign: 'center', fontSize: '24px', fontWeight: 'bold' }}>
            Payment Service
          </div>
        }
      >
        <Tabs
          defaultActiveKey="login"
          centered
          items={[
            {
              key: 'login',
              label: 'Вход',
              children: loginTab,
            },
            {
              key: 'register',
              label: 'Регистрация',
              children: registerTab,
            },
          ]}
        />
      </Card>
    </div>
  );
};

export default LoginPage;
