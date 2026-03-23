import React from 'react';
import { Key, Copy, Download, CheckCircle, ExternalLink } from 'lucide-react';
import { licenses } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { useState } from 'react';

export function LicensesPage() {
  const [copied, setCopied] = useState<string | null>(null);

  const handleCopy = (text: string, id: string) => {
    navigator.clipboard.writeText(text).catch(() => {});
    setCopied(id);
    setTimeout(() => setCopied(null), 2000);
  };

  return (
    <div>
      <PageHeader title="我的授权" subtitle="已购买的数字版权授权令牌" />

      {licenses.length === 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
          <Key size={40} className="mx-auto mb-3 opacity-40" />
          <p>暂无授权记录</p>
        </div>
      ) : (
        <div className="space-y-4">
          {licenses.map(lic => (
            <div key={lic.id} className="bg-white rounded-xl border border-slate-200 p-6">
              <div className="flex items-start justify-between mb-4">
                <div>
                  <h3 className="text-slate-800 mb-1">{lic.workTitle}</h3>
                  <div className="flex items-center gap-3 text-xs text-slate-400">
                    <span>订单：{lic.orderId}</span>
                    <span>·</span>
                    <span>范围：{lic.scope === 'SELF' ? '个人非商业' : '商业'}</span>
                  </div>
                </div>
                <StatusBadge status="LICENSE_ACTIVE" />
              </div>

              {/* Validity */}
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-5">
                <div className="bg-slate-50 rounded-lg p-3">
                  <p className="text-xs text-slate-500 mb-1">授权开始</p>
                  <p className="text-sm text-slate-700">{lic.validFrom}</p>
                </div>
                <div className="bg-slate-50 rounded-lg p-3">
                  <p className="text-xs text-slate-500 mb-1">授权到期</p>
                  <p className="text-sm text-slate-700">{lic.validTo}</p>
                </div>
                <div className="bg-slate-50 rounded-lg p-3">
                  <p className="text-xs text-slate-500 mb-1">获取时间</p>
                  <p className="text-sm text-slate-700">{lic.createdAt.split(' ')[0]}</p>
                </div>
                <div className="bg-slate-50 rounded-lg p-3">
                  <p className="text-xs text-slate-500 mb-1">令牌ID</p>
                  <p className="text-sm text-slate-700 font-mono truncate">{lic.id}</p>
                </div>
              </div>

              {/* Token Hash */}
              <div className="bg-indigo-50 border border-indigo-100 rounded-lg p-4">
                <p className="text-xs text-indigo-600 mb-2 flex items-center gap-1" style={{ fontWeight: 600 }}>
                  <Key size={12} />
                  授权令牌哈希 (tokenHash)
                </p>
                <div className="flex items-center gap-3">
                  <code className="text-sm text-indigo-800 font-mono flex-1 truncate">{lic.tokenHash}</code>
                  <button
                    onClick={() => handleCopy(lic.tokenHash, lic.id)}
                    className="flex items-center gap-1 text-indigo-600 hover:text-indigo-800 text-xs flex-shrink-0"
                  >
                    {copied === lic.id ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                    复制
                  </button>
                </div>
              </div>

              <div className="flex gap-3 mt-4">
                <button className="flex items-center gap-1.5 px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 hover:text-indigo-600 transition-colors">
                  <Download size={14} />
                  下载令牌文件
                </button>
                <button className="flex items-center gap-1.5 px-4 py-2 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 hover:text-indigo-600 transition-colors">
                  <ExternalLink size={14} />
                  查看对应合同
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
