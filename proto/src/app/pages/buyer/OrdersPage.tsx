import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { Package, ChevronRight } from 'lucide-react';
import { orders } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function OrdersPage() {
  const navigate = useNavigate();
  const [statusFilter, setStatusFilter] = useState('ALL');

  const filtered = orders.filter(o => statusFilter === 'ALL' || o.status === statusFilter);

  return (
    <div>
      <PageHeader title="我的订单" subtitle={`共 ${orders.length} 笔订单`} />

      {/* Status filter */}
      <div className="flex gap-2 mb-5">
        {['ALL', 'CREATED', 'PAID', 'CANCELLED'].map(s => (
          <button
            key={s}
            onClick={() => setStatusFilter(s)}
            className={`px-4 py-2 rounded-lg text-sm transition-colors ${statusFilter === s ? 'bg-indigo-600 text-white' : 'bg-white text-slate-600 border border-slate-200 hover:border-indigo-300'}`}
          >
            {s === 'ALL' ? '全部' : s === 'CREATED' ? '待支付' : s === 'PAID' ? '已支付' : '已取消'}
          </button>
        ))}
      </div>

      {/* Orders list */}
      <div className="space-y-4">
        {filtered.length === 0 && (
          <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
            <Package size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无相关订单</p>
          </div>
        )}
        {filtered.map(order => (
          <div
            key={order.id}
            onClick={() => navigate(`/orders/${order.id}`)}
            className="bg-white rounded-xl border border-slate-200 p-5 cursor-pointer hover:shadow-sm hover:border-indigo-200 transition-all"
          >
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-3">
                <span className="text-xs text-slate-400">订单号</span>
                <span className="text-sm text-slate-700" style={{ fontWeight: 500 }}>{order.orderNo}</span>
              </div>
              <div className="flex items-center gap-3">
                <StatusBadge status={order.status} />
                <ChevronRight size={16} className="text-slate-400" />
              </div>
            </div>
            <div className="flex items-center gap-4">
              <div className="flex-1">
                <p className="text-slate-800 text-sm mb-1">{order.workTitle}</p>
                <p className="text-xs text-slate-400">下单时间：{order.createdAt}</p>
              </div>
              <div className="text-right">
                <p className="text-indigo-600" style={{ fontWeight: 700, fontSize: '1.1rem' }}>¥{order.amount}</p>
                {order.status === 'CREATED' && !order.termsSigned && (
                  <p className="text-xs text-orange-500 mt-1">待签署条款</p>
                )}
                {order.status === 'CREATED' && order.termsSigned && (
                  <p className="text-xs text-blue-500 mt-1">待支付</p>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
