import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router';
import { ChevronRight, Gavel, Search, CheckCircle } from 'lucide-react';
import { reports } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function AdminReportsPage() {
  const navigate = useNavigate();
  const [reportList, setReportList] = useState(reports);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [processing, setProcessing] = useState<string | null>(null);
  const [decideModal, setDecideModal] = useState<string | null>(null);
  const [decideForm, setDecideForm] = useState({ result: '', reason: '' });

  const filtered = reportList
    .filter(r => statusFilter === 'ALL' || r.status === statusFilter)
    .filter(r => !search || r.reportNo.includes(search) || r.workTitle.includes(search));

  const pendingCount = reportList.filter(r => r.status === 'PENDING').length;

  const handleDecide = async () => {
    if (!decideModal || !decideForm.result || !decideForm.reason) return;
    setProcessing(decideModal);
    await new Promise(r => setTimeout(r, 1000));
    setReportList(prev => prev.map(r => r.id === decideModal ? {
      ...r, status: 'DECIDED', decision: decideForm.result,
      decisionReason: decideForm.reason,
      decidedAt: new Date().toISOString().replace('T', ' ').slice(0, 19),
    } : r));
    setProcessing(null);
    setDecideModal(null);
    setDecideForm({ result: '', reason: '' });
  };

  return (
    <div>
      <PageHeader title="举报处理工作台" subtitle={`共 ${reportList.length} 个工单，${pendingCount} 个待处理`} />

      <div className="grid grid-cols-3 gap-4 mb-6">
        {[
          { label: '待裁决', value: pendingCount, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: '已裁决-成立', value: reportList.filter(r => r.decision === 'UPHELD').length, color: 'text-red-600', bg: 'bg-red-50' },
          { label: '已裁决-不成立', value: reportList.filter(r => r.decision === 'DISMISSED').length, color: 'text-slate-600', bg: 'bg-slate-50' },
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
          <input value={search} onChange={e => setSearch(e.target.value)} placeholder="搜索工单号/作品..." className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
        </div>
        <div className="flex gap-2">
          {['ALL', 'PENDING', 'DECIDED'].map(s => (
            <button key={s} onClick={() => setStatusFilter(s)} className={`px-3 py-2 rounded-lg text-sm transition-colors ${statusFilter === s ? 'bg-indigo-600 text-white' : 'border border-slate-200 text-slate-600 hover:border-indigo-300'}`}>
              {s === 'ALL' ? '全部' : s === 'PENDING' ? `待处理(${pendingCount})` : '已裁决'}
            </button>
          ))}
        </div>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50">
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">工单</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">举报人</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">关联作品</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">状态</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">证据</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">提交时间</th>
                <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(report => (
                <tr key={report.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                  <td className="px-5 py-4 text-sm text-slate-800" style={{ fontWeight: 500 }}>{report.reportNo}</td>
                  <td className="px-5 py-4 text-sm text-slate-600">{report.reporterName}</td>
                  <td className="px-5 py-4 text-sm text-slate-600">{report.workTitle}</td>
                  <td className="px-5 py-4">
                    <div className="flex gap-1">
                      <StatusBadge status={report.status} />
                      {report.decision && <StatusBadge status={report.decision} />}
                    </div>
                  </td>
                  <td className="px-5 py-4 text-sm text-slate-500">{report.evidenceFiles.length} 份</td>
                  <td className="px-5 py-4 text-sm text-slate-500">{report.createdAt.split(' ')[0]}</td>
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-2">
                      <button onClick={() => navigate(`/admin/reports/${report.id}`)} className="p-1.5 text-slate-400 hover:text-indigo-600">
                        <ChevronRight size={14} />
                      </button>
                      {report.status === 'PENDING' && (
                        <button
                          onClick={() => { setDecideModal(report.id); setDecideForm({ result: '', reason: '' }); }}
                          className="flex items-center gap-1 text-xs px-2.5 py-1 bg-indigo-100 text-indigo-700 rounded hover:bg-indigo-200 transition-colors"
                        >
                          <Gavel size={11} />裁决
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

      {decideModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-slate-800 mb-4">举报裁决</h3>
            <div className="flex gap-3 mb-4">
              <button onClick={() => setDecideForm({ ...decideForm, result: 'UPHELD' })} className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${decideForm.result === 'UPHELD' ? 'bg-red-500 text-white' : 'border border-red-300 text-red-600 hover:bg-red-50'}`}>✓ 举报成立</button>
              <button onClick={() => setDecideForm({ ...decideForm, result: 'DISMISSED' })} className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${decideForm.result === 'DISMISSED' ? 'bg-slate-600 text-white' : 'border border-slate-300 text-slate-600 hover:bg-slate-50'}`}>✗ 举报不成立</button>
            </div>
            <textarea value={decideForm.reason} onChange={e => setDecideForm({ ...decideForm, reason: e.target.value })} rows={3} placeholder="请输入裁决依据..." className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none mb-4" />
            <div className="flex gap-2 justify-end">
              <button onClick={() => setDecideModal(null)} className="px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm">取消</button>
              <button onClick={handleDecide} disabled={!decideForm.result || !decideForm.reason || processing === decideModal} className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors disabled:opacity-50">
                {processing ? '提交中...' : '确认裁决'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function AdminReportDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const report = reports.find(r => r.id === id) || reports[0];
  const [executing, setExecuting] = useState(false);
  const [executed, setExecuted] = useState(report.punishments.length > 0);

  const handleExecute = async () => {
    setExecuting(true);
    await new Promise(r => setTimeout(r, 1500));
    setExecuted(true);
    setExecuting(false);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/admin/reports')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">← 返回举报列表</button>
      </div>
      <PageHeader
        title={`举报详情 — ${report.reportNo}`}
        actions={<div className="flex gap-2"><StatusBadge status={report.status} size="md" />{report.decision && <StatusBadge status={report.decision} size="md" />}</div>}
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">举报信息</h3>
            <div className="space-y-3 text-sm">
              <div className="flex gap-4"><span className="text-slate-500 w-20">举报人</span><span className="text-slate-800">{report.reporterName}</span></div>
              <div className="flex gap-4"><span className="text-slate-500 w-20">关联作品</span><span className="text-slate-800">{report.workTitle}</span></div>
              <div className="flex gap-4"><span className="text-slate-500 w-20">侵权链接</span><span className="text-indigo-600 truncate">{report.infrUrl}</span></div>
              <div className="flex gap-4"><span className="text-slate-500 w-20">举报说明</span><span className="text-slate-700">{report.description}</span></div>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">证据材料</h3>
            {report.evidenceFiles.map((f, i) => (
              <div key={i} className="flex items-center gap-3 p-3 bg-slate-50 rounded-lg mb-2">
                <div className="flex-1"><p className="text-sm text-slate-700">{f.name}</p><code className="text-xs text-indigo-600">{f.hash}</code></div>
                <button className="text-xs text-indigo-600 hover:underline">查看</button>
              </div>
            ))}
          </div>

          {report.decision && (
            <div className="bg-white rounded-xl border border-slate-200 p-6">
              <h3 className="text-slate-800 mb-4">裁决记录</h3>
              <div className="space-y-3 text-sm">
                <div className="flex gap-4"><span className="text-slate-500 w-20">裁决结论</span><StatusBadge status={report.decision} /></div>
                <div className="flex gap-4"><span className="text-slate-500 w-20">裁决原因</span><span className="text-slate-700">{report.decisionReason}</span></div>
                <div className="flex gap-4"><span className="text-slate-500 w-20">裁决时间</span><span className="text-slate-700">{report.decidedAt}</span></div>
              </div>
            </div>
          )}

          {report.decision === 'UPHELD' && (
            <div className="bg-white rounded-xl border border-slate-200 p-6">
              <h3 className="text-slate-800 mb-4">处罚执行</h3>
              {executed ? (
                <div className="space-y-2">
                  {report.punishments.map((p, i) => (
                    <div key={i} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg text-sm">
                      <span className="text-slate-700">{p.detail}</span>
                      <StatusBadge status={p.status} />
                    </div>
                  ))}
                </div>
              ) : (
                <div>
                  <p className="text-sm text-slate-500 mb-3">根据违规规则，将执行以下处罚：</p>
                  <div className="space-y-2 mb-4">
                    <div className="p-3 bg-red-50 border border-red-100 rounded-lg text-sm text-red-700">扣除信用分 30 分</div>
                    <div className="p-3 bg-red-50 border border-red-100 rounded-lg text-sm text-red-700">强制下架相关内容</div>
                  </div>
                  <button onClick={handleExecute} disabled={executing} className="flex items-center gap-2 px-4 py-2 bg-red-500 text-white rounded-lg text-sm hover:bg-red-600 transition-colors disabled:opacity-60" style={{ fontWeight: 600 }}>
                    <Gavel size={14} />{executing ? '执行中...' : '确认执行处罚'}
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        <div>
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">工单摘要</h3>
            <div className="space-y-2 text-sm">
              <div className="flex justify-between"><span className="text-slate-500">工单号</span><span className="text-slate-700">{report.reportNo}</span></div>
              <div className="flex justify-between"><span className="text-slate-500">证据数</span><span className="text-slate-700">{report.evidenceFiles.length} 份</span></div>
              <div className="flex justify-between"><span className="text-slate-500">提交时间</span><span className="text-slate-700">{report.createdAt.split(' ')[0]}</span></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
