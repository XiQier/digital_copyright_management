import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router';
import { ArrowLeft, Link, CheckCircle, Copy, ExternalLink, Shield } from 'lucide-react';
import { creatorWorks } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';

export function EvidencePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const work = creatorWorks.find(w => w.id === id) || creatorWorks[0];

  const [onchaining, setOnchaining] = useState(false);
  const [isOnChain, setIsOnChain] = useState(work.isOnChain);
  const [txHash, setTxHash] = useState(work.isOnChain ? '0x1234567890abcdef1234567890abcdef12345678' : '');
  const [blockNumber, setBlockNumber] = useState(work.isOnChain ? 19234567 : null);
  const [evidenceHash, setEvidenceHash] = useState(work.isOnChain ? '0xe9f8a7b6c5d4e3f2a1b0' : '');
  const [copied, setCopied] = useState<string | null>(null);

  const fileHash = '0xabc123def456789012345678901234567890abcdef12345678901234567890';

  const handleOnchain = async () => {
    setOnchaining(true);
    await new Promise(r => setTimeout(r, 2500));
    const newTx = '0x' + Array.from({ length: 64 }, () => Math.floor(Math.random() * 16).toString(16)).join('');
    const newEvHash = '0x' + Array.from({ length: 40 }, () => Math.floor(Math.random() * 16).toString(16)).join('');
    setTxHash(newTx);
    setEvidenceHash(newEvHash);
    setBlockNumber(19300000 + Math.floor(Math.random() * 10000));
    setIsOnChain(true);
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
        <button onClick={() => navigate(`/creator/works/${id}`)} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回作品管理
        </button>
      </div>

      <PageHeader
        title="确权/存证信息"
        subtitle={work.title}
        actions={
          isOnChain ? (
            <span className="text-sm text-green-600 flex items-center gap-1 bg-green-50 px-3 py-1.5 rounded-full border border-green-200">
              <CheckCircle size={14} />
              已上链确权
            </span>
          ) : null
        }
      />

      <div className="max-w-2xl space-y-5">
        {/* File Hash */}
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-4 flex items-center gap-2">
            <Shield size={16} className="text-indigo-500" />
            文件哈希 (fileHash)
          </h3>
          <div className="bg-indigo-50 rounded-lg p-4 flex items-center gap-3">
            <code className="text-sm text-indigo-800 font-mono flex-1 break-all">{fileHash}</code>
            <button onClick={() => handleCopy(fileHash, 'fileHash')} className="text-slate-400 hover:text-indigo-600 flex-shrink-0">
              {copied === 'fileHash' ? <CheckCircle size={16} className="text-green-500" /> : <Copy size={16} />}
            </button>
          </div>
          <p className="text-xs text-slate-400 mt-2">由上传文件自动计算的 SHA-256 哈希值，是确权的核心标识</p>
        </div>

        {/* On-chain info */}
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-4 flex items-center gap-2">
            <Link size={16} className="text-indigo-500" />
            区块链存证信息
          </h3>

          {isOnChain ? (
            <div className="space-y-4">
              <div className="bg-green-50 border border-green-200 rounded-lg p-3 flex items-center gap-2 text-sm text-green-700">
                <CheckCircle size={16} />
                确权上链成功！以下是您的存证凭证。
              </div>

              <div className="space-y-3">
                <div>
                  <label className="text-xs text-slate-500 block mb-1.5">存证哈希 (evidenceHash)</label>
                  <div className="bg-slate-50 rounded-lg px-3 py-2.5 flex items-center gap-3">
                    <code className="text-sm text-indigo-700 font-mono flex-1 break-all">{evidenceHash}</code>
                    <button onClick={() => handleCopy(evidenceHash, 'evidenceHash')} className="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                      {copied === 'evidenceHash' ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                    </button>
                  </div>
                </div>

                <div>
                  <label className="text-xs text-slate-500 block mb-1.5">交易哈希 (txHash)</label>
                  <div className="bg-slate-50 rounded-lg px-3 py-2.5 flex items-center gap-3">
                    <code className="text-sm text-indigo-700 font-mono flex-1 break-all text-xs">{txHash}</code>
                    <div className="flex items-center gap-2 flex-shrink-0">
                      <button onClick={() => handleCopy(txHash, 'txHash')} className="text-slate-400 hover:text-indigo-600">
                        {copied === 'txHash' ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                      </button>
                      <a href={`https://etherscan.io/tx/${txHash}`} target="_blank" rel="noopener noreferrer" className="text-slate-400 hover:text-indigo-600">
                        <ExternalLink size={14} />
                      </a>
                    </div>
                  </div>
                </div>

                {blockNumber && (
                  <div>
                    <label className="text-xs text-slate-500 block mb-1.5">区块高度 (blockNumber)</label>
                    <div className="bg-slate-50 rounded-lg px-3 py-2.5">
                      <span className="text-sm text-slate-700">{blockNumber}</span>
                    </div>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div>
              <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 mb-5 text-sm text-amber-700">
                <p style={{ fontWeight: 600 }}>尚未上链确权</p>
                <p className="text-xs mt-1">上链后，您的作品文件哈希将被永久记录在以太坊区块链上，作为版权归属的不可篡改证明。</p>
              </div>

              <div className="bg-blue-50 border border-blue-200 rounded-lg p-3 mb-5 text-sm text-blue-700">
                <p className="text-xs">发起上链需要使用您的数字证书进行签名（X-Cert-Fp / X-Signature），确保操作的合法性与可追溯性。</p>
              </div>

              <button
                onClick={handleOnchain}
                disabled={onchaining}
                className="flex items-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl transition-colors disabled:opacity-60"
                style={{ fontWeight: 600 }}
              >
                <Link size={16} />
                {onchaining ? (
                  <span className="flex items-center gap-2">
                    <span className="animate-pulse">上链中...</span>
                    <span className="text-xs opacity-70">（签名→广播→确认）</span>
                  </span>
                ) : '发起确权上链（数字签名）'}
              </button>
            </div>
          )}
        </div>

        {/* Verify */}
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-3 text-sm">存证验证</h3>
          <p className="text-xs text-slate-500 mb-3">输入 evidenceHash 或 txHash，可在平台或区块链浏览器上验证存证真实性。</p>
          <div className="flex gap-2">
            <input
              placeholder="输入 evidenceHash / txHash 进行验证..."
              className="flex-1 px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
            <button className="px-4 py-2 bg-slate-800 text-white rounded-lg text-sm hover:bg-slate-900 transition-colors">
              验证
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
