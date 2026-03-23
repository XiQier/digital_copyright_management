import React from 'react';
import { useNavigate } from 'react-router';
import { Link, CheckCircle, ArrowRight } from 'lucide-react';
import { creatorWorks } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { WorkTypeBadge } from '../../components/ui/StatusBadge';

export function OnChainPage() {
  const navigate = useNavigate();
  const approvedWorks = creatorWorks.filter(w => w.auditStatus === 'APPROVED' || w.auditStatus === 'PENDING');

  return (
    <div>
      <PageHeader
        title="确权上链"
        subtitle="为已审核通过的作品发起区块链存证，建立永久版权证明"
      />

      {/* Info banner */}
      <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-5 mb-6 flex gap-4">
        <div className="w-10 h-10 bg-indigo-100 rounded-lg flex items-center justify-center flex-shrink-0">
          <Link size={20} className="text-indigo-600" />
        </div>
        <div>
          <h3 className="text-indigo-800 text-sm mb-1" style={{ fontWeight: 600 }}>什么是确权上链？</h3>
          <p className="text-sm text-indigo-600 leading-relaxed">
            确权上链是将作品的文件哈希（fileHash）记录到以太坊区块链上，生成不可篡改的版权证明。
            上链后，任何人都可以通过 txHash 在区块链浏览器上验证版权归属，有效防止侵权纠纷。
          </p>
        </div>
      </div>

      {/* Process */}
      <div className="grid grid-cols-4 gap-4 mb-8">
        {[
          { step: 1, title: '上传作品', desc: '创作者上传文件，系统计算 fileHash', done: true },
          { step: 2, title: '提交审核', desc: '管理员审核内容合规性', done: true },
          { step: 3, title: '审核通过', desc: '作品通过平台审核', done: true },
          { step: 4, title: '发起上链', desc: '数字签名后上传区块链', done: false },
        ].map(s => (
          <div key={s.step} className={`rounded-xl p-4 border ${s.done ? 'border-green-200 bg-green-50' : 'border-indigo-200 bg-indigo-50'}`}>
            <div className={`w-8 h-8 rounded-full flex items-center justify-center text-sm mb-2 ${s.done ? 'bg-green-500 text-white' : 'bg-indigo-600 text-white'}`} style={{ fontWeight: 700 }}>
              {s.done ? '✓' : s.step}
            </div>
            <p className="text-sm text-slate-700 mb-1" style={{ fontWeight: 500 }}>{s.title}</p>
            <p className="text-xs text-slate-500">{s.desc}</p>
          </div>
        ))}
      </div>

      {/* Works list */}
      <h3 className="text-slate-800 mb-4">可操作的作品</h3>
      <div className="space-y-3">
        {approvedWorks.map(work => (
          <div key={work.id} className="bg-white rounded-xl border border-slate-200 p-4 flex items-center gap-4">
            <img src={work.thumbnail} alt={work.title} className="w-14 h-14 object-cover rounded-lg flex-shrink-0" />
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <h4 className="text-slate-800 text-sm" style={{ fontWeight: 500 }}>{work.title}</h4>
                <WorkTypeBadge type={work.type} />
              </div>
              <p className="text-xs text-slate-400">{work.createdAt}</p>
            </div>
            <div className="flex items-center gap-3">
              {work.isOnChain ? (
                <div className="flex items-center gap-1.5 text-sm text-green-600">
                  <CheckCircle size={16} />
                  <span>已上链</span>
                </div>
              ) : (
                <button
                  onClick={() => navigate(`/creator/works/${work.id}/evidence`)}
                  className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
                  style={{ fontWeight: 500 }}
                >
                  <Link size={14} />
                  立即上链
                  <ArrowRight size={14} />
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
