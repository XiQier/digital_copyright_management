import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router';
import { ArrowLeft, CheckCircle, Pen, Link } from 'lucide-react';
import { creatorWorks } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge, WorkTypeBadge } from '../../components/ui/StatusBadge';

export function WorkManagePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const workData = creatorWorks.find(w => w.id === id) || creatorWorks[0];

  const [auditStatus, setAuditStatus] = useState(workData.auditStatus);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmitAudit = async () => {
    setSubmitting(true);
    await new Promise(r => setTimeout(r, 1500));
    setAuditStatus('PENDING');
    setSubmitting(false);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/creator/works')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回我的作品
        </button>
      </div>

      <PageHeader
        title="作品管理"
        subtitle={workData.title}
        actions={
          <div className="flex gap-2">
            <WorkTypeBadge type={workData.type} />
            <StatusBadge status={workData.status} />
          </div>
        }
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          {/* Work preview */}
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <img src={workData.thumbnail} alt={workData.title} className="w-full h-56 object-cover" />
            <div className="p-5">
              <h3 className="text-slate-800 mb-2">{workData.title}</h3>
              <div className="flex items-center gap-4 text-sm text-slate-500">
                <span>发布：{workData.createdAt}</span>
                <span>已售：{workData.sales} 次</span>
                <span>定价：¥{workData.price}</span>
              </div>
            </div>
          </div>

          {/* Audit section */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">审核信息</h3>
            <div className="flex items-center gap-3 mb-4">
              <span className="text-sm text-slate-500">当前审核状态：</span>
              <StatusBadge status={auditStatus} size="md" />
            </div>

            {auditStatus === 'APPROVED' && (
              <div className="bg-green-50 border border-green-200 rounded-lg p-4 flex items-center gap-2 text-sm text-green-700">
                <CheckCircle size={16} />
                审核已通过，作品可以上架销售并发起确权上链。
              </div>
            )}

            {auditStatus === 'PENDING' && (
              <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 text-sm text-amber-700">
                <p style={{ fontWeight: 600 }}>审核中</p>
                <p className="text-xs mt-1">管理员正在审核您的作品，通常在1-3个工作日内完成。</p>
              </div>
            )}

            {(auditStatus === 'REJECTED' || workData.status === 'DRAFT') && (
              <div>
                {auditStatus === 'REJECTED' && (
                  <div className="bg-red-50 border border-red-200 rounded-lg p-4 mb-4 text-sm text-red-700">
                    <p style={{ fontWeight: 600 }}>审核未通过</p>
                    <p className="text-xs mt-1">原因：作品内容需要调整，请修改后重新提交。</p>
                  </div>
                )}
                <div className="bg-blue-50 border border-blue-200 rounded-lg p-3 mb-4 text-sm text-blue-700">
                  <p className="text-xs">提交审核将使用您的数字证书签名（X-Cert-Fp / X-Signature），确保请求真实性。</p>
                </div>
                <button
                  onClick={handleSubmitAudit}
                  disabled={submitting}
                  className="flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-colors disabled:opacity-60"
                  style={{ fontWeight: 600 }}
                >
                  <Pen size={14} />
                  {submitting ? '提交中（签名中...）' : '提交审核（数字签名）'}
                </button>
              </div>
            )}
          </div>

          {/* Onchain section */}
          {auditStatus === 'APPROVED' && (
            <div className="bg-white rounded-xl border border-slate-200 p-6">
              <h3 className="text-slate-800 mb-4 flex items-center gap-2">
                <Link size={16} className="text-indigo-500" />
                确权上链
              </h3>
              {workData.isOnChain ? (
                <div className="flex items-center gap-2 text-sm text-green-600">
                  <CheckCircle size={16} />
                  已完成区块链确权
                </div>
              ) : (
                <div>
                  <p className="text-sm text-slate-500 mb-4">将作品的文件哈希上链存证，获得不可篡改的版权证明。</p>
                  <button
                    onClick={() => navigate(`/creator/works/${id}/evidence`)}
                    className="flex items-center gap-2 px-4 py-2 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors"
                  >
                    <Link size={14} />
                    前往确权上链
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Side info */}
        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">作品概览</h3>
            <div className="space-y-3 text-sm">
              <div className="flex justify-between">
                <span className="text-slate-500">类型</span>
                <WorkTypeBadge type={workData.type} />
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">定价</span>
                <span className="text-indigo-600" style={{ fontWeight: 600 }}>¥{workData.price}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">销售量</span>
                <span className="text-slate-700">{workData.sales} 次</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">总收入</span>
                <span className="text-green-600" style={{ fontWeight: 600 }}>¥{workData.income.toLocaleString()}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">上链状态</span>
                <StatusBadge status={workData.isOnChain ? 'ON_CHAIN' : 'OFF_CHAIN'} />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
