import React from 'react';
import { useNavigate } from 'react-router';
import { Archive, ChevronRight, Download, Link, ExternalLink } from 'lucide-react';
import { evidencePacks } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function EvidencePacksPage() {
  const navigate = useNavigate();

  return (
    <div>
      <PageHeader title="证据包" subtitle="维权证据包列表，包含CA签名与TSA时间戳" />

      <div className="space-y-4">
        {evidencePacks.length === 0 && (
          <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
            <Archive size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无证据包</p>
          </div>
        )}
        {evidencePacks.map(ep => (
          <div
            key={ep.id}
            onClick={() => navigate(`/evidence-packs/${ep.id}`)}
            className="bg-white rounded-xl border border-slate-200 p-5 cursor-pointer hover:shadow-sm hover:border-indigo-200 transition-all"
          >
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-3">
                <span className="text-sm text-slate-700" style={{ fontWeight: 500 }}>证据包 #{ep.id}</span>
                <StatusBadge status={ep.status} />
              </div>
              <ChevronRight size={16} className="text-slate-400" />
            </div>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-3 text-sm">
              <div>
                <span className="text-xs text-slate-400 block mb-0.5">关联类型</span>
                <span className="text-slate-700">{ep.relatedType}</span>
              </div>
              <div>
                <span className="text-xs text-slate-400 block mb-0.5">CA签名</span>
                <span className={ep.caSignStatus === 'SIGNED' ? 'text-green-600' : 'text-orange-500'}>
                  {ep.caSignStatus === 'SIGNED' ? '✓ 已签名' : '待签名'}
                </span>
              </div>
              <div>
                <span className="text-xs text-slate-400 block mb-0.5">TSA时间戳</span>
                <span className={ep.tsaStatus === 'STAMPED' ? 'text-green-600' : 'text-orange-500'}>
                  {ep.tsaStatus === 'STAMPED' ? '✓ 已盖戳' : '待盖戳'}
                </span>
              </div>
              <div>
                <span className="text-xs text-slate-400 block mb-0.5">生成时间</span>
                <span className="text-slate-700">{ep.createdAt.split(' ')[0]}</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export function EvidencePackDetailPage() {
  const navigate = useNavigate();
  const ep = evidencePacks[0];

  if (!ep) return <div className="text-center py-20 text-slate-400">证据包不存在</div>;

  const [onchaining, setOnchaining] = React.useState(false);
  const [onchained, setOnchained] = React.useState(!!ep.txHash);

  const handleOnchain = async () => {
    setOnchaining(true);
    await new Promise(r => setTimeout(r, 2000));
    setOnchained(true);
    setOnchaining(false);
  };

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/evidence-packs')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          ← 返回证据包列表
        </button>
      </div>

      <PageHeader
        title={`证据包详情 — #${ep.id}`}
        actions={<StatusBadge status={ep.status} size="md" />}
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          {/* Basic info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">证据包信息</h3>
            <div className="space-y-3 text-sm">
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">状态</span>
                <StatusBadge status={ep.status} />
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">PDF 哈希</span>
                <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono">{ep.pdfHash}</code>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">CA 签名</span>
                <span className="text-green-600">✓ {ep.caSignStatus === 'SIGNED' ? '已签名' : '未签名'}</span>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">TSA 时间戳</span>
                <span className="text-green-600">✓ {ep.tsaStatus === 'STAMPED' ? '已盖戳' : '未盖戳'}</span>
              </div>
              {ep.tsaTime && (
                <div className="flex gap-4">
                  <span className="text-slate-500 w-24 flex-shrink-0">时间戳时间</span>
                  <span className="text-slate-700">{ep.tsaTime}</span>
                </div>
              )}
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">生成时间</span>
                <span className="text-slate-700">{ep.createdAt}</span>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-24 flex-shrink-0">就绪时间</span>
                <span className="text-slate-700">{ep.readyAt}</span>
              </div>
            </div>
          </div>

          {/* On-chain info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <Link size={16} className="text-indigo-500" />
              链上存证
            </h3>
            {onchained ? (
              <div className="space-y-3">
                <div className="flex items-center gap-3">
                  <span className="text-xs text-slate-500 w-24 flex-shrink-0">交易哈希</span>
                  <div className="flex items-center gap-2 flex-1 min-w-0">
                    <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{ep.txHash}</code>
                    <a href={ep.explorerUrl!} target="_blank" rel="noopener noreferrer" className="text-slate-400 hover:text-indigo-600">
                      <ExternalLink size={14} />
                    </a>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-xs text-slate-500 w-24 flex-shrink-0">区块高度</span>
                  <span className="text-sm text-slate-700">{ep.blockNumber}</span>
                </div>
              </div>
            ) : (
              <div>
                <p className="text-sm text-slate-500 mb-4">证据包可选择性上链存证，获得区块链不可篡改证明。</p>
                <button
                  onClick={handleOnchain}
                  disabled={onchaining}
                  className="flex items-center gap-2 px-4 py-2 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors disabled:opacity-60"
                >
                  <Link size={14} />
                  {onchaining ? '上链中...' : '发起证据包上链（数字签名）'}
                </button>
              </div>
            )}
          </div>
        </div>

        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">操作</h3>
            <div className="space-y-2">
              <button className="w-full flex items-center gap-2 px-4 py-2.5 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors">
                <Download size={14} />
                下载 PDF 证据包
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
