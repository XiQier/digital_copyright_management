import React from 'react';
import { useNavigate } from 'react-router';
import { FileText, ChevronRight, CheckCircle, Clock } from 'lucide-react';
import { contracts } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function ContractsPage() {
  const navigate = useNavigate();

  return (
    <div>
      <PageHeader title="我的合同" subtitle="数字版权授权合同管理" />

      <div className="space-y-4">
        {contracts.length === 0 && (
          <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
            <FileText size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无合同记录</p>
          </div>
        )}
        {contracts.map(con => (
          <div
            key={con.id}
            onClick={() => navigate(`/contracts/${con.id}`)}
            className="bg-white rounded-xl border border-slate-200 p-5 cursor-pointer hover:shadow-sm hover:border-indigo-200 transition-all"
          >
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-3">
                <span className="text-xs text-slate-400">合同号</span>
                <span className="text-sm text-slate-700" style={{ fontWeight: 500 }}>{con.contractNo}</span>
                <StatusBadge status={con.status} />
              </div>
              <ChevronRight size={16} className="text-slate-400" />
            </div>
            <p className="text-slate-800 text-sm mb-2">{con.workTitle}</p>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-3 text-xs text-slate-500">
              <div>
                <span className="block text-slate-400 mb-0.5">关联订单</span>
                {con.orderId}
              </div>
              <div>
                <span className="block text-slate-400 mb-0.5">买方签署</span>
                {con.buyerSigned ? <span className="text-green-600">✓ 已签署</span> : <span className="text-orange-500">待签署</span>}
              </div>
              <div>
                <span className="block text-slate-400 mb-0.5">卖方签署</span>
                {con.creatorSigned ? <span className="text-green-600">✓ 已签署</span> : <span className="text-orange-500">待签署</span>}
              </div>
              <div>
                <span className="block text-slate-400 mb-0.5">签署时间</span>
                {con.signedAt ? con.signedAt.split(' ')[0] : '待签署'}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
