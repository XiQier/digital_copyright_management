import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router';
import { Users, Search, ChevronRight, CheckCircle, XCircle, Shield } from 'lucide-react';
import { adminUsers } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function AdminUsersPage() {
  const navigate = useNavigate();
  const [users, setUsers] = useState(adminUsers);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [processing, setProcessing] = useState<string | null>(null);

  const filtered = users
    .filter(u => statusFilter === 'ALL' || u.status === statusFilter)
    .filter(u => !search || u.realName.includes(search) || u.username.includes(search));

  const handleApprove = async (id: string) => {
    setProcessing(id);
    await new Promise(r => setTimeout(r, 1000));
    setUsers(prev => prev.map(u => u.id === id ? { ...u, status: 'ACTIVE', certStatus: 'ISSUED' } : u));
    setProcessing(null);
  };

  const handleReject = async (id: string) => {
    setProcessing(id);
    await new Promise(r => setTimeout(r, 1000));
    setUsers(prev => prev.map(u => u.id === id ? { ...u, status: 'REJECTED' } : u));
    setProcessing(null);
  };

  const pendingCount = users.filter(u => u.status === 'PENDING').length;

  return (
    <div>
      <PageHeader
        title="用户审核与证书"
        subtitle={`共 ${users.length} 个用户，${pendingCount} 个待审核`}
      />

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        {[
          { label: '待审核', value: users.filter(u => u.status === 'PENDING').length, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: '正常用户', value: users.filter(u => u.status === 'ACTIVE').length, color: 'text-green-600', bg: 'bg-green-50' },
          { label: '已冻结', value: users.filter(u => u.status === 'FROZEN').length, color: 'text-red-600', bg: 'bg-red-50' },
          { label: '证书已签发', value: users.filter(u => u.certStatus === 'ISSUED').length, color: 'text-indigo-600', bg: 'bg-indigo-50' },
        ].map((s, i) => (
          <div key={i} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-xs text-slate-500 mb-1">{s.label}</p>
            <p className={`text-xl ${s.color}`} style={{ fontWeight: 700 }}>{s.value}</p>
          </div>
        ))}
      </div>

      {/* Filters */}
      <div className="bg-white rounded-xl border border-slate-200 p-4 mb-5 flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[180px]">
          <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            value={search}
            onChange={e => setSearch(e.target.value)}
            placeholder="搜索用户名/姓名..."
            className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          />
        </div>
        <div className="flex gap-2">
          {['ALL', 'PENDING', 'ACTIVE', 'FROZEN', 'REJECTED'].map(s => (
            <button
              key={s}
              onClick={() => setStatusFilter(s)}
              className={`px-3 py-2 rounded-lg text-sm transition-colors ${statusFilter === s ? 'bg-indigo-600 text-white' : 'border border-slate-200 text-slate-600 hover:border-indigo-300'}`}
            >
              {s === 'ALL' ? '全部' : s === 'PENDING' ? `待审核(${pendingCount})` : s === 'ACTIVE' ? '正常' : s === 'FROZEN' ? '已冻结' : '已拒绝'}
            </button>
          ))}
        </div>
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50">
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">用户</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">角色</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">账号状态</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">证书状态</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">信用分</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">注册时间</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(user => (
                <tr key={user.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <div className="w-9 h-9 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-700 text-sm flex-shrink-0" style={{ fontWeight: 600 }}>
                        {user.realName.charAt(0)}
                      </div>
                      <div>
                        <p className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{user.realName}</p>
                        <p className="text-xs text-slate-400">@{user.username}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-5 py-4">
                    <span className={`text-xs px-2 py-0.5 rounded-full ${user.role === 'CREATOR' ? 'bg-purple-100 text-purple-700' : 'bg-blue-100 text-blue-700'}`} style={{ fontWeight: 500 }}>
                      {user.role}
                    </span>
                  </td>
                  <td className="px-5 py-4"><StatusBadge status={user.status} /></td>
                  <td className="px-5 py-4"><StatusBadge status={user.certStatus} /></td>
                  <td className="px-5 py-4">
                    {user.creditScore !== null ? (
                      <div className="flex items-center gap-2">
                        <div className="w-16 h-1.5 bg-slate-200 rounded-full overflow-hidden">
                          <div className="h-full bg-green-500 rounded-full" style={{ width: `${user.creditScore}%` }}></div>
                        </div>
                        <span className="text-xs text-slate-600">{user.creditScore}</span>
                      </div>
                    ) : '—'}
                  </td>
                  <td className="px-5 py-4 text-sm text-slate-500">{user.createdAt}</td>
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-2">
                      <button onClick={() => navigate(`/admin/users/${user.id}`)} className="p-1.5 text-slate-400 hover:text-indigo-600 transition-colors" title="查看详情">
                        <ChevronRight size={14} />
                      </button>
                      {user.status === 'PENDING' && (
                        <>
                          <button
                            onClick={() => handleApprove(user.id)}
                            disabled={processing === user.id}
                            className="flex items-center gap-1 text-xs px-2.5 py-1 bg-green-100 text-green-700 rounded hover:bg-green-200 transition-colors disabled:opacity-60"
                          >
                            <CheckCircle size={11} />
                            {processing === user.id ? '...' : '通过'}
                          </button>
                          <button
                            onClick={() => handleReject(user.id)}
                            disabled={processing === user.id}
                            className="flex items-center gap-1 text-xs px-2.5 py-1 bg-red-100 text-red-600 rounded hover:bg-red-200 transition-colors disabled:opacity-60"
                          >
                            <XCircle size={11} />
                            拒绝
                          </button>
                        </>
                      )}
                      {user.certStatus === 'ISSUED' && user.status === 'ACTIVE' && (
                        <button className="text-xs px-2.5 py-1 bg-orange-100 text-orange-600 rounded hover:bg-orange-200 transition-colors">
                          吊销证书
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export function AdminUserDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const user = adminUsers.find(u => u.id === id) || adminUsers[0];
  const [approving, setApproving] = useState(false);
  const [approved, setApproved] = useState(user.status === 'ACTIVE');

  const handleApprove = async () => {
    setApproving(true);
    await new Promise(r => setTimeout(r, 1200));
    setApproved(true);
    setApproving(false);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/admin/users')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          ← 返回用户列表
        </button>
      </div>

      <PageHeader title={`用户详情 — ${user.realName}`} actions={<StatusBadge status={user.status} size="md" />} />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-4">基本信息</h3>
          <div className="space-y-3 text-sm">
            {[
              { label: '用户名', value: user.username },
              { label: '真实姓名', value: user.realName },
              { label: '证件号码', value: user.idNumber },
              { label: '角色', value: user.role },
              { label: '注册时间', value: user.createdAt },
              { label: '信用分', value: user.creditScore !== null ? `${user.creditScore}/100` : '未初始化' },
            ].map((row, i) => (
              <div key={i} className="flex justify-between py-2 border-b border-slate-100">
                <span className="text-slate-500">{row.label}</span>
                <span className="text-slate-800">{row.value}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-4 flex items-center gap-2">
            <Shield size={16} className="text-indigo-500" />
            数字证书
          </h3>
          <div className="space-y-3 text-sm">
            <div className="flex justify-between py-2 border-b border-slate-100">
              <span className="text-slate-500">证书状态</span>
              <StatusBadge status={approved ? 'ISSUED' : user.certStatus} />
            </div>
            {user.certFp && (
              <div className="flex justify-between py-2 border-b border-slate-100">
                <span className="text-slate-500">证书指纹</span>
                <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded">{user.certFp}</code>
              </div>
            )}
            {user.certExpiry && (
              <div className="flex justify-between py-2 border-b border-slate-100">
                <span className="text-slate-500">有效期至</span>
                <span className="text-slate-800">{user.certExpiry}</span>
              </div>
            )}
          </div>

          {user.status === 'PENDING' && !approved && (
            <div className="mt-4 flex gap-2">
              <button
                onClick={handleApprove}
                disabled={approving}
                className="flex-1 py-2 bg-green-600 text-white rounded-lg text-sm hover:bg-green-700 transition-colors disabled:opacity-60"
              >
                {approving ? '签发中...' : '通过审核并签发证书'}
              </button>
              <button className="flex-1 py-2 border border-red-200 text-red-500 rounded-lg text-sm hover:bg-red-50 transition-colors">
                拒绝申请
              </button>
            </div>
          )}
          {approved && (
            <div className="mt-4 flex items-center gap-2 text-sm text-green-600">
              <CheckCircle size={14} />
              证书已签发
            </div>
          )}
        </div>

        {/* Audit history */}
        <div className="bg-white rounded-xl border border-slate-200 p-6 lg:col-span-2">
          <h3 className="text-slate-800 mb-4">审核历史</h3>
          <div className="text-sm text-slate-500">
            {user.status === 'PENDING' ? (
              <div className="py-4 text-center text-slate-400">待处理，尚无审核记录</div>
            ) : (
              <div className="space-y-2">
                <div className="flex items-center gap-4 py-2 border-b border-slate-100">
                  <span className="text-slate-400 text-xs w-40">{user.createdAt}</span>
                  <span>用户注册申请</span>
                  <StatusBadge status={user.status === 'ACTIVE' ? 'APPROVED' : user.status} />
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
