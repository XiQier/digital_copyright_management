import React, { useState } from 'react';
import { User, Mail, Calendar, Shield, CreditCard, Edit2, CheckCircle } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function PersonalCenterPage() {
  const { user } = useAuth();
  const [editing, setEditing] = useState(false);
  const [email, setEmail] = useState(user?.email || '');
  const [saved, setSaved] = useState(false);

  if (!user) return null;

  const handleSave = () => {
    setSaved(true);
    setEditing(false);
    setTimeout(() => setSaved(false), 2000);
  };

  const stats = user.role === 'BUYER'
    ? [
        { label: '累计订单', value: '3', color: 'text-blue-600' },
        { label: '授权令牌', value: '1', color: 'text-green-600' },
        { label: '举报记录', value: '2', color: 'text-orange-600' },
      ]
    : user.role === 'CREATOR'
    ? [
        { label: '我的作品', value: '4', color: 'text-purple-600' },
        { label: '已上链', value: '2', color: 'text-indigo-600' },
        { label: '累计收入', value: '¥26,530', color: 'text-green-600' },
      ]
    : [
        { label: '待审用户', value: '1', color: 'text-orange-600' },
        { label: '待审作品', value: '2', color: 'text-blue-600' },
        { label: '举报工单', value: '5', color: 'text-red-600' },
      ];

  return (
    <div>
      <PageHeader title="个人中心" subtitle="管理您的账户信息" />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Profile Card */}
        <div className="lg:col-span-1">
          <div className="bg-white rounded-xl border border-slate-200 p-6 text-center">
            <div className="w-20 h-20 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center mx-auto mb-4 text-white text-2xl" style={{ fontWeight: 700 }}>
              {user.realName.charAt(0)}
            </div>
            <h2 className="text-slate-800 mb-1">{user.realName}</h2>
            <p className="text-slate-500 text-sm mb-3">@{user.username}</p>
            <div className="flex justify-center mb-4">
              <StatusBadge status={user.status} size="md" />
            </div>
            <div className="text-xs text-slate-400">注册于 {user.createdAt}</div>
          </div>

          {/* Stats */}
          <div className="bg-white rounded-xl border border-slate-200 p-5 mt-4">
            <h3 className="text-slate-700 mb-4" style={{ fontSize: '0.9rem' }}>数据概览</h3>
            <div className="space-y-3">
              {stats.map((stat, i) => (
                <div key={i} className="flex items-center justify-between">
                  <span className="text-sm text-slate-500">{stat.label}</span>
                  <span className={`text-sm ${stat.color}`} style={{ fontWeight: 600 }}>{stat.value}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Info */}
        <div className="lg:col-span-2 space-y-5">
          {/* Basic info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <div className="flex items-center justify-between mb-5">
              <h3 className="text-slate-800">基本信息</h3>
              <button
                onClick={() => setEditing(!editing)}
                className="flex items-center gap-1.5 text-sm text-indigo-600 hover:text-indigo-800 transition-colors"
              >
                <Edit2 size={14} />
                {editing ? '取消' : '编辑'}
              </button>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="text-xs text-slate-500 block mb-1">真实姓名</label>
                <div className="flex items-center gap-2 px-3 py-2.5 bg-slate-50 rounded-lg text-sm text-slate-700">
                  <User size={14} className="text-slate-400" />
                  {user.realName}
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">用户名</label>
                <div className="flex items-center gap-2 px-3 py-2.5 bg-slate-50 rounded-lg text-sm text-slate-700">
                  <User size={14} className="text-slate-400" />
                  {user.username}
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">角色</label>
                <div className="flex items-center gap-2 px-3 py-2.5 bg-slate-50 rounded-lg text-sm text-slate-700">
                  <Shield size={14} className="text-slate-400" />
                  {user.role === 'BUYER' ? '购买者' : user.role === 'CREATOR' ? '创作者' : '管理员'}
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">邮箱</label>
                {editing ? (
                  <input
                    value={email}
                    onChange={e => setEmail(e.target.value)}
                    className="w-full px-3 py-2.5 border border-indigo-300 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  />
                ) : (
                  <div className="flex items-center gap-2 px-3 py-2.5 bg-slate-50 rounded-lg text-sm text-slate-700">
                    <Mail size={14} className="text-slate-400" />
                    {email}
                  </div>
                )}
              </div>
            </div>
            {editing && (
              <div className="mt-4 flex gap-3">
                <button onClick={handleSave} className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors" style={{ fontWeight: 500 }}>
                  保存修改
                </button>
              </div>
            )}
            {saved && (
              <div className="mt-3 flex items-center gap-2 text-sm text-green-600">
                <CheckCircle size={14} />
                修改已保存
              </div>
            )}
          </div>

          {/* Certificate info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <Shield size={18} className="text-indigo-500" />
              数字证书
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="text-xs text-slate-500 block mb-1">证书状态</label>
                <StatusBadge status={user.certStatus} size="md" />
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">证书指纹</label>
                <code className="text-xs text-indigo-700 bg-indigo-50 px-3 py-1.5 rounded block">{user.certFp}</code>
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">有效期至</label>
                <div className="flex items-center gap-2 text-sm text-slate-700">
                  <Calendar size={14} className="text-slate-400" />
                  {user.certExpiry}
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-500 block mb-1">信用分</label>
                <div className="flex items-center gap-2">
                  <div className="flex-1 h-2 bg-slate-200 rounded-full overflow-hidden">
                    <div className="h-full bg-green-500 rounded-full" style={{ width: '95%' }}></div>
                  </div>
                  <span className="text-sm text-green-600" style={{ fontWeight: 600 }}>95/100</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
