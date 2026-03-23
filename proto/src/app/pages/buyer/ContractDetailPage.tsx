import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router';
import { ArrowLeft, FileText, ExternalLink, CheckCircle, Copy, Pen, Link } from 'lucide-react';
import { contracts } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function ContractDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const contract = contracts.find(c => c.id === id);
  const [signing, setSigning] = useState(false);
  const [signed, setSigned] = useState(contract?.status === 'SIGNED');
  const [copied, setCopied] = useState<string | null>(null);
  const [onchaining, setOnchaining] = useState(false);
  const [onchained, setOnchained] = useState(!!contract?.txHash);

  if (!contract) return <div className="text-center py-20 text-slate-400">合同不存在</div>;

  const handleSign = async () => {
    setSigning(true);
    await new Promise(r => setTimeout(r, 1500));
    setSigned(true);
    setSigning(false);
  };

  const handleOnchain = async () => {
    setOnchaining(true);
    await new Promise(r => setTimeout(r, 2000));
    setOnchained(true);
    setOnchaining(false);
  };

  const handleCopy = (text: string, key: string) => {
    navigator.clipboard.writeText(text).catch(() => {});
    setCopied(key);
    setTimeout(() => setCopied(null), 2000);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/contracts')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回合同列表
        </button>
      </div>

      <PageHeader
        title={contract.contractNo}
        subtitle={contract.workTitle}
        actions={<StatusBadge status={signed ? 'SIGNED' : 'DRAFT'} size="md" />}
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          {/* Contract content preview */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <FileText size={16} className="text-indigo-500" />
              合同内容
            </h3>
            <div className="bg-slate-50 rounded-lg p-5 text-sm text-slate-600 leading-relaxed mb-4">
              <p style={{ fontWeight: 600 }} className="text-slate-800 mb-2">数字版权授权合同</p>
              <p>合同编号：{contract.contractNo}</p>
              <p>甲方（创作者）：用户 {contract.creatorId}</p>
              <p>乙方（购买方）：用户 {contract.buyerId}</p>
              <br />
              <p>{contract.content}</p>
              <br />
              <p>一、授权内容及范围：根据乙方购买的授权令牌，甲方授予乙方非独占性、不可转让的使用权。</p>
              <p>二、授权期限：自合同签署之日起，以授权令牌有效期为准。</p>
              <p>三、违约责任：任何一方违反本合同约定，应承担相应违约责任。</p>
            </div>

            {/* Hash info */}
            <div className="space-y-3">
              <div className="flex items-center gap-3">
                <span className="text-xs text-slate-500 w-20 flex-shrink-0">合同哈希</span>
                <div className="flex items-center gap-2 flex-1 min-w-0">
                  <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{contract.contractHash}</code>
                  <button onClick={() => handleCopy(contract.contractHash, 'hash')} className="text-slate-400 hover:text-indigo-600">
                    {copied === 'hash' ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Signing Status */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">签署状态</h3>
            <div className="grid grid-cols-2 gap-4 mb-5">
              <div className={`p-4 rounded-lg border ${contract.buyerSigned || signed ? 'border-green-200 bg-green-50' : 'border-orange-200 bg-orange-50'}`}>
                <p className="text-sm text-slate-600 mb-1">买方签署</p>
                {(contract.buyerSigned || signed) ? (
                  <span className="text-green-600 text-sm flex items-center gap-1">
                    <CheckCircle size={14} />已签署
                  </span>
                ) : (
                  <span className="text-orange-500 text-sm">待签署</span>
                )}
              </div>
              <div className={`p-4 rounded-lg border ${contract.creatorSigned ? 'border-green-200 bg-green-50' : 'border-orange-200 bg-orange-50'}`}>
                <p className="text-sm text-slate-600 mb-1">卖方签署</p>
                {contract.creatorSigned ? (
                  <span className="text-green-600 text-sm flex items-center gap-1">
                    <CheckCircle size={14} />已签署
                  </span>
                ) : (
                  <span className="text-orange-500 text-sm">待签署</span>
                )}
              </div>
            </div>

            {!signed ? (
              <button
                onClick={handleSign}
                disabled={signing}
                className="flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-colors disabled:opacity-60"
                style={{ fontWeight: 600 }}
              >
                <Pen size={14} />
                {signing ? '签署中...' : '数字签署合同'}
              </button>
            ) : (
              <div className="text-sm text-green-600 flex items-center gap-2">
                <CheckCircle size={16} />
                合同已完成签署（{contract.signedAt || '刚才'}）
              </div>
            )}
          </div>

          {/* On-chain evidence */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <Link size={16} className="text-indigo-500" />
              链上存证
            </h3>
            {onchained ? (
              <div className="space-y-3">
                <div className="flex items-center gap-3">
                  <span className="text-xs text-slate-500 w-20 flex-shrink-0">交易哈希</span>
                  <div className="flex items-center gap-2 flex-1 min-w-0">
                    <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{contract.txHash}</code>
                    <a href={`https://etherscan.io/tx/${contract.txHash}`} target="_blank" rel="noopener noreferrer" className="text-slate-400 hover:text-indigo-600">
                      <ExternalLink size={14} />
                    </a>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-xs text-slate-500 w-20 flex-shrink-0">存证哈希</span>
                  <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{contract.evidenceHash}</code>
                </div>
              </div>
            ) : (
              <div>
                <p className="text-sm text-slate-500 mb-4">合同签署后可发起链上存证，获得区块链不可篡改的证明。</p>
                <button
                  onClick={handleOnchain}
                  disabled={!signed || onchaining}
                  className="flex items-center gap-2 px-4 py-2 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                >
                  <Link size={14} />
                  {onchaining ? '上链中...' : '发起合同链上存证'}
                </button>
              </div>
            )}
          </div>
        </div>

        {/* Side info */}
        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">合同摘要</h3>
            <div className="space-y-3 text-sm">
              <div className="flex justify-between">
                <span className="text-slate-500">合同号</span>
                <span className="text-slate-700">{contract.contractNo}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">关联订单</span>
                <span className="text-slate-700">{contract.orderId}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">创建时间</span>
                <span className="text-slate-700">{contract.createdAt.split(' ')[0]}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">状态</span>
                <StatusBadge status={signed ? 'SIGNED' : 'DRAFT'} />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
