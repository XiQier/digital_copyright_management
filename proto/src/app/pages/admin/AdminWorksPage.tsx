import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router';
import { Search, ChevronRight, CheckCircle, XCircle, AlertTriangle } from 'lucide-react';
import { works } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge, WorkTypeBadge } from '../../components/ui/StatusBadge';

export function AdminWorksPage() {
  const navigate = useNavigate();
  const [workList, setWorkList] = useState(works);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [processing, setProcessing] = useState<string | null>(null);
  const [showRejectModal, setShowRejectModal] = useState<string | null>(null);
  const [reason, setReason] = useState('');

  const filtered = workList
    .filter(w => statusFilter === 'ALL' || w.auditStatus === statusFilter)
    .filter(w => !search || w.title.includes(search) || w.author.includes(search));

  const pendingCount = workList.filter(w => w.auditStatus === 'PENDING').length;

  const handleApprove = async (id: string) => {
    setProcessing(id);
    await new Promise(r => setTimeout(r, 1000));
    setWorkList(prev => prev.map(w => w.id === id ? { ...w, auditStatus: 'APPROVED', status: 'ONLINE' } : w));
    setProcessing(null);
  };

  const handleReject = async (id: string) => {
    setProcessing(id);
    await new Promise(r => setTimeout(r, 1000));
    setWorkList(prev => prev.map(w => w.id === id ? { ...w, auditStatus: 'REJECTED', status: 'OFFLINE' } : w));
    setProcessing(null);
    setShowRejectModal(null);
    setReason('');
  };

  const sensitiveHits: Record<string, string[]> = {
    'w006': ['盗版', '免费下载'],
  };

  return (
    <div>
      <PageHeader title="作品审核工作台" subtitle={`共 ${workList.length} 件作品，${pendingCount} 件待审核`} />

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        {[
          { label: '待审核', value: pendingCount, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: '已通过', value: workList.filter(w => w.auditStatus === 'APPROVED').length, color: 'text-green-600', bg: 'bg-green-50' },
          { label: '已拒绝', value: workList.filter(w => w.auditStatus === 'REJECTED').length, color: 'text-red-600', bg: 'bg-red-50' },
          { label: '已上链', value: workList.filter(w => w.isOnChain).length, color: 'text-indigo-600', bg: 'bg-indigo-50' },
        ].map((s, i) => (
          <div key={i} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-xs text-slate-500 mb-1">{s.label}</p>
            <p className={`text-xl ${s.color}`} style={{ fontWeight: 700 }}>{s.value}</p>
          </div>
        ))}
      </div>

      <div className="bg-white rounded-xl border border-slate-200 p-4 mb-5 flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[180px]">
          <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input value={search} onChange={e => setSearch(e.target.value)} placeholder="搜索作品标题/作者..." className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
        </div>
        <div className="flex gap-2">
          {['ALL', 'PENDING', 'APPROVED', 'REJECTED'].map(s => (
            <button key={s} onClick={() => setStatusFilter(s)} className={`px-3 py-2 rounded-lg text-sm transition-colors ${statusFilter === s ? 'bg-indigo-600 text-white' : 'border border-slate-200 text-slate-600 hover:border-indigo-300'}`}>
              {s === 'ALL' ? '全部' : s === 'PENDING' ? `待审核(${pendingCount})` : s === 'APPROVED' ? '已通过' : '已拒绝'}
            </button>
          ))}
        </div>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50">
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">作品</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">类型</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">审核状态</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">敏感词命中</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">提交时间</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(work => {
                const hits = sensitiveHits[work.id];
                return (
                  <tr key={work.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <img src={work.thumbnail} alt={work.title} className="w-10 h-10 rounded-lg object-cover flex-shrink-0" />
                        <div>
                          <p className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{work.title}</p>
                          <p className="text-xs text-slate-400">创作者：{work.author}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-4"><WorkTypeBadge type={work.type} /></td>
                    <td className="px-5 py-4">
                      <StatusBadge status={work.auditStatus === 'APPROVED' ? 'APPROVED' : work.auditStatus === 'PENDING' ? 'PENDING' : 'REJECTED'} />
                    </td>
                    <td className="px-5 py-4">
                      {hits ? (
                        <div className="flex flex-wrap gap-1">
                          {hits.map(h => (
                            <span key={h} className="inline-flex items-center gap-1 text-xs px-2 py-0.5 bg-orange-100 text-orange-600 rounded">
                              <AlertTriangle size={10} />{h}
                            </span>
                          ))}
                        </div>
                      ) : <span className="text-xs text-green-600">✓ 未命中</span>}
                    </td>
                    <td className="px-5 py-4 text-sm text-slate-500">{work.createdAt}</td>
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-2">
                        <button onClick={() => navigate(`/admin/works/${work.id}`)} className="p-1.5 text-slate-400 hover:text-indigo-600">
                          <ChevronRight size={14} />
                        </button>
                        {work.auditStatus === 'PENDING' && (
                          <>
                            <button onClick={() => handleApprove(work.id)} disabled={processing === work.id} className="flex items-center gap-1 text-xs px-2.5 py-1 bg-green-100 text-green-700 rounded hover:bg-green-200 transition-colors">
                              <CheckCircle size={11} />通过
                            </button>
                            <button onClick={() => setShowRejectModal(work.id)} className="flex items-center gap-1 text-xs px-2.5 py-1 bg-red-100 text-red-600 rounded hover:bg-red-200 transition-colors">
                              <XCircle size={11} />驳回
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      {showRejectModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-slate-800 mb-4">驳回作品</h3>
            <label className="text-sm text-slate-600 block mb-2">驳回原因 <span className="text-red-500">*</span></label>
            <textarea value={reason} onChange={e => setReason(e.target.value)} rows={3} placeholder="请输入驳回原因，将通知创作者..." className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none mb-4" />
            <div className="flex gap-2 justify-end">
              <button onClick={() => setShowRejectModal(null)} className="px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 transition-colors">取消</button>
              <button onClick={() => handleReject(showRejectModal)} disabled={!reason || processing === showRejectModal} className="px-4 py-2 bg-red-500 text-white rounded-lg text-sm hover:bg-red-600 transition-colors disabled:opacity-50">
                {processing ? '提交中...' : '确认驳回'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function AdminWorkDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const work = works.find(w => w.id === id) || works[0];
  const [auditResult, setAuditResult] = useState('');
  const [auditReason, setAuditReason] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [done, setDone] = useState(false);

  const handleAudit = async () => {
    if (!auditResult) return;
    setSubmitting(true);
    await new Promise(r => setTimeout(r, 1000));
    setDone(true);
    setSubmitting(false);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/admin/works')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">← 返回审核列表</button>
      </div>
      <PageHeader title={`作品审核 — ${work.title}`} actions={<StatusBadge status={work.auditStatus === 'APPROVED' ? 'APPROVED' : work.auditStatus === 'PENDING' ? 'PENDING' : 'REJECTED'} size="md" />} />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <img src={work.thumbnail} alt={work.title} className="w-full h-56 object-cover" />
            <div className="p-5">
              <h3 className="text-slate-800 mb-2">{work.title}</h3>
              <p className="text-sm text-slate-500 mb-3">创作者：{work.author} · {work.type} · ¥{work.price}</p>
              <p className="text-sm text-slate-600">{work.description}</p>
            </div>
          </div>

          {!done ? (
            <div className="bg-white rounded-xl border border-slate-200 p-6">
              <h3 className="text-slate-800 mb-4">审核裁决</h3>
              <div className="flex gap-3 mb-4">
                <button onClick={() => setAuditResult('APPROVED')} className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${auditResult === 'APPROVED' ? 'bg-green-600 text-white' : 'border border-green-300 text-green-600 hover:bg-green-50'}`}>✓ 审核通过</button>
                <button onClick={() => setAuditResult('REJECTED')} className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${auditResult === 'REJECTED' ? 'bg-red-500 text-white' : 'border border-red-300 text-red-600 hover:bg-red-50'}`}>✗ 审核驳回</button>
              </div>
              <textarea value={auditReason} onChange={e => setAuditReason(e.target.value)} rows={3} placeholder="填写审核意见（驳回时必填）..." className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none mb-4" />
              <button onClick={handleAudit} disabled={!auditResult || submitting} className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-colors disabled:opacity-50" style={{ fontWeight: 600 }}>
                {submitting ? '提交中...' : '提交审核结果'}
              </button>
            </div>
          ) : (
            <div className="bg-green-50 border border-green-200 rounded-xl p-5 flex items-center gap-2 text-green-700">
              <CheckCircle size={20} />
              审核结果已提交，已通知创作者。
            </div>
          )}
        </div>

        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">敏感词检测</h3>
            <div className="bg-green-50 rounded-lg p-3 text-sm text-green-700">✓ 未检测到敏感词命中</div>
          </div>
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">文件哈希</h3>
            <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded block break-all">{work.fileHash}</code>
          </div>
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">审核日志</h3>
            <p className="text-xs text-slate-400">首次审核，暂无历史记录</p>
          </div>
        </div>
      </div>
    </div>
  );
}
