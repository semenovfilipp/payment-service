import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import { Layout, Menu } from 'antd';
import BookingPage from './pages/BookingPage';
import PaymentPage from './pages/PaymentPage';
import AdminPage from './pages/AdminPage';
import './App.css';

const { Header, Content } = Layout;

function App() {
  return (
    <Router>
      <Layout style={{ minHeight: '100vh' }}>
        <Header>
          <div style={{ float: 'left', color: 'white', fontSize: '20px', marginRight: '50px' }}>
            Payment Service
          </div>
          <Menu
            theme="dark"
            mode="horizontal"
            defaultSelectedKeys={['1']}
            items={[
              { key: '1', label: <Link to="/">Бронирования</Link> },
              { key: '2', label: <Link to="/payments">Платежи</Link> },
              { key: '3', label: <Link to="/admin">Админка</Link> },
            ]}
          />
        </Header>
        <Content style={{ padding: '50px' }}>
          <Routes>
            <Route path="/" element={<BookingPage />} />
            <Route path="/payments" element={<PaymentPage />} />
            <Route path="/admin" element={<AdminPage />} />
          </Routes>
        </Content>
      </Layout>
    </Router>
  );
}

export default App;
