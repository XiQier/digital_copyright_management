import React, { useState } from 'react';
import { Plus, Edit2, Trash2, Settings, Search, ToggleLeft, ToggleRight, X, CheckCircle } from 'lucide-react';
import { sensitiveWords } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

const levelColors: Record<string, string> = {
  HIGH: 'bg-red-100 text-red-700',
  MEDIUM: 'bg-orange-100 text-orange-700',
  LOW: 'bg-yellow-100 text-yellow-700',
};

export function SensitiveWordsPage() {
  const [words, setWords] = useState(sensitiveWords);
  const [search, setSearch] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editItem, setEditItem] = useState<typeof sensitiveWords[0] | null>(null);
  const [form, setForm] = useState({ word: '', category: '', level: 'MEDIUM', enabled: true });
  const [saved, setSaved] = useState(false);

  const filtered = words.filter(w =>
    !search || w.word.includes(search) || w.category.includes(search)
  );

  const handleToggle = (id: string) => {
    setWords(prev => prev.map(w => w.id === id ? { ...w, enabled: !w.enabled } : w));
  };

  const handleDelete = (id: string) => {
    setWords(prev => prev.filter(w => w.id !== id));
  };

  const handleSave = async () => {
    if (!form.word || !form.category) return;
    await new Promise(r => setTimeout(r, 500));
    if (editItem) {
      setWords(prev => prev.map(w => w.id === editItem.id ? { ...w, ...form } : w));
    } else {
      setWords(prev => [...prev, { id: `sw${Date.now()}`, ...form, createdAt: '2026-02-21' }]);
    }
    setShowModal(false);
    setEditItem(null);
    setForm({ word: '', category: '', level: 'MEDIUM', enabled: true });
    setSaved(true);
    setTimeout(() => setSaved(false), 2000);
  };

  const openEdit = (item: typeof sensitiveWords[0]) => {
    setEditItem(item);
    setForm({ word: item.word, category: item.category, level: item.level, enabled: item.enabled });
    setShowModal(true);
  };

  return (
    <div>
      <PageHeader
        title="敏感词库管理"
        subtitle={`共 ${words.length} 条词条，${words.filter(w => w.enabled).length} 条已启用`}
        actions={
          <div className="flex items-center gap-3">
            {saved && <span className="text-sm text-green-600 flex items-center gap-1"><CheckCircle size={14} />已保存</span>}
            <button
              onClick={() => { setEditItem(null); setForm({ word: '', category: '', level: 'MEDIUM', enabled: true }); setShowModal(true); }}
              className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
              style={{ fontWeight: 500 }}
            >
              <Plus size={14} />
              新增词条
            </button>
          </div>
        }
      />

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4 mb-6">
        {[
          { label: 'HIGH 高危', value: words.filter(w => w.level === 'HIGH').length, color: 'text-red-600', bg: 'bg-red-50' },
          { label: 'MEDIUM 中危', value: words.filter(w => w.level === 'MEDIUM').length, color: 'text-orange-600', bg: 'bg-orange-50' },
          { label: 'LOW 低危', value: words.filter(w => w.level === 'LOW').length, color: 'text-yellow-600', bg: 'bg-yellow-50' },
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
          <input
            value={search}
            onChange={e => setSearch(e.target.value)}
            placeholder="搜索词条/分类..."
            className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
          />
        </div>
      </div>

      {/* Table */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <table className="w-full">
          <thead>
            <tr className="border-b border-slate-100 bg-slate-50">
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">词条</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">分类</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">危险等级</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">状态</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">创建时间</th>
              <th className="px-5 py-3 text-left text-xs text-slate-500 uppercase tracking-wider">操作</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(word => (
              <tr key={word.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                <td className="px-5 py-4">
                  <span className="text-sm text-slate-800" style={{ fontWeight: 500 }}>{word.word}</span>
                </td>
                <td className="px-5 py-4 text-sm text-slate-500">{word.category}</td>
                <td className="px-5 py-4">
                  <span className={`text-xs px-2.5 py-0.5 rounded-full ${levelColors[word.level]}`} style={{ fontWeight: 500 }}>
                    {word.level}
                  </span>
                </td>
                <td className="px-5 py-4">
                  <button onClick={() => handleToggle(word.id)} className="text-slate-400 hover:text-indigo-600 transition-colors">
                    {word.enabled ? <ToggleRight size={24} className="text-green-500" /> : <ToggleLeft size={24} />}
                  </button>
                </td>
                <td className="px-5 py-4 text-sm text-slate-500">{word.createdAt}</td>
                <td className="px-5 py-4">
                  <div className="flex items-center gap-2">
                    <button onClick={() => openEdit(word)} className="p-1.5 text-slate-400 hover:text-indigo-600 transition-colors">
                      <Edit2 size={14} />
                    </button>
                    <button onClick={() => handleDelete(word.id)} className="p-1.5 text-slate-400 hover:text-red-400 transition-colors">
                      <Trash2 size={14} />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl">
            <div className="flex items-center justify-between mb-5">
              <h3 className="text-slate-800">{editItem ? '编辑词条' : '新增词条'}</h3>
              <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-slate-600"><X size={18} /></button>
            </div>
            <div className="space-y-4">
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">词条 <span className="text-red-500">*</span></label>
                <input value={form.word} onChange={e => setForm({ ...form, word: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">分类 <span className="text-red-500">*</span></label>
                <input value={form.category} onChange={e => setForm({ ...form, category: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">危险等级</label>
                <select value={form.level} onChange={e => setForm({ ...form, level: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none">
                  <option value="HIGH">HIGH - 高危</option>
                  <option value="MEDIUM">MEDIUM - 中危</option>
                  <option value="LOW">LOW - 低危</option>
                </select>
              </div>
              <div className="flex items-center gap-2">
                <input type="checkbox" id="enabled" checked={form.enabled} onChange={e => setForm({ ...form, enabled: e.target.checked })} className="rounded" />
                <label htmlFor="enabled" className="text-sm text-slate-700">立即启用</label>
              </div>
            </div>
            <div className="flex gap-2 justify-end mt-5">
              <button onClick={() => setShowModal(false)} className="px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm">取消</button>
              <button onClick={handleSave} disabled={!form.word || !form.category} className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors disabled:opacity-50">保存</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
