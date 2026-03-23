import React, { createContext, useContext, useState, ReactNode } from 'react';

export type UserRole = 'BUYER' | 'CREATOR' | 'ADMIN';
export type UserStatus = 'PENDING' | 'ACTIVE' | 'REJECTED' | 'FROZEN';
export type CertStatus = 'PENDING' | 'ISSUED' | 'REVOKED' | 'EXPIRED';

export interface User {
  id: string;
  username: string;
  realName: string;
  role: UserRole;
  status: UserStatus;
  certStatus: CertStatus;
  certFp: string;
  certExpiry: string;
  avatar?: string;
  email: string;
  createdAt: string;
}

interface AuthContextType {
  user: User | null;
  isLoggedIn: boolean;
  login: (username: string, password: string, role?: UserRole) => boolean;
  logout: () => void;
  switchRole: (role: UserRole) => void;
  cartCount: number;
  setCartCount: (count: number) => void;
}

const mockUsers: Record<string, User> = {
  buyer: {
    id: 'u001',
    username: 'zhang_buyer',
    realName: '张三',
    role: 'BUYER',
    status: 'ACTIVE',
    certStatus: 'ISSUED',
    certFp: 'A1:B2:C3:D4:E5:F6:78:9A',
    certExpiry: '2026-12-31',
    email: 'zhangsan@example.com',
    createdAt: '2024-01-15',
  },
  creator: {
    id: 'u002',
    username: 'li_creator',
    realName: '李四',
    role: 'CREATOR',
    status: 'ACTIVE',
    certStatus: 'ISSUED',
    certFp: 'B2:C3:D4:E5:F6:A1:89:BC',
    certExpiry: '2026-11-30',
    email: 'lisi@example.com',
    createdAt: '2024-02-20',
  },
  admin: {
    id: 'u003',
    username: 'admin_wang',
    realName: '王管理',
    role: 'ADMIN',
    status: 'ACTIVE',
    certStatus: 'ISSUED',
    certFp: 'C3:D4:E5:F6:A1:B2:9C:DE',
    certExpiry: '2027-06-30',
    email: 'admin@example.com',
    createdAt: '2023-06-01',
  },
};

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [cartCount, setCartCount] = useState(2);

  const login = (username: string, password: string, role: UserRole = 'BUYER') => {
    const roleKey = role.toLowerCase() as keyof typeof mockUsers;
    const mockUser = mockUsers[roleKey];
    if (mockUser) {
      setUser(mockUser);
      return true;
    }
    // fallback
    setUser(mockUsers.buyer);
    return true;
  };

  const logout = () => {
    setUser(null);
  };

  const switchRole = (role: UserRole) => {
    const roleKey = role.toLowerCase() as keyof typeof mockUsers;
    const mockUser = mockUsers[roleKey];
    if (mockUser) {
      setUser(mockUser);
    }
  };

  return (
    <AuthContext.Provider value={{
      user,
      isLoggedIn: !!user,
      login,
      logout,
      switchRole,
      cartCount,
      setCartCount,
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
