import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { AuthProvider, useAuth } from '../AuthContext';
import * as api from '../../services/api';

// Mock the API
vi.mock('../../services/api', () => ({
  authAPI: {
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
  },
}));

// Test component that uses the auth context
const TestComponent = () => {
  const { user, isAuthenticated, loading } = useAuth();
  
  return (
    <div>
      <div data-testid="loading">{loading ? 'Loading' : 'Not Loading'}</div>
      <div data-testid="authenticated">{isAuthenticated ? 'Authenticated' : 'Not Authenticated'}</div>
      {user && <div data-testid="user-email">{user.email}</div>}
    </div>
  );
};

describe('AuthContext', () => {
  beforeEach(() => {
    // Clear localStorage before each test
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('should provide initial auth state', () => {
    render(
      <AuthProvider>
        <TestComponent />
      </AuthProvider>
    );

    expect(screen.getByTestId('authenticated')).toHaveTextContent('Not Authenticated');
    expect(screen.getByTestId('loading')).toHaveTextContent('Not Loading');
  });

  it('should restore user from localStorage on mount', async () => {
    const mockUser = {
      id: '123',
      email: 'test@example.com',
      firstName: 'Test',
      lastName: 'User',
    };

    localStorage.setItem('user', JSON.stringify(mockUser));
    localStorage.setItem('accessToken', 'fake-token');

    render(
      <AuthProvider>
        <TestComponent />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('authenticated')).toHaveTextContent('Authenticated');
      expect(screen.getByTestId('user-email')).toHaveTextContent('test@example.com');
    });
  });

  it('should handle login successfully', async () => {
    const mockAuthResponse = {
      data: {
        accessToken: 'new-token',
        refreshToken: 'new-refresh-token',
        userId: '123',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        userType: 'JOB_SEEKER',
      },
    };

    vi.mocked(api.authAPI.login).mockResolvedValue(mockAuthResponse);

    const LoginTestComponent = () => {
      const { login } = useAuth();
      
      return (
        <div>
          <button onClick={() => login({ email: 'test@example.com', password: 'password' })}>
            Login
          </button>
          <TestComponent />
        </div>
      );
    };

    render(
      <AuthProvider>
        <LoginTestComponent />
      </AuthProvider>
    );

    const loginButton = screen.getByText('Login');
    loginButton.click();

    await waitFor(() => {
      expect(api.authAPI.login).toHaveBeenCalledWith({
        email: 'test@example.com',
        password: 'password',
      });
    });
  });

  it('should handle logout', async () => {
    localStorage.setItem('accessToken', 'fake-token');
    localStorage.setItem('refreshToken', 'fake-refresh-token');

    vi.mocked(api.authAPI.logout).mockResolvedValue({ data: {} });

    const LogoutTestComponent = () => {
      const { logout, isAuthenticated } = useAuth();
      
      return (
        <div>
          <button onClick={logout}>Logout</button>
          <div data-testid="auth-status">{isAuthenticated ? 'Logged In' : 'Logged Out'}</div>
        </div>
      );
    };

    render(
      <AuthProvider>
        <LogoutTestComponent />
      </AuthProvider>
    );

    const logoutButton = screen.getByText('Logout');
    logoutButton.click();

    await waitFor(() => {
      expect(localStorage.getItem('accessToken')).toBeNull();
      expect(localStorage.getItem('refreshToken')).toBeNull();
      expect(screen.getByTestId('auth-status')).toHaveTextContent('Logged Out');
    });
  });

  it('should clear auth state on logout', async () => {
    const mockUser = {
      id: '123',
      email: 'test@example.com',
      firstName: 'Test',
      lastName: 'User',
    };

    localStorage.setItem('user', JSON.stringify(mockUser));
    localStorage.setItem('accessToken', 'fake-token');

    vi.mocked(api.authAPI.logout).mockResolvedValue({ data: {} });

    const LogoutTestComponent = () => {
      const { logout, user } = useAuth();
      
      return (
        <div>
          <button onClick={logout}>Logout</button>
          {user && <div data-testid="user-email">{user.email}</div>}
        </div>
      );
    };

    render(
      <AuthProvider>
        <LogoutTestComponent />
      </AuthProvider>
    );

    // Initially should have user
    await waitFor(() => {
      expect(screen.getByTestId('user-email')).toHaveTextContent('test@example.com');
    });

    // Click logout
    const logoutButton = screen.getByText('Logout');
    logoutButton.click();

    // User should be cleared
    await waitFor(() => {
      expect(screen.queryByTestId('user-email')).not.toBeInTheDocument();
    });
  });
});

