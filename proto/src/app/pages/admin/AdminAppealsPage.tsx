import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { Scale, ChevronRight, CheckCircle, XCircle } from 'lucide-react';
import { appeals } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function AdminAppealsPage() {
  const navigate = useNavigate();
  const [appealList, setAppealList] = useState(appeals);
  const [decideModal, setDecideModal] = useState<string | null>(null);
  const [decideForm, setDecideForm] = useState({ result: '', reason: '' });
  const [processing, setProcessing] = useState<string | null>(null);

  const handleDecide = async () => {
    if (!decideModal || !decideForm.result || !decideForm.reason) return;
    setProcessing(decideModal);
    await new Promise(r => setTimeout(r, 1000));
    setAppealList(prev => prev.map(a => a.id === decideModal ? {
      ...a,
      status: 'DECIDED',
      decision: decideForm.result,
      decisionReason: decideForm.reason,
      decidedAt: new Date().toISOString().replace('T', ' ').slice(0, 19),
    } : a));
    setProcessing(null);
    setDecideModal(null);
    setDecideForm({ result: '', reason: '' });
  };

  const pendingCount = appealList.filter(a => a.status !== 'DECIDED').length;

  return (
    <div>
      <PageHeader title="申诉复核工作台" subtitle={`共 ${appealList.length} 个申诉，${pendingCount} 个待复核`} />

      <div className="grid grid-cols-3 gap-4 mb-6">
        {[
          { label: '待复核', value: pendingCount, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: '已通过', value: appealList.filter(a => a.decision === 'APPROVED').length, color: 'text-green-600', bg: 'bg-green-50' },
          { label: '已驳回', value: appealList.filter(a => a.decision === 'REJECTED').length, color: 'text-red-600', bg: 'bg-red-50' },
        ].map((s, i) => (
          <div key={i} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-xs text-slate-500 mb-1">{s.label}</p>
            <p className={`text-xl ${s.color}`} style={{ fontWeight: 700 }}>{s.value}</p>
          </div>
        ))}
      </div>

      <div className="space-y-4">
        {appealList.map(appeal => (
          <div key={appeal.id} className="bg-white rounded-xl border border-slate-200 p-5">
            <div className="flex items-start justify-between mb-3">
              <div>
                <div className="flex items-center gap-3 mb-1">
                  <span className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{appeal.appealNo}</span>
                  <StatusBadge status={appeal.status} />
                  {appeal.decision && <StatusBadge status={appeal.decision} />}
                </div>
                <p className="text-xs text-slate-400">申诉人：{appeal.appealerName} · 关联举报：{appeal.reportId}</p>
              </div>
              <div className="flex items-center gap-2">
                <button onClick={() => navigate(`/admin/appeals/${appeal.id}`)} className="p-1.5 text-slate-400 hover:text-indigo-600">
                  <ChevronRight size={14} />
                </button>
                {appeal.status !== 'DECIDED' && (
                  <button
                    onClick={() => { setDecideModal(appeal.id); setDecideForm({ result: '', reason: '' }); }}
                    className="flex items-center gap-1 text-xs px-3 py-1.5 bg-indigo-100 text-indigo-700 rounded-lg hover:bg-indigo-200 transition-colors"
                  >
                    <Scale size={11} />复核
                  </button>
                )}
              </div>
            </div>
            <p className="text-sm text-slate-600 mb-2">{appeal.reason}</p>
            <p className="text-xs text-slate-400">提交时间：{appeal.createdAt}</p>
            {appeal.decisionReason && (
              <div className="mt-3 pt-3 border-t border-slate-100">
                <p className="text-xs text-slate-500">复核结果：<span className="text-slate-700">{appeal.decisionReason}</span></p>
              </div>
            )}
          </div>
        ))}
      </div>

      {/* Decide modal */}
      {decideModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl">
            <h3 className="text-slate-800 mb-4">申诉复核</h3>
            <div className="bg-amber-50 border border-amber-200 rounded-lg p-3 mb-4 text-sm text-amber-700">
              <p style={{ fontWeight: 600 }}>注意：若复核通过，将回滚相关处罚</p>
            </div>
            <div className="flex gap-3 mb-4">
              <button
                onClick={() => setDecideForm({ ...decideForm, result: 'APPROVED' })}
                className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${decideForm.result === 'APPROVED' ? 'bg-green-600 text-white' : 'border border-green-300 text-green-600 hover:bg-green-50'}`}
              >
                ✓ 复核通过（回滚处罚）
              </button>
              <button
                onClick={() => setDecideForm({ ...decideForm, result: 'REJECTED' })}
                className={`flex-1 py-2.5 rounded-lg text-sm transition-colors ${decideForm.result === 'REJECTED' ? 'bg-red-500 text-white' : 'border border-red-300 text-red-600 hover:bg-red-50'}`}
              >
                ✗ 驳回申诉
              </button>
            </div>
            <textarea
              value={decideForm.reason}
              onChange={e => setDecideForm({ ...decideForm, reason: e.target.value })}
              rows={3}
              placeholder="请输入复核意见..."
              className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none mb-4"
            />
            <div className="flex gap-2 justify-end">
              <button onClick={() => setDecideModal(null)} className="px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm">取消</button>
              <button
                onClick={handleDecide}
                disabled={!decideForm.result || !decideForm.reason || processing === decideModal}
                className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors disabled:opacity-50"
              >
                {processing ? '提交中...' : '确认复核'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
