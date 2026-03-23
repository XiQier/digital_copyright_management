import React, { useState } from 'react';
import { Shield, Key, RefreshCw, Download, Trash2, AlertTriangle, CheckCircle, Lock, Clock } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function SecurityPage() {
  const { user } = useAuth();
  const [hasKey, setHasKey] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [generated, setGenerated] = useState(false);
  const [publicKey, setPublicKey] = useState('');

  if (!user) return null;

  const handleGenKey = async () => {
    setGenerating(true);
    await new Promise(r => setTimeout(r, 1500));
    const mockPubKey = `-----BEGIN PUBLIC KEY-----
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2a8V3pQlbthpA9eYm3kS
bXlz8V3pQlbthpA9eYm3kSbXlz8V3pQlbthpA9eYm3kSbXlz+AQIDAQAB
-----END PUBLIC KEY-----`;
    setPublicKey(mockPubKey);
    setHasKey(true);
    setGenerated(true);
    setGenerating(false);
  };

  const handleClearKey = () => {
    if (confirm('确定要清除本地私钥吗？此操作不可恢复，清除后需要重新生成密钥对。')) {
      setHasKey(false);
      setPublicKey('');
      setGenerated(false);
    }
  };

  return (
    <div>
      <PageHeader title="安全中心" subtitle="管理您的数字证书与密钥安全" />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Certificate Status */}
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-5 flex items-center gap-2">
            <Shield size={20} className="text-indigo-500" />
            数字证书状态
          </h3>

          <div className="space-y-4">
            <div className="flex items-center justify-between py-3 border-b border-slate-100">
              <span className="text-sm text-slate-600">证书状态</span>
              <StatusBadge status={user.certStatus} size="md" />
            </div>
            <div className="flex items-center justify-between py-3 border-b border-slate-100">
              <span className="text-sm text-slate-600">证书指纹 (certFp)</span>
              <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded">{user.certFp}</code>
            </div>
            <div className="flex items-center justify-between py-3 border-b border-slate-100">
              <span className="text-sm text-slate-600">有效期至</span>
              <div className="flex items-center gap-1.5 text-sm text-slate-700">
                <Clock size={14} className="text-slate-400" />
                {user.certExpiry}
              </div>
            </div>
            <div className="flex items-center justify-between py-3">
              <span className="text-sm text-slate-600">签发机构</span>
              <span className="text-sm text-slate-700">数字版权平台 CA</span>
            </div>
          </div>

          {user.certStatus === 'PENDING' && (
            <div className="mt-4 bg-amber-50 border border-amber-200 rounded-lg p-3 flex items-start gap-2 text-sm text-amber-700">
              <AlertTriangle size={16} className="flex-shrink-0 mt-0.5" />
              证书正在审核中，请等待管理员审核通过后，证书将自动签发。
            </div>
          )}
          {user.certStatus === 'REVOKED' && (
            <div className="mt-4 bg-red-50 border border-red-200 rounded-lg p-3 flex items-start gap-2 text-sm text-red-700">
              <AlertTriangle size={16} className="flex-shrink-0 mt-0.5" />
              您的证书已被吊销，无法进行关键签名操作，请联系平台客服。
            </div>
          )}
          {user.certStatus === 'ISSUED' && (
            <div className="mt-4 bg-green-50 border border-green-200 rounded-lg p-3 flex items-start gap-2 text-sm text-green-700">
              <CheckCircle size={16} className="flex-shrink-0 mt-0.5" />
              证书状态正常，可以进行所有关键操作。
            </div>
          )}
        </div>

        {/* Key Management */}
        <div className="bg-white rounded-xl border border-slate-200 p-6">
          <h3 className="text-slate-800 mb-5 flex items-center gap-2">
            <Key size={20} className="text-indigo-500" />
            本地密钥管理
          </h3>

          <div className="mb-5">
            <div className="flex items-center justify-between py-3 border-b border-slate-100">
              <span className="text-sm text-slate-600">私钥状态</span>
              <span className={`text-sm ${hasKey ? 'text-green-600' : 'text-orange-500'}`} style={{ fontWeight: 500 }}>
                {hasKey ? '✓ 已在本地存储' : '✗ 尚未生成'}
              </span>
            </div>
            <div className="flex items-center justify-between py-3 border-b border-slate-100">
              <span className="text-sm text-slate-600">存储位置</span>
              <span className="text-sm text-slate-700">浏览器 IndexedDB</span>
            </div>
          </div>

          {!hasKey ? (
            <div>
              <div className="bg-blue-50 border border-blue-200 rounded-lg p-3 mb-4 text-sm text-blue-700">
                <p style={{ fontWeight: 500 }}>重要说明</p>
                <p className="mt-1 text-xs text-blue-600">生成密钥对后，私钥将存储在您的浏览器中（IndexedDB），平台不会保存您的私钥。请勿在公共设备上使用关键签名功能。</p>
              </div>
              <button
                onClick={handleGenKey}
                disabled={generating}
                className="w-full flex items-center justify-center gap-2 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg transition-colors disabled:opacity-60"
                style={{ fontWeight: 600 }}
              >
                {generating ? (
                  <><RefreshCw size={16} className="animate-spin" />生成中...</>
                ) : (
                  <><Key size={16} />生成密钥对</>
                )}
              </button>
            </div>
          ) : (
            <div>
              {generated && (
                <div className="bg-green-50 border border-green-200 rounded-lg p-3 mb-4 flex items-start gap-2 text-sm text-green-700">
                  <CheckCircle size={16} className="flex-shrink-0 mt-0.5" />
                  密钥对生成成功！私钥已安全存储在本地浏览器中。
                </div>
              )}
              <div className="mb-4">
                <label className="text-xs text-slate-500 block mb-2">公钥（可导出/分享）</label>
                <textarea
                  readOnly
                  value={publicKey}
                  className="w-full h-24 px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-xs font-mono text-slate-600 resize-none focus:outline-none"
                />
              </div>
              <div className="flex gap-2">
                <button className="flex-1 flex items-center justify-center gap-1.5 py-2 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors">
                  <Download size={14} />
                  导出公钥
                </button>
                <button
                  onClick={handleClearKey}
                  className="flex items-center gap-1.5 px-3 py-2 border border-red-200 text-red-500 rounded-lg text-sm hover:bg-red-50 transition-colors"
                >
                  <Trash2 size={14} />
                  清除私钥
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Signing History */}
        <div className="bg-white rounded-xl border border-slate-200 p-6 lg:col-span-2">
          <h3 className="text-slate-800 mb-4 flex items-center gap-2">
            <Lock size={18} className="text-indigo-500" />
            近期签名记录
          </h3>
          <div className="space-y-3">
            {[
              { action: '签署授权条款', target: '订单 ORD-2026-0001', time: '2026-01-15 14:30:22', status: 'SUCCESS' },
              { action: '签署合同', target: '合同 CON-2026-0001', time: '2026-01-15 15:00:10', status: 'SUCCESS' },
            ].map((log, i) => (
              <div key={i} className="flex items-center justify-between py-3 border-b border-slate-100 last:border-0">
                <div>
                  <p className="text-sm text-slate-700">{log.action}</p>
                  <p className="text-xs text-slate-400">{log.target}</p>
                </div>
                <div className="text-right">
                  <p className="text-xs text-slate-400">{log.time}</p>
                  <span className="text-xs text-green-600" style={{ fontWeight: 500 }}>✓ 验签成功</span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
