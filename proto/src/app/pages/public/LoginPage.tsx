import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router';
import { Shield, Eye, EyeOff, AlertCircle } from 'lucide-react';
import { useAuth, UserRole } from '../../context/AuthContext';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd] = useState(false);
  const [role, setRole] = useState<UserRole>('BUYER');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!username || !password) {
      setError('请输入用户名和密码');
      return;
    }
    setLoading(true);
    await new Promise(r => setTimeout(r, 600));
    const ok = login(username, password, role);
    if (ok) {
      navigate(role === 'ADMIN' ? '/admin/users' : '/works');
    } else {
      setError('用户名或密码错误');
    }
    setLoading(false);
  };

  const quickLogin = (r: UserRole) => {
    setRole(r);
    const names: Record<UserRole, string> = { BUYER: 'zhang_buyer', CREATOR: 'li_creator', ADMIN: 'admin_wang' };
    setUsername(names[r]);
    setPassword('demo1234');
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-indigo-900 to-slate-900 flex items-center justify-center p-4">
      {/* Background decoration */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute top-1/4 left-1/4 w-64 h-64 bg-indigo-500/10 rounded-full blur-3xl"></div>
        <div className="absolute bottom-1/4 right-1/4 w-96 h-96 bg-purple-500/10 rounded-full blur-3xl"></div>
      </div>

      <div className="w-full max-w-md relative">
        {/* Logo */}
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-indigo-600 mb-4">
            <Shield size={32} className="text-white" />
          </div>
          <h1 className="text-white" style={{ fontSize: '1.5rem', fontWeight: 700 }}>数字版权平台</h1>
          <p className="text-indigo-300 text-sm mt-1">IP Rights Hub — 区块链确权存证</p>
        </div>

        <div className="bg-white rounded-2xl shadow-2xl p-8">
          <h2 className="text-slate-800 mb-6 text-center" style={{ fontSize: '1.25rem' }}>用户登录</h2>

          {/* Quick login */}
          <div className="mb-5">
            <p className="text-xs text-slate-500 mb-2">快速演示登录</p>
            <div className="flex gap-2">
              {(['BUYER', 'CREATOR', 'ADMIN'] as UserRole[]).map(r => (
                <button
                  key={r}
                  type="button"
                  onClick={() => quickLogin(r)}
                  className={`flex-1 py-2 text-xs rounded-lg border transition-colors ${role === r ? 'bg-indigo-600 text-white border-indigo-600' : 'border-slate-200 text-slate-600 hover:border-indigo-400 hover:text-indigo-600'}`}
                >
                  {r === 'BUYER' ? '买家' : r === 'CREATOR' ? '创作者' : '管理员'}
                </button>
              ))}
            </div>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="text-sm text-slate-700 block mb-1.5">用户名</label>
              <input
                type="text"
                value={username}
                onChange={e => setUsername(e.target.value)}
                placeholder="请输入用户名"
                className="w-full px-4 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none transition-all"
              />
            </div>
            <div>
              <label className="text-sm text-slate-700 block mb-1.5">密码</label>
              <div className="relative">
                <input
                  type={showPwd ? 'text' : 'password'}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder="请输入密码"
                  className="w-full px-4 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none transition-all pr-11"
                />
                <button
                  type="button"
                  onClick={() => setShowPwd(!showPwd)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"
                >
                  {showPwd ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            {error && (
              <div className="flex items-center gap-2 text-sm text-red-600 bg-red-50 px-3 py-2 rounded-lg">
                <AlertCircle size={14} />
                {error}
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-indigo-600 hover:bg-indigo-700 text-white py-2.5 rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
              style={{ fontWeight: 600 }}
            >
              {loading ? '登录中...' : '登录'}
            </button>
          </form>

          <p className="text-center text-sm text-slate-500 mt-5">
            还没有账号？{' '}
            <Link to="/register" className="text-indigo-600 hover:underline">立即注册</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
