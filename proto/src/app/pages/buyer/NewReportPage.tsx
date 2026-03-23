import React, { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import { ArrowLeft, Upload, X, Flag, CheckCircle } from 'lucide-react';
import { works } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';

export function NewReportPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const prefillWorkId = searchParams.get('workId') || '';
  const prefillWorkTitle = searchParams.get('workTitle') || '';

  const [form, setForm] = useState({
    infrUrl: '',
    workId: prefillWorkId,
    description: '',
  });
  const [files, setFiles] = useState<Array<{ name: string; hash: string }>>([]);
  const [submitting, setSubmitting] = useState(false);
  const [submitted, setSubmitted] = useState(false);

  const handleAddFile = () => {
    const mockFile = {
      name: `screenshot_${Date.now()}.png`,
      hash: `0xEvHash_${Math.random().toString(36).slice(2, 10)}`,
    };
    setFiles(prev => [...prev, mockFile]);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.infrUrl || !form.description) return;
    setSubmitting(true);
    await new Promise(r => setTimeout(r, 1500));
    setSubmitted(true);
    setSubmitting(false);
  };

  if (submitted) {
    return (
      <div>
        <PageHeader title="新建举报" />
        <div className="bg-white rounded-xl border border-slate-200 py-16 text-center">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <CheckCircle size={32} className="text-green-600" />
          </div>
          <h2 className="text-slate-800 mb-2">举报已提交</h2>
          <p className="text-slate-500 text-sm mb-6">您的举报工单已提交，管理员将在3个工作日内处理，请关注站内消息通知。</p>
          <div className="flex justify-center gap-3">
            <button onClick={() => navigate('/reports')} className="px-5 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors">
              查看举报列表
            </button>
            <button onClick={() => setSubmitted(false)} className="px-5 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 transition-colors">
              继续新建
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/reports')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回
        </button>
      </div>

      <PageHeader title="新建举报" subtitle="提交侵权举报，维护您的版权权益" />

      <div className="max-w-2xl">
        <form onSubmit={handleSubmit} className="space-y-5">
          {/* Infr URL */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-2">侵权链接 <span className="text-red-500">*</span></label>
            <input
              value={form.infrUrl}
              onChange={e => setForm({ ...form, infrUrl: e.target.value })}
              placeholder="https://..."
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
            <p className="text-xs text-slate-400 mt-1">请提供发现侵权内容的完整URL地址</p>
          </div>

          {/* Work association */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-2">关联作品（可选）</label>
            <select
              value={form.workId}
              onChange={e => setForm({ ...form, workId: e.target.value })}
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            >
              <option value="">-- 请选择被侵权作品 --</option>
              {works.map(w => (
                <option key={w.id} value={w.id}>{w.title}</option>
              ))}
            </select>
          </div>

          {/* Evidence files */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-3">截图证据</label>
            {files.length > 0 && (
              <div className="space-y-2 mb-3">
                {files.map((f, i) => (
                  <div key={i} className="flex items-center gap-3 p-3 bg-slate-50 rounded-lg">
                    <div className="flex-1">
                      <p className="text-sm text-slate-700">{f.name}</p>
                      <code className="text-xs text-indigo-600">{f.hash}</code>
                    </div>
                    <button type="button" onClick={() => setFiles(prev => prev.filter((_, j) => j !== i))} className="text-slate-400 hover:text-red-400">
                      <X size={14} />
                    </button>
                  </div>
                ))}
              </div>
            )}
            <button
              type="button"
              onClick={handleAddFile}
              className="flex items-center gap-2 px-4 py-2 border border-dashed border-slate-300 text-slate-500 rounded-lg text-sm hover:border-indigo-400 hover:text-indigo-600 transition-colors w-full justify-center"
            >
              <Upload size={14} />
              点击上传截图（系统自动计算文件哈希）
            </button>
            <p className="text-xs text-slate-400 mt-1">支持 PNG/JPG/PDF，每张不超过10MB</p>
          </div>

          {/* Description */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-2">举报说明 <span className="text-red-500">*</span></label>
            <textarea
              value={form.description}
              onChange={e => setForm({ ...form, description: e.target.value })}
              rows={4}
              placeholder="请详细描述侵权情况，包括侵权内容、发现时间等..."
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
            />
          </div>

          {/* Notice */}
          <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 text-sm text-amber-700">
            <p style={{ fontWeight: 600 }} className="mb-1">提交说明</p>
            <p className="text-xs">提交举报将使用您的数字证书进行签名（X-Cert-Fp / X-Signature），以确保举报的真实性和不可抵赖性。虚假举报将承担相应法律责任。</p>
          </div>

          <button
            type="submit"
            disabled={submitting || !form.infrUrl || !form.description}
            className="flex items-center justify-center gap-2 px-6 py-3 bg-red-500 hover:bg-red-600 text-white rounded-xl transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            style={{ fontWeight: 600 }}
          >
            <Flag size={16} />
            {submitting ? '提交中（签名中...）' : '提交举报（数字签名）'}
          </button>
        </form>
      </div>
    </div>
  );
}
