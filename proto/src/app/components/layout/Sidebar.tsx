import React, { useState } from 'react';
import { NavLink, useNavigate } from 'react-router';
import {
  LayoutGrid, ShoppingCart, Package, Key, FileText, Flag, MessageSquare,
  Shield, Upload, CheckSquare, Link, BarChart3, Users, Settings,
  AlertTriangle, Scale, Gavel, CreditCard, Bell, Archive, LogOut,
  ChevronLeft, ChevronRight, Home, BookOpen, User, Lock, FolderOpen, Menu
} from 'lucide-react';
import { useAuth, UserRole } from '../../context/AuthContext';

interface NavItem {
  label: string;
  path: string;
  icon: React.ReactNode;
}

const buyerNav: NavItem[] = [
  { label: '作品市场', path: '/works', icon: <LayoutGrid size={18} /> },
  { label: '购物车', path: '/cart', icon: <ShoppingCart size={18} /> },
  { label: '我的订单', path: '/orders', icon: <Package size={18} /> },
  { label: '我的授权', path: '/licenses', icon: <Key size={18} /> },
  { label: '我的合同', path: '/contracts', icon: <FileText size={18} /> },
  { label: '举报维权', path: '/reports', icon: <Flag size={18} /> },
  { label: '我的申诉', path: '/appeals', icon: <MessageSquare size={18} /> },
  { label: '证据包', path: '/evidence-packs', icon: <Archive size={18} /> },
];

const creatorNav: NavItem[] = [
  { label: '作品市场', path: '/works', icon: <LayoutGrid size={18} /> },
  { label: '我的作品', path: '/creator/works', icon: <BookOpen size={18} /> },
  { label: '上传作品', path: '/creator/works/new', icon: <Upload size={18} /> },
  { label: '确权上链', path: '/creator/onchain', icon: <Link size={18} /> },
  { label: '合同管理', path: '/contracts', icon: <FileText size={18} /> },
  { label: '举报维权', path: '/reports', icon: <Flag size={18} /> },
  { label: '证据包', path: '/evidence-packs', icon: <Archive size={18} /> },
];

const adminNav: NavItem[] = [
  { label: '用户审核', path: '/admin/users', icon: <Users size={18} /> },
  { label: '作品审核', path: '/admin/works', icon: <CheckSquare size={18} /> },
  { label: '敏感词库', path: '/admin/sensitive-words', icon: <Settings size={18} /> },
  { label: '违规规则', path: '/admin/violation-rules', icon: <AlertTriangle size={18} /> },
  { label: '举报工作台', path: '/admin/reports', icon: <Flag size={18} /> },
  { label: '申诉复核', path: '/admin/appeals', icon: <Scale size={18} /> },
  { label: '处罚管理', path: '/admin/punishments', icon: <Gavel size={18} /> },
];

const commonNav: NavItem[] = [
  { label: '个人中心', path: '/me', icon: <User size={18} /> },
  { label: '我的消息', path: '/messages', icon: <Bell size={18} /> },
  { label: '安全中心', path: '/security', icon: <Lock size={18} /> },
];

function getNavByRole(role: UserRole) {
  if (role === 'ADMIN') return adminNav;
  if (role === 'CREATOR') return creatorNav;
  return buyerNav;
}

function getRoleBadge(role: UserRole) {
  if (role === 'ADMIN') return { label: 'ADMIN', color: 'bg-red-100 text-red-700' };
  if (role === 'CREATOR') return { label: 'CREATOR', color: 'bg-purple-100 text-purple-700' };
  return { label: 'BUYER', color: 'bg-blue-100 text-blue-700' };
}

interface SidebarProps {
  collapsed: boolean;
  setCollapsed: (v: boolean) => void;
}

export function Sidebar({ collapsed, setCollapsed }: SidebarProps) {
  const { user, logout, switchRole, cartCount } = useAuth();
  const navigate = useNavigate();

  if (!user) return null;

  const navItems = getNavByRole(user.role);
  const badge = getRoleBadge(user.role);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div
      className={`h-full flex flex-col bg-slate-900 text-white transition-all duration-300 ${collapsed ? 'w-16' : 'w-60'}`}
      style={{ minHeight: '100vh' }}
    >
      {/* Logo */}
      <div className={`flex items-center gap-3 px-4 py-4 border-b border-slate-700 ${collapsed ? 'justify-center' : ''}`}>
        <div className="w-8 h-8 rounded-lg bg-indigo-500 flex items-center justify-center flex-shrink-0">
          <Shield size={18} className="text-white" />
        </div>
        {!collapsed && (
          <div>
            <div className="text-sm text-white" style={{ fontWeight: 600 }}>数字版权平台</div>
            <div className="text-xs text-slate-400">IP Rights Hub</div>
          </div>
        )}
        <button
          onClick={() => setCollapsed(!collapsed)}
          className="ml-auto text-slate-400 hover:text-white transition-colors"
        >
          {collapsed ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
        </button>
      </div>

      {/* User Info */}
      {!collapsed && (
        <div className="px-4 py-3 border-b border-slate-700">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-full bg-indigo-500 flex items-center justify-center text-sm flex-shrink-0" style={{ fontWeight: 600 }}>
              {user.realName.charAt(0)}
            </div>
            <div className="flex-1 min-w-0">
              <div className="text-sm text-white truncate">{user.realName}</div>
              <div className="text-xs text-slate-400 truncate">@{user.username}</div>
            </div>
            <span className={`text-xs px-2 py-0.5 rounded-full ${badge.color} flex-shrink-0`} style={{ fontWeight: 600 }}>
              {badge.label}
            </span>
          </div>
        </div>
      )}

      {/* Role Switch (Demo) */}
      {!collapsed && (
        <div className="px-4 py-3 border-b border-slate-700">
          <div className="text-xs text-slate-500 mb-2">切换角色（演示）</div>
          <div className="flex gap-1">
            {(['BUYER', 'CREATOR', 'ADMIN'] as UserRole[]).map(role => (
              <button
                key={role}
                onClick={() => { switchRole(role); navigate('/'); }}
                className={`flex-1 text-xs py-1 rounded transition-colors ${user.role === role ? 'bg-indigo-600 text-white' : 'bg-slate-700 text-slate-300 hover:bg-slate-600'}`}
              >
                {role === 'BUYER' ? '买家' : role === 'CREATOR' ? '创作者' : '管理'}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Navigation */}
      <div className="flex-1 overflow-y-auto py-3">
        {!collapsed && (
          <div className="px-4 mb-2 text-xs text-slate-500 uppercase tracking-wider">
            {user.role === 'ADMIN' ? '管理功能' : '业务功能'}
          </div>
        )}
        <nav className="space-y-0.5 px-2">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors text-sm relative ${
                  isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                } ${collapsed ? 'justify-center' : ''}`
              }
              title={collapsed ? item.label : undefined}
            >
              <span className="flex-shrink-0">{item.icon}</span>
              {!collapsed && <span>{item.label}</span>}
              {!collapsed && item.path === '/cart' && cartCount > 0 && (
                <span className="ml-auto bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center" style={{ fontWeight: 600 }}>
                  {cartCount}
                </span>
              )}
            </NavLink>
          ))}
        </nav>

        {!collapsed && (
          <div className="px-4 mt-4 mb-2 text-xs text-slate-500 uppercase tracking-wider">
            账户
          </div>
        )}
        <nav className="space-y-0.5 px-2 mt-2">
          {commonNav.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors text-sm ${
                  isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                } ${collapsed ? 'justify-center' : ''}`
              }
              title={collapsed ? item.label : undefined}
            >
              <span className="flex-shrink-0">{item.icon}</span>
              {!collapsed && <span>{item.label}</span>}
            </NavLink>
          ))}
        </nav>
      </div>

      {/* Logout */}
      <div className="p-2 border-t border-slate-700">
        <button
          onClick={handleLogout}
          className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-slate-300 hover:bg-red-900/40 hover:text-red-400 transition-colors text-sm ${collapsed ? 'justify-center' : ''}`}
          title={collapsed ? '退出登录' : undefined}
        >
          <LogOut size={18} />
          {!collapsed && <span>退出登录</span>}
        </button>
      </div>
    </div>
  );
}
