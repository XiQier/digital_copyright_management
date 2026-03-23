import React, { useState } from 'react';
import { Bell, CheckCheck, Trash2, MessageSquare } from 'lucide-react';
import { PageHeader } from '../../components/ui/PageHeader';

const mockMessages = [
  { id: 'm001', title: '举报工单处理完成', content: '您提交的举报工单 RPT-2026-0001 已完成裁决，结果为：举报成立。详情请前往举报详情查看。', type: 'REPORT', read: false, createdAt: '2026-01-25 15:40:00' },
  { id: 'm002', title: '订单支付成功', content: '您的订单 ORD-2026-0001 支付成功，授权令牌已生成，可在"我的授权"中查看。', type: 'ORDER', read: false, createdAt: '2026-01-15 14:35:00' },
  { id: 'm003', title: '平台公告', content: '平台将于2026年3月1日进行系统维护升级，届时服务将暂停约2小时，请提前安排好操作计划。', type: 'ANNOUNCE', read: true, createdAt: '2026-02-10 09:00:00' },
  { id: 'm004', title: '数字证书即将到期', content: '您的数字证书将于2026年12月31日到期，请提前联系管理员续期，以免影响正常使用。', type: 'CERT', read: true, createdAt: '2026-01-01 10:00:00' },
];

const typeColors: Record<string, string> = {
  REPORT: 'bg-orange-100 text-orange-600',
  ORDER: 'bg-green-100 text-green-600',
  ANNOUNCE: 'bg-blue-100 text-blue-600',
  CERT: 'bg-purple-100 text-purple-600',
};

const typeLabels: Record<string, string> = {
  REPORT: '举报通知',
  ORDER: '订单消息',
  ANNOUNCE: '平台公告',
  CERT: '证书通知',
};

export function MessagesPage() {
  const [messages, setMessages] = useState(mockMessages);
  const [filter, setFilter] = useState('ALL');

  const unreadCount = messages.filter(m => !m.read).length;
  const filtered = messages.filter(m => filter === 'ALL' || (!m.read && filter === 'UNREAD') || m.type === filter);

  const markRead = (id: string) => {
    setMessages(prev => prev.map(m => m.id === id ? { ...m, read: true } : m));
  };

  const markAllRead = () => {
    setMessages(prev => prev.map(m => ({ ...m, read: true })));
  };

  const deleteMsg = (id: string) => {
    setMessages(prev => prev.filter(m => m.id !== id));
  };

  return (
    <div>
      <PageHeader
        title="我的消息"
        subtitle={`${unreadCount} 条未读消息`}
        actions={
          unreadCount > 0 ? (
            <button onClick={markAllRead} className="flex items-center gap-1.5 text-sm text-indigo-600 hover:text-indigo-800 px-3 py-2 border border-indigo-200 rounded-lg transition-colors">
              <CheckCheck size={14} />
              全部已读
            </button>
          ) : undefined
        }
      />

      {/* Filter tabs */}
      <div className="flex gap-2 mb-5 overflow-x-auto pb-1">
        {['ALL', 'UNREAD', 'ORDER', 'REPORT', 'CERT', 'ANNOUNCE'].map(f => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`px-4 py-2 rounded-lg text-sm whitespace-nowrap transition-colors ${filter === f ? 'bg-indigo-600 text-white' : 'bg-white text-slate-600 border border-slate-200 hover:border-indigo-300'}`}
          >
            {f === 'ALL' ? '全部' : f === 'UNREAD' ? `未读 (${unreadCount})` : typeLabels[f]}
          </button>
        ))}
      </div>

      {/* Messages list */}
      <div className="space-y-3">
        {filtered.length === 0 && (
          <div className="text-center py-16 text-slate-400 bg-white rounded-xl border border-slate-200">
            <MessageSquare size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无消息</p>
          </div>
        )}
        {filtered.map(msg => (
          <div
            key={msg.id}
            className={`bg-white rounded-xl border transition-all cursor-pointer hover:shadow-sm ${msg.read ? 'border-slate-200' : 'border-indigo-200 shadow-sm'}`}
            onClick={() => markRead(msg.id)}
          >
            <div className="p-5">
              <div className="flex items-start justify-between gap-4">
                <div className="flex items-start gap-3 flex-1">
                  {!msg.read && (
                    <div className="w-2 h-2 rounded-full bg-indigo-500 mt-1.5 flex-shrink-0"></div>
                  )}
                  {msg.read && <div className="w-2 flex-shrink-0"></div>}
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <span className={`text-xs px-2 py-0.5 rounded-full ${typeColors[msg.type]}`} style={{ fontWeight: 500 }}>
                        {typeLabels[msg.type]}
                      </span>
                      <span className="text-xs text-slate-400">{msg.createdAt}</span>
                    </div>
                    <h4 className={`text-sm mb-1 ${msg.read ? 'text-slate-700' : 'text-slate-900'}`} style={{ fontWeight: msg.read ? 400 : 600 }}>{msg.title}</h4>
                    <p className="text-xs text-slate-500 leading-relaxed">{msg.content}</p>
                  </div>
                </div>
                <button
                  onClick={e => { e.stopPropagation(); deleteMsg(msg.id); }}
                  className="text-slate-300 hover:text-red-400 transition-colors flex-shrink-0"
                >
                  <Trash2 size={14} />
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
