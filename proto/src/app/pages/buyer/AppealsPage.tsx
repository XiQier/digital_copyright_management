import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { MessageSquare, Plus, ChevronRight, CheckCircle, Upload, X, ArrowLeft } from 'lucide-react';
import { appeals } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function AppealsPage() {
  const navigate = useNavigate();
  const [view, setView] = useState<'list' | 'new'>('list');
  const [form, setForm] = useState({ reportId: '', reason: '' });
  const [files, setFiles] = useState<Array<{ name: string; hash: string }>>([]);
  const [submitting, setSubmitting] = useState(false);
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.reason) return;
    setSubmitting(true);
    await new Promise(r => setTimeout(r, 1500));
    setSubmitted(true);
    setSubmitting(false);
  };

  if (view === 'new' && !submitted) {
    return (
      <div>
        <div className="flex items-center gap-2 mb-6">
          <button onClick={() => setView('list')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
            <ArrowLeft size={16} />返回申诉列表
          </button>
        </div>
        <PageHeader title="提交申诉" subtitle="对平台处罚决定提出申诉复核" />

        <div className="max-w-2xl space-y-5">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-2">关联举报/处罚ID <span className="text-red-500">*</span></label>
            <input
              value={form.reportId}
              onChange={e => setForm({ ...form, reportId: e.target.value })}
              placeholder="如：RPT-2026-0001"
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-2">申诉理由 <span className="text-red-500">*</span></label>
            <textarea
              value={form.reason}
              onChange={e => setForm({ ...form, reason: e.target.value })}
              rows={5}
              placeholder="请详细说明您的申诉理由，以及认为处罚决定不当的依据..."
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
            />
          </div>
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-3">补充证据（可选）</label>
            {files.map((f, i) => (
              <div key={i} className="flex items-center gap-3 p-3 bg-slate-50 rounded-lg mb-2">
                <div className="flex-1">
                  <p className="text-sm text-slate-700">{f.name}</p>
                  <code className="text-xs text-indigo-600">{f.hash}</code>
                </div>
                <button type="button" onClick={() => setFiles(p => p.filter((_, j) => j !== i))} className="text-slate-400 hover:text-red-400">
                  <X size={14} />
                </button>
              </div>
            ))}
            <button
              type="button"
              onClick={() => setFiles(p => [...p, { name: `evidence_${Date.now()}.pdf`, hash: `0xAppEv_${Math.random().toString(36).slice(2, 10)}` }])}
              className="flex items-center gap-2 px-4 py-2 border border-dashed border-slate-300 text-slate-500 rounded-lg text-sm hover:border-indigo-400 w-full justify-center"
            >
              <Upload size={14} />上传补充证据
            </button>
          </div>
          <form onSubmit={handleSubmit}>
            <button
              type="submit"
              disabled={submitting || !form.reason}
              className="flex items-center justify-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl transition-colors disabled:opacity-50"
              style={{ fontWeight: 600 }}
            >
              {submitting ? '提交中（签名中...）' : '提交申诉（数字签名）'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  if (submitted) {
    return (
      <div>
        <PageHeader title="我的申诉" />
        <div className="bg-white rounded-xl border border-slate-200 py-16 text-center">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <CheckCircle size={32} className="text-green-600" />
          </div>
          <h2 className="text-slate-800 mb-2">申诉已提交</h2>
          <p className="text-slate-500 text-sm mb-6">管理员将在5个工作日内完成复核，请关注站内消息。</p>
          <button onClick={() => { setSubmitted(false); setView('list'); }} className="px-5 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors">
            查看申诉列表
          </button>
        </div>
      </div>
    );
  }

  return (
    <div>
      <PageHeader
        title="我的申诉"
        subtitle="对平台处罚决定提出复核申请"
        actions={
          <button
            onClick={() => setView('new')}
            className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
            style={{ fontWeight: 500 }}
          >
            <Plus size={14} />
            新建申诉
          </button>
        }
      />

      <div className="space-y-4">
        {appeals.length === 0 && (
          <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
            <MessageSquare size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无申诉记录</p>
          </div>
        )}
        {appeals.map(appeal => (
          <div key={appeal.id} className="bg-white rounded-xl border border-slate-200 p-5">
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-3">
                <span className="text-sm text-slate-700" style={{ fontWeight: 500 }}>{appeal.appealNo}</span>
                <StatusBadge status={appeal.status} />
                {appeal.decision && <StatusBadge status={appeal.decision} />}
              </div>
            </div>
            <p className="text-sm text-slate-600 mb-2">申诉人：{appeal.appealerName}</p>
            <p className="text-sm text-slate-500 mb-2">关联举报：{appeal.reportId}</p>
            <p className="text-sm text-slate-500 truncate mb-3">申诉理由：{appeal.reason}</p>
            {appeal.decisionReason && (
              <div className="bg-slate-50 rounded-lg p-3 text-sm text-slate-600">
                <span style={{ fontWeight: 500 }}>复核结果：</span>{appeal.decisionReason}
              </div>
            )}
            <p className="text-xs text-slate-400 mt-2">提交时间：{appeal.createdAt}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
