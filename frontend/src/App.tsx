import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Layout, Button } from 'antd';
import { LogoutOutlined, UserOutlined } from '@ant-design/icons';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import LoginPage from './pages/LoginPage';
import BookingPage from './pages/BookingPage';
import PaymentPage from './pages/PaymentPage';
import AdminPage from './pages/AdminPage';
import './App.css';

const { Header, Content } = Layout;

function ProtectedRoute({ children, adminOnly = false }: { children: React.ReactNode; adminOnly?: boolean }) {
  const { isAuthenticated, isAdmin } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (adminOnly && !isAdmin) {
    return <Navigate to="/booking" replace />;
  }

  return <>{children}</>;
}

function AppContent() {
  const { isAuthenticated, isAdmin, username, logout } = useAuth();

  if (!isAuthenticated) {
    return (
      <Router>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </Router>
    );
  }

  return (
    <Router>
      <Layout style={{ minHeight: '100vh' }}>
        <Header style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <div style={{ color: 'white', fontSize: '20px', fontWeight: 'bold' }}>
            Payment Service
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <div style={{ color: 'white', display: 'flex', alignItems: 'center', gap: '8px' }}>
              <UserOutlined />
              <span>{username}</span>
              {isAdmin && <span style={{ color: '#52c41a' }}>(Администратор)</span>}
            </div>
            <Button
              type="primary"
              danger
              icon={<LogoutOutlined />}
              onClick={logout}
            >
              Выход
            </Button>
          </div>
        </Header>
        <Content style={{ padding: '50px' }}>
          <Routes>
            {isAdmin ? (
              <>
                <Route path="/admin" element={<ProtectedRoute adminOnly><AdminPage /></ProtectedRoute>} />
                <Route path="*" element={<Navigate to="/admin" replace />} />
              </>
            ) : (
              <>
                <Route path="/booking" element={<ProtectedRoute><BookingPage /></ProtectedRoute>} />
                <Route path="/payment" element={<ProtectedRoute><PaymentPage /></ProtectedRoute>} />
                <Route path="*" element={<Navigate to="/booking" replace />} />
              </>
            )}
          </Routes>
        </Content>
      </Layout>
    </Router>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;
