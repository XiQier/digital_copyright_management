import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router';
import {
  ArrowLeft, FileText, CreditCard, CheckCircle, Key, AlertTriangle, Lock, Pen
} from 'lucide-react';
import { orders } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function OrderDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const order = orders.find(o => o.id === id);

  const [termsSigned, setTermsSigned] = useState(order?.termsSigned || false);
  const [paid, setPaid] = useState(order?.status === 'PAID');
  const [signing, setSigning] = useState(false);
  const [paying, setPaying] = useState(false);
  const [signStep, setSignStep] = useState(false);

  if (!order) {
    return <div className="text-center py-20 text-slate-400">订单不存在</div>;
  }

  const handleSignTerms = async () => {
    setSigning(true);
    setSignStep(true);
    await new Promise(r => setTimeout(r, 1500));
    setTermsSigned(true);
    setSigning(false);
  };

  const handlePay = async () => {
    if (!termsSigned) return;
    setPaying(true);
    await new Promise(r => setTimeout(r, 1500));
    setPaid(true);
    setPaying(false);
  };

  const currentStatus = paid ? 'PAID' : order.status;

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/orders')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回订单列表
        </button>
      </div>

      <PageHeader
        title={`订单详情 — ${order.orderNo}`}
        actions={<StatusBadge status={currentStatus} size="md" />}
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          {/* Order info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2"><FileText size={16} className="text-indigo-500" />订单信息</h3>
            <div className="grid grid-cols-2 gap-4 text-sm">
              <div>
                <span className="text-slate-500 block mb-1">订单号</span>
                <span className="text-slate-800" style={{ fontWeight: 500 }}>{order.orderNo}</span>
              </div>
              <div>
                <span className="text-slate-500 block mb-1">作品名称</span>
                <span className="text-slate-800">{order.workTitle}</span>
              </div>
              <div>
                <span className="text-slate-500 block mb-1">下单时间</span>
                <span className="text-slate-800">{order.createdAt}</span>
              </div>
              <div>
                <span className="text-slate-500 block mb-1">支付金额</span>
                <span className="text-indigo-600" style={{ fontWeight: 700 }}>¥{order.amount}</span>
              </div>
            </div>
          </div>

          {/* License Terms */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <Lock size={16} className="text-indigo-500" />
              授权条款
              <span className="text-xs text-slate-400 ml-2">版本 {order.licenseTerms.version}</span>
            </h3>
            <div className="bg-slate-50 rounded-lg p-4 mb-4">
              <p className="text-sm text-slate-600 leading-relaxed">{order.licenseTerms.text}</p>
              <p className="text-xs text-slate-400 mt-2">范围：{order.licenseTerms.scope === 'SELF' ? '仅限个人使用' : '商业使用'}</p>
            </div>

            {!termsSigned ? (
              <div>
                {signStep && signing && (
                  <div className="bg-indigo-50 border border-indigo-200 rounded-lg p-3 mb-3 text-sm text-indigo-700">
                    <p className="flex items-center gap-2">
                      <Lock size={14} />
                      正在使用您的私钥进行签名... 请稍候
                    </p>
                    <p className="text-xs text-indigo-500 mt-1">
                      canonicalize body → hash → signature → 注入 X-Cert-Fp, X-Sign-Payload-Hash, X-Signature
                    </p>
                  </div>
                )}
                <button
                  onClick={handleSignTerms}
                  disabled={signing}
                  className="flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-colors disabled:opacity-60"
                  style={{ fontWeight: 600 }}
                >
                  <Pen size={14} />
                  {signing ? '签署中...' : '数字签署授权条款'}
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-2 text-sm text-green-600">
                <CheckCircle size={16} />
                条款已签署（{order.createdAt}）
              </div>
            )}
          </div>

          {/* Payment */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <CreditCard size={16} className="text-indigo-500" />
              支付
            </h3>

            {!termsSigned && (
              <div className="bg-amber-50 border border-amber-200 rounded-lg p-3 mb-4 flex items-center gap-2 text-sm text-amber-700">
                <AlertTriangle size={14} />
                请先签署授权条款，才能进行支付
              </div>
            )}

            {!paid ? (
              <button
                onClick={handlePay}
                disabled={!termsSigned || paying}
                className="flex items-center gap-2 px-5 py-2.5 bg-green-600 hover:bg-green-700 text-white rounded-lg transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                style={{ fontWeight: 600 }}
              >
                <CreditCard size={14} />
                {paying ? '支付中...' : `模拟支付 ¥${order.amount}`}
              </button>
            ) : (
              <div className="flex items-center gap-2 text-sm text-green-600 mb-4">
                <CheckCircle size={16} />
                支付成功
              </div>
            )}
          </div>

          {/* Post-payment */}
          {paid && (
            <div className="bg-green-50 border border-green-200 rounded-xl p-6">
              <div className="flex items-center gap-2 text-green-700 mb-4">
                <CheckCircle size={20} />
                <span style={{ fontWeight: 600 }}>支付成功！授权已生效</span>
              </div>
              <div className="flex flex-wrap gap-3">
                <button
                  onClick={() => navigate('/licenses')}
                  className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
                >
                  <Key size={14} />
                  查看授权令牌
                </button>
                <button
                  onClick={() => navigate('/contracts')}
                  className="flex items-center gap-2 px-4 py-2 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors"
                >
                  <FileText size={14} />
                  查看合同
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Summary */}
        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3" style={{ fontSize: '0.9rem' }}>操作进度</h3>
            <div className="space-y-4">
              {[
                { label: '创建订单', done: true, time: order.createdAt },
                { label: '签署授权条款', done: termsSigned, time: termsSigned ? '已完成' : '待操作' },
                { label: '完成支付', done: paid, time: paid ? '已完成' : '待操作' },
                { label: '获取授权令牌', done: paid, time: paid ? '已获取' : '等待支付' },
              ].map((step, i) => (
                <div key={i} className="flex items-start gap-3">
                  <div className={`w-6 h-6 rounded-full flex items-center justify-center flex-shrink-0 text-xs ${step.done ? 'bg-green-500 text-white' : 'bg-slate-200 text-slate-400'}`}>
                    {step.done ? '✓' : i + 1}
                  </div>
                  <div>
                    <p className={`text-sm ${step.done ? 'text-slate-700' : 'text-slate-400'}`} style={{ fontWeight: step.done ? 500 : 400 }}>{step.label}</p>
                    <p className="text-xs text-slate-400">{step.time}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
