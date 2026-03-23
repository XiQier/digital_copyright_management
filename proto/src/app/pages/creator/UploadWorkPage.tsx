import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { ArrowLeft, Upload, FileText, Music, ImageIcon, CheckCircle } from 'lucide-react';
import { PageHeader } from '../../components/ui/PageHeader';

export function UploadWorkPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: '',
    type: 'IMAGE',
    description: '',
    price: '',
  });
  const [file, setFile] = useState<{ name: string; hash: string } | null>(null);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  const handleUploadFile = () => {
    const mockFile = {
      name: `artwork_${Date.now()}.${form.type === 'IMAGE' ? 'png' : form.type === 'AUDIO' ? 'mp3' : 'pdf'}`,
      hash: `0xFileHash_${Math.random().toString(36).slice(2, 14)}`,
    };
    setFile(mockFile);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.title || !form.price || !file) return;
    setSaving(true);
    await new Promise(r => setTimeout(r, 1000));
    setSaved(true);
    setSaving(false);
  };

  if (saved) {
    return (
      <div>
        <PageHeader title="上传作品" />
        <div className="max-w-lg bg-white rounded-xl border border-slate-200 py-16 text-center">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <CheckCircle size={32} className="text-green-600" />
          </div>
          <h2 className="text-slate-800 mb-2">草稿已保存</h2>
          <p className="text-slate-500 text-sm mb-6">作品已保存为草稿，您可以在"我的作品"中提交审核。</p>
          <div className="flex justify-center gap-3">
            <button onClick={() => navigate('/creator/works')} className="px-5 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors">
              查看我的作品
            </button>
            <button onClick={() => setSaved(false)} className="px-5 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 transition-colors">
              继续上传
            </button>
          </div>
        </div>
      </div>
    );
  }

  const typeOptions = [
    { value: 'IMAGE', label: '图片', icon: <ImageIcon size={18} />, desc: 'PNG, JPG, WebP等' },
    { value: 'AUDIO', label: '音频', icon: <Music size={18} />, desc: 'MP3, WAV, FLAC等' },
    { value: 'TEXT', label: '文本', icon: <FileText size={18} />, desc: 'PDF, DOCX, TXT等' },
  ];

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/creator/works')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回我的作品
        </button>
      </div>

      <PageHeader title="上传作品" subtitle="填写作品信息，上传文件，保存草稿后提交审核" />

      <div className="max-w-2xl">
        <form onSubmit={handleSave} className="space-y-5">
          {/* Type selection */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-3">作品类型 <span className="text-red-500">*</span></label>
            <div className="grid grid-cols-3 gap-3">
              {typeOptions.map(t => (
                <button
                  key={t.value}
                  type="button"
                  onClick={() => setForm({ ...form, type: t.value })}
                  className={`flex flex-col items-center gap-2 p-4 rounded-xl border-2 transition-all ${form.type === t.value ? 'border-indigo-500 bg-indigo-50 text-indigo-700' : 'border-slate-200 text-slate-500 hover:border-indigo-300'}`}
                >
                  {t.icon}
                  <span className="text-sm" style={{ fontWeight: 500 }}>{t.label}</span>
                  <span className="text-xs opacity-70">{t.desc}</span>
                </button>
              ))}
            </div>
          </div>

          {/* Title & Price */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">作品标题 <span className="text-red-500">*</span></label>
                <input
                  value={form.title}
                  onChange={e => setForm({ ...form, title: e.target.value })}
                  placeholder="请输入作品标题"
                  className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                />
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">授权价格（元）<span className="text-red-500">*</span></label>
                <div className="relative">
                  <span className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm">¥</span>
                  <input
                    type="number"
                    value={form.price}
                    onChange={e => setForm({ ...form, price: e.target.value })}
                    placeholder="0.00"
                    min="0"
                    className="w-full pl-7 pr-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  />
                </div>
              </div>
            </div>
          </div>

          {/* Description */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-1.5">作品描述</label>
            <textarea
              value={form.description}
              onChange={e => setForm({ ...form, description: e.target.value })}
              rows={4}
              placeholder="请描述作品内容、创作背景、授权使用场景等..."
              className="w-full px-3 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
            />
          </div>

          {/* File upload */}
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <label className="text-sm text-slate-700 block mb-3">上传文件 <span className="text-red-500">*</span></label>
            {file ? (
              <div className="flex items-center gap-3 p-4 bg-green-50 border border-green-200 rounded-lg">
                <CheckCircle size={18} className="text-green-600 flex-shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm text-slate-700 truncate">{file.name}</p>
                  <code className="text-xs text-indigo-600">fileHash: {file.hash}</code>
                </div>
                <button type="button" onClick={() => setFile(null)} className="text-xs text-slate-400 hover:text-red-400">重新上传</button>
              </div>
            ) : (
              <button
                type="button"
                onClick={handleUploadFile}
                className="w-full flex flex-col items-center gap-3 p-8 border-2 border-dashed border-slate-200 rounded-xl hover:border-indigo-400 hover:bg-indigo-50 transition-all group"
              >
                <Upload size={28} className="text-slate-400 group-hover:text-indigo-500 transition-colors" />
                <div className="text-center">
                  <p className="text-sm text-slate-600" style={{ fontWeight: 500 }}>点击或拖拽上传</p>
                  <p className="text-xs text-slate-400 mt-1">系统将自动计算文件哈希（fileHash）</p>
                </div>
              </button>
            )}
          </div>

          <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 text-sm text-blue-700">
            <p style={{ fontWeight: 500 }}>下一步流程</p>
            <p className="text-xs text-blue-600 mt-1">保存草稿 → 提交审核（需数字签名）→ 审核通过 → 确权上链（需数字签名）→ 上架出售</p>
          </div>

          <button
            type="submit"
            disabled={saving || !form.title || !form.price || !file}
            className="flex items-center justify-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            style={{ fontWeight: 600 }}
          >
            {saving ? '保存中...' : '保存草稿'}
          </button>
        </form>
      </div>
    </div>
  );
}
