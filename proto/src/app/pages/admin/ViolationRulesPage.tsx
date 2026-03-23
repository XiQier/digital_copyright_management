import React, { useState } from 'react';
import { Plus, Edit2, Trash2, AlertTriangle, ToggleLeft, ToggleRight, X } from 'lucide-react';
import { violationRules } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';

export function ViolationRulesPage() {
  const [rules, setRules] = useState(violationRules);
  const [showModal, setShowModal] = useState(false);
  const [editItem, setEditItem] = useState<typeof violationRules[0] | null>(null);
  const [form, setForm] = useState({ code: '', name: '', description: '', enabled: true, punishmentStr: '' });

  const handleToggle = (id: string) => {
    setRules(prev => prev.map(r => r.id === id ? { ...r, enabled: !r.enabled } : r));
  };

  const openEdit = (item: typeof violationRules[0]) => {
    setEditItem(item);
    setForm({
      code: item.code,
      name: item.name,
      description: item.description,
      enabled: item.enabled,
      punishmentStr: JSON.stringify(item.punishmentJson, null, 2),
    });
    setShowModal(true);
  };

  const openNew = () => {
    setEditItem(null);
    setForm({ code: '', name: '', description: '', enabled: true, punishmentStr: '{\n  "actions": []\n}' });
    setShowModal(true);
  };

  const handleSave = () => {
    if (!form.code || !form.name) return;
    let punishmentJson = {};
    try { punishmentJson = JSON.parse(form.punishmentStr); } catch {}
    if (editItem) {
      setRules(prev => prev.map(r => r.id === editItem.id ? { ...r, ...form, punishmentJson } : r));
    } else {
      setRules(prev => [...prev, { id: `vr${Date.now()}`, ...form, punishmentJson, createdAt: '2026-02-21' }]);
    }
    setShowModal(false);
  };

  const punishmentTypeLabels: Record<string, string> = {
    DEDUCT_CREDIT: '扣除信用分',
    FREEZE_ACCOUNT: '冻结账号',
    TAKEDOWN: '强制下架',
    WARN: '发出警告',
  };

  return (
    <div>
      <PageHeader
        title="违规规则配置"
        subtitle={`共 ${rules.length} 条规则，${rules.filter(r => r.enabled).length} 条已启用`}
        actions={
          <button
            onClick={openNew}
            className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
            style={{ fontWeight: 500 }}
          >
            <Plus size={14} />
            新增规则
          </button>
        }
      />

      <div className="space-y-4">
        {rules.map(rule => (
          <div key={rule.id} className="bg-white rounded-xl border border-slate-200 p-5">
            <div className="flex items-start justify-between mb-3">
              <div className="flex items-start gap-3">
                <div className={`w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0 ${rule.enabled ? 'bg-orange-100' : 'bg-slate-100'}`}>
                  <AlertTriangle size={16} className={rule.enabled ? 'text-orange-500' : 'text-slate-400'} />
                </div>
                <div>
                  <div className="flex items-center gap-2 mb-0.5">
                    <h3 className="text-slate-800 text-sm" style={{ fontWeight: 600 }}>{rule.name}</h3>
                    <code className="text-xs text-slate-500 bg-slate-100 px-2 py-0.5 rounded">{rule.code}</code>
                  </div>
                  <p className="text-xs text-slate-500">{rule.description}</p>
                </div>
              </div>
              <div className="flex items-center gap-3">
                <button onClick={() => handleToggle(rule.id)}>
                  {rule.enabled ? <ToggleRight size={24} className="text-green-500" /> : <ToggleLeft size={24} className="text-slate-400" />}
                </button>
                <button onClick={() => openEdit(rule)} className="p-1.5 text-slate-400 hover:text-indigo-600 transition-colors">
                  <Edit2 size={14} />
                </button>
                <button onClick={() => setRules(p => p.filter(r => r.id !== rule.id))} className="p-1.5 text-slate-400 hover:text-red-400 transition-colors">
                  <Trash2 size={14} />
                </button>
              </div>
            </div>

            {/* Punishment config */}
            <div className="ml-11">
              <p className="text-xs text-slate-500 mb-2" style={{ fontWeight: 500 }}>处罚配置</p>
              <div className="flex flex-wrap gap-2">
                {rule.punishmentJson.actions.map((action: any, i: number) => (
                  <div key={i} className="bg-slate-50 border border-slate-200 rounded-lg px-3 py-1.5 text-xs text-slate-600">
                    <span style={{ fontWeight: 500 }}>{punishmentTypeLabels[action.type] || action.type}</span>
                    {action.amount && <span className="ml-1 text-red-500">-{action.amount}分</span>}
                    {action.days && <span className="ml-1 text-orange-500">{action.days}天</span>}
                    {action.immediate && <span className="ml-1 text-slate-400">(立即)</span>}
                  </div>
                ))}
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl p-6 max-w-lg w-full shadow-2xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between mb-5">
              <h3 className="text-slate-800">{editItem ? '编辑规则' : '新增规则'}</h3>
              <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-slate-600"><X size={18} /></button>
            </div>
            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="text-sm text-slate-700 block mb-1.5">规则编码 <span className="text-red-500">*</span></label>
                  <input value={form.code} onChange={e => setForm({ ...form, code: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" placeholder="RULE_XXX" />
                </div>
                <div>
                  <label className="text-sm text-slate-700 block mb-1.5">规则名称 <span className="text-red-500">*</span></label>
                  <input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
                </div>
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">描述</label>
                <input value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none" />
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">处罚配置 JSON</label>
                <textarea
                  value={form.punishmentStr}
                  onChange={e => setForm({ ...form, punishmentStr: e.target.value })}
                  rows={6}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg text-xs font-mono focus:ring-2 focus:ring-indigo-500 outline-none resize-none"
                />
              </div>
              <div className="flex items-center gap-2">
                <input type="checkbox" id="rule-enabled" checked={form.enabled} onChange={e => setForm({ ...form, enabled: e.target.checked })} className="rounded" />
                <label htmlFor="rule-enabled" className="text-sm text-slate-700">立即启用</label>
              </div>
            </div>
            <div className="flex gap-2 justify-end mt-5">
              <button onClick={() => setShowModal(false)} className="px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm">取消</button>
              <button onClick={handleSave} disabled={!form.code || !form.name} className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors disabled:opacity-50">保存</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
