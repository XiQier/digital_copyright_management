import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { Trash2, ShoppingCart, ArrowRight, Package } from 'lucide-react';
import { works } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { WorkTypeBadge } from '../../components/ui/StatusBadge';
import { useAuth } from '../../context/AuthContext';

interface CartItem {
  workId: string;
  qty: number;
}

export function CartPage() {
  const navigate = useNavigate();
  const { setCartCount } = useAuth();
  const [items, setItems] = useState<CartItem[]>([
    { workId: 'w001', qty: 1 },
    { workId: 'w004', qty: 1 },
  ]);
  const [ordering, setOrdering] = useState(false);

  const cartWorks = items.map(item => ({
    ...item,
    work: works.find(w => w.id === item.workId)!,
  })).filter(i => i.work);

  const total = cartWorks.reduce((sum, i) => sum + i.work.price * i.qty, 0);

  const removeItem = (workId: string) => {
    const newItems = items.filter(i => i.workId !== workId);
    setItems(newItems);
    setCartCount(newItems.length);
  };

  const handleCheckout = async () => {
    setOrdering(true);
    await new Promise(r => setTimeout(r, 800));
    setOrdering(false);
    navigate('/orders');
  };

  return (
    <div>
      <PageHeader title="购物车" subtitle={`共 ${items.length} 件作品`} />

      {items.length === 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 py-20 text-center">
          <ShoppingCart size={48} className="mx-auto mb-4 text-slate-300" />
          <p className="text-slate-500 mb-4">购物车为空</p>
          <button onClick={() => navigate('/works')} className="px-6 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors">
            去逛作品市场
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Items */}
          <div className="lg:col-span-2 space-y-3">
            {cartWorks.map(({ work, workId, qty }) => (
              <div key={workId} className="bg-white rounded-xl border border-slate-200 p-4 flex gap-4">
                <img src={work.thumbnail} alt={work.title} className="w-20 h-20 object-cover rounded-lg flex-shrink-0" />
                <div className="flex-1 min-w-0">
                  <div className="flex items-start justify-between">
                    <div>
                      <h4 className="text-slate-800 text-sm mb-1">{work.title}</h4>
                      <div className="flex items-center gap-2 mb-2">
                        <WorkTypeBadge type={work.type} />
                        <span className="text-xs text-slate-400">创作者：{work.author}</span>
                      </div>
                    </div>
                    <button onClick={() => removeItem(workId)} className="text-slate-300 hover:text-red-400 transition-colors flex-shrink-0">
                      <Trash2 size={16} />
                    </button>
                  </div>
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => setItems(prev => prev.map(i => i.workId === workId ? { ...i, qty: Math.max(1, i.qty - 1) } : i))}
                        className="w-7 h-7 rounded border border-slate-200 flex items-center justify-center text-slate-500 hover:border-indigo-400 transition-colors"
                      >-</button>
                      <span className="text-sm w-6 text-center">{qty}</span>
                      <button
                        onClick={() => setItems(prev => prev.map(i => i.workId === workId ? { ...i, qty: i.qty + 1 } : i))}
                        className="w-7 h-7 rounded border border-slate-200 flex items-center justify-center text-slate-500 hover:border-indigo-400 transition-colors"
                      >+</button>
                    </div>
                    <span className="text-indigo-600" style={{ fontWeight: 600 }}>¥{(work.price * qty).toFixed(2)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Summary */}
          <div className="lg:col-span-1">
            <div className="bg-white rounded-xl border border-slate-200 p-5 sticky top-6">
              <h3 className="text-slate-800 mb-4">订单汇总</h3>
              <div className="space-y-3 mb-4">
                {cartWorks.map(({ work, qty }) => (
                  <div key={work.id} className="flex justify-between text-sm">
                    <span className="text-slate-500 truncate mr-2">{work.title}</span>
                    <span className="text-slate-700 flex-shrink-0">¥{work.price * qty}</span>
                  </div>
                ))}
              </div>
              <div className="border-t border-slate-100 pt-3 mb-5">
                <div className="flex justify-between">
                  <span className="text-slate-600" style={{ fontWeight: 500 }}>合计</span>
                  <span className="text-indigo-600" style={{ fontSize: '1.1rem', fontWeight: 700 }}>¥{total.toFixed(2)}</span>
                </div>
              </div>
              <button
                onClick={handleCheckout}
                disabled={ordering}
                className="w-full flex items-center justify-center gap-2 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl transition-colors disabled:opacity-60"
                style={{ fontWeight: 600 }}
              >
                {ordering ? '创建订单中...' : <><span>去结算</span><ArrowRight size={16} /></>}
              </button>
              <p className="text-xs text-slate-400 text-center mt-3">结算后需签署授权条款，再完成支付</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
