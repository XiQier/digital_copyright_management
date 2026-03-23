import React, { useState } from 'react';
import { Gavel, RotateCcw, Search } from 'lucide-react';
import { punishments } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

const punishTypeLabels: Record<string, { label: string; color: string }> = {
  DEDUCT_CREDIT: { label: '扣除信用分', color: 'bg-orange-100 text-orange-700' },
  FREEZE_ACCOUNT: { label: '冻结账号', color: 'bg-red-100 text-red-700' },
  TAKEDOWN: { label: '强制下架', color: 'bg-purple-100 text-purple-700' },
  WARN: { label: '发出警告', color: 'bg-yellow-100 text-yellow-700' },
};

export function PunishmentsPage() {
  const [puns, setPuns] = useState(punishments);
  const [search, setSearch] = useState('');
  const [revoking, setRevoking] = useState<string | null>(null);

  const filtered = puns.filter(p =>
    !search || p.targetName.includes(search) || p.detail.includes(search)
  );

  const handleRevoke = async (id: string) => {
    if (!confirm('确定要撤销该处罚吗？操作将被记录留痕。')) return;
    setRevoking(id);
    await new Promise(r => setTimeout(r, 1000));
    setPuns(prev => prev.map(p => p.id === id ? { ...p, status: 'REVOKED_P' } : p));
    setRevoking(null);
  };

  const creditChanges = [
    { user: '周申诉人', before: 92, after: 62, change: -30, reason: '版权侵权', time: '2026-01-25' },
    { user: '张三', before: 100, after: 100, change: 0, reason: '—', time: '—' },
  ];

  return (
    <div>
      <PageHeader title="处罚与信用管理" subtitle="处罚执行记录与用户信用分变化" />

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        {[
          { label: '总处罚数', value: puns.length, color: 'text-slate-700', bg: 'bg-slate-50' },
          { label: '已执行', value: puns.filter(p => p.status === 'DONE').length, color: 'text-green-600', bg: 'bg-green-50' },
          { label: '已撤销', value: puns.filter(p => p.status === 'REVOKED_P').length, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: '信用扣分总计', value: '-40', color: 'text-red-600', bg: 'bg-red-50' },
        ].map((s, i) => (
          <div key={i} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-xs text-slate-500 mb-1">{s.label}</p>
            <p className={`text-xl ${s.color}`} style={{ fontWeight: 700 }}>{s.value}</p>
          </div>
        ))}
      </div>

      {/* Search */}
      <div className="bg-white rounded-xl border border-slate-200 p-4 mb-5">
        <div className="relative max-w-sm">
          <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input value={search} onChange={e => setSearch(e.target.value)} placeholder="搜索对象/内容..." className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
        </div>
      </div>

      {/* Punishment records */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden mb-6">
        <div className="px-5 py-3 border-b border-slate-100 bg-slate-50">
          <h3 className="text-slate-700 text-sm" style={{ fontWeight: 600 }}>处罚记录</h3>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-100">
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">处罚对象</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">处罚类型</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">详情</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">关联规则</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">状态</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">执行时间</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(pun => {
                const typeInfo = punishTypeLabels[pun.type] || { label: pun.type, color: 'bg-slate-100 text-slate-600' };
                return (
                  <tr key={pun.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                    <td className="px-5 py-4">
                      <p className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{pun.targetName}</p>
                      <p className="text-xs text-slate-400">{pun.targetType === 'USER' ? '用户' : '作品'}</p>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`text-xs px-2.5 py-0.5 rounded-full ${typeInfo.color}`} style={{ fontWeight: 500 }}>
                        {typeInfo.label}
                      </span>
                    </td>
                    <td className="px-5 py-4 text-sm text-slate-600">{pun.detail}</td>
                    <td className="px-5 py-4"><code className="text-xs text-slate-500 bg-slate-100 px-1.5 py-0.5 rounded">{pun.ruleCode}</code></td>
                    <td className="px-5 py-4"><StatusBadge status={pun.status === 'REVOKED_P' ? 'REVOKED' : pun.status} /></td>
                    <td className="px-5 py-4 text-xs text-slate-500">{pun.executedAt}</td>
                    <td className="px-5 py-4">
                      {pun.status === 'DONE' && (
                        <button
                          onClick={() => handleRevoke(pun.id)}
                          disabled={revoking === pun.id}
                          className="flex items-center gap-1 text-xs px-2.5 py-1 border border-orange-300 text-orange-600 rounded hover:bg-orange-50 transition-colors disabled:opacity-60"
                        >
                          <RotateCcw size={11} />
                          {revoking === pun.id ? '撤销中...' : '撤销'}
                        </button>
                      )}
                      {pun.status === 'REVOKED_P' && (
                        <span className="text-xs text-slate-400">已撤销留痕</span>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      {/* Credit changes */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="px-5 py-3 border-b border-slate-100 bg-slate-50">
          <h3 className="text-slate-700 text-sm" style={{ fontWeight: 600 }}>用户信用分变化统计</h3>
        </div>
        <table className="w-full">
          <thead>
            <tr className="border-b border-slate-100">
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">用户</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">变化前</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">变化后</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">变化量</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">原因</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">时间</th>
            </tr>
          </thead>
          <tbody>
            {creditChanges.map((c, i) => (
              <tr key={i} className="border-b border-slate-100 hover:bg-slate-50">
                <td className="px-5 py-4 text-sm text-slate-800">{c.user}</td>
                <td className="px-5 py-4 text-sm text-slate-600">{c.before}</td>
                <td className="px-5 py-4 text-sm text-slate-600">{c.after}</td>
                <td className="px-5 py-4">
                  <span className={`text-sm ${c.change < 0 ? 'text-red-600' : c.change > 0 ? 'text-green-600' : 'text-slate-400'}`} style={{ fontWeight: 600 }}>
                    {c.change < 0 ? c.change : c.change > 0 ? `+${c.change}` : '—'}
                  </span>
                </td>
                <td className="px-5 py-4 text-sm text-slate-600">{c.reason}</td>
                <td className="px-5 py-4 text-sm text-slate-500">{c.time}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
