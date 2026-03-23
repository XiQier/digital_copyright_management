import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { Plus, Edit, Upload, Link, Eye, ToggleLeft, ToggleRight, CheckCircle, BookOpen } from 'lucide-react';
import { creatorWorks } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge, WorkTypeBadge } from '../../components/ui/StatusBadge';

export function MyWorksPage() {
  const navigate = useNavigate();
  const [works, setWorks] = useState(creatorWorks);
  const [submitting, setSubmitting] = useState<string | null>(null);

  const handleSubmitAudit = async (id: string) => {
    setSubmitting(id);
    await new Promise(r => setTimeout(r, 1200));
    setWorks(prev => prev.map(w => w.id === id ? { ...w, auditStatus: 'PENDING', status: 'PENDING_AUDIT' } : w));
    setSubmitting(null);
  };

  const handleToggleStatus = async (id: string) => {
    setWorks(prev => prev.map(w => w.id === id ? { ...w, status: w.status === 'ONLINE' ? 'OFFLINE' : 'ONLINE' } : w));
  };

  const stats = [
    { label: '全部作品', value: works.length, color: 'text-slate-700', bg: 'bg-slate-50' },
    { label: '已上架', value: works.filter(w => w.status === 'ONLINE').length, color: 'text-green-700', bg: 'bg-green-50' },
    { label: '已上链', value: works.filter(w => w.isOnChain).length, color: 'text-indigo-700', bg: 'bg-indigo-50' },
    { label: '总收入', value: `¥${works.reduce((s, w) => s + w.income, 0).toLocaleString()}`, color: 'text-purple-700', bg: 'bg-purple-50' },
  ];

  return (
    <div>
      <PageHeader
        title="我的作品"
        subtitle="管理您发布的数字版权作品"
        actions={
          <button
            onClick={() => navigate('/creator/works/new')}
            className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
            style={{ fontWeight: 500 }}
          >
            <Plus size={14} />
            上传作品
          </button>
        }
      />

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        {stats.map((s, i) => (
          <div key={i} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-xs text-slate-500 mb-1">{s.label}</p>
            <p className={`text-xl ${s.color}`} style={{ fontWeight: 700 }}>{s.value}</p>
          </div>
        ))}
      </div>

      {/* Works table */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50">
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">作品</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">类型</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">价格</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">审核</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">上架</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">已售/收入</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">上链</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody>
              {works.map(work => (
                <tr key={work.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <img src={work.thumbnail} alt={work.title} className="w-10 h-10 rounded-lg object-cover flex-shrink-0" />
                      <div>
                        <p className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{work.title}</p>
                        <p className="text-xs text-slate-400">{work.createdAt}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-5 py-4"><WorkTypeBadge type={work.type} /></td>
                  <td className="px-5 py-4 text-sm text-slate-700">¥{work.price}</td>
                  <td className="px-5 py-4">
                    <StatusBadge status={work.auditStatus === 'APPROVED' ? 'APPROVED' : work.auditStatus === 'PENDING' ? 'PENDING' : 'REJECTED'} />
                  </td>
                  <td className="px-5 py-4">
                    {work.auditStatus === 'APPROVED' ? (
                      <button onClick={() => handleToggleStatus(work.id)} className="text-slate-400 hover:text-indigo-600 transition-colors">
                        {work.status === 'ONLINE' ? <ToggleRight size={24} className="text-green-500" /> : <ToggleLeft size={24} />}
                      </button>
                    ) : (
                      <span className="text-xs text-slate-400">—</span>
                    )}
                  </td>
                  <td className="px-5 py-4">
                    <p className="text-sm text-slate-700">{work.sales} 次</p>
                    <p className="text-xs text-green-600">¥{work.income.toLocaleString()}</p>
                  </td>
                  <td className="px-5 py-4">
                    {work.isOnChain ? (
                      <span className="text-xs text-indigo-600 flex items-center gap-1">
                        <CheckCircle size={12} />已上链
                      </span>
                    ) : (
                      <button
                        onClick={() => navigate(`/creator/works/${work.id}/evidence`)}
                        className="text-xs text-indigo-600 hover:underline flex items-center gap-1"
                      >
                        <Link size={12} />确权上链
                      </button>
                    )}
                  </td>
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => navigate(`/creator/works/${work.id}`)}
                        className="p-1.5 text-slate-400 hover:text-indigo-600 transition-colors"
                        title="管理"
                      >
                        <Edit size={14} />
                      </button>
                      {work.auditStatus === 'PENDING' || work.status === 'DRAFT' ? (
                        <button
                          onClick={() => handleSubmitAudit(work.id)}
                          disabled={submitting === work.id}
                          className="text-xs px-2 py-1 bg-indigo-100 text-indigo-600 rounded hover:bg-indigo-200 transition-colors disabled:opacity-60 whitespace-nowrap"
                        >
                          {submitting === work.id ? '提交中...' : '提交审核'}
                        </button>
                      ) : null}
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
