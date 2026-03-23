import React from 'react';

interface StatusConfig {
  label: string;
  className: string;
}

const statusMap: Record<string, StatusConfig> = {
  // Work status
  ONLINE: { label: '已上架', className: 'bg-green-100 text-green-700' },
  OFFLINE: { label: '已下架', className: 'bg-slate-100 text-slate-500' },
  DRAFT: { label: '草稿', className: 'bg-yellow-100 text-yellow-700' },
  PENDING_AUDIT: { label: '待审核', className: 'bg-orange-100 text-orange-600' },
  // Audit status
  APPROVED: { label: '审核通过', className: 'bg-green-100 text-green-700' },
  PENDING: { label: '待处理', className: 'bg-yellow-100 text-yellow-700' },
  REJECTED: { label: '已拒绝', className: 'bg-red-100 text-red-600' },
  // Order status
  CREATED: { label: '待支付', className: 'bg-yellow-100 text-yellow-700' },
  PAID: { label: '已支付', className: 'bg-green-100 text-green-700' },
  CANCELLED: { label: '已取消', className: 'bg-slate-100 text-slate-500' },
  // User status
  ACTIVE: { label: '正常', className: 'bg-green-100 text-green-700' },
  FROZEN: { label: '已冻结', className: 'bg-red-100 text-red-600' },
  // Cert status
  ISSUED: { label: '已签发', className: 'bg-green-100 text-green-700' },
  REVOKED: { label: '已吊销', className: 'bg-red-100 text-red-600' },
  EXPIRED: { label: '已过期', className: 'bg-slate-100 text-slate-500' },
  // Contract status
  SIGNED: { label: '已签署', className: 'bg-green-100 text-green-700' },
  // Report/Appeal status
  DECIDED: { label: '已裁决', className: 'bg-blue-100 text-blue-700' },
  UPHELD: { label: '成立', className: 'bg-red-100 text-red-600' },
  DISMISSED: { label: '不成立', className: 'bg-slate-100 text-slate-500' },
  // Evidence pack status
  GENERATING: { label: '生成中', className: 'bg-orange-100 text-orange-600' },
  READY: { label: '已就绪', className: 'bg-green-100 text-green-700' },
  FAILED: { label: '生成失败', className: 'bg-red-100 text-red-600' },
  // Punishment status
  DONE: { label: '已执行', className: 'bg-green-100 text-green-700' },
  REVOKED_P: { label: '已撤销', className: 'bg-slate-100 text-slate-500' },
  // License status
  LICENSE_ACTIVE: { label: '有效', className: 'bg-green-100 text-green-700' },
  // Chain status
  ON_CHAIN: { label: '已上链', className: 'bg-indigo-100 text-indigo-700' },
  OFF_CHAIN: { label: '未上链', className: 'bg-slate-100 text-slate-500' },
  // Enable status
  ENABLED: { label: '已启用', className: 'bg-green-100 text-green-700' },
  DISABLED: { label: '已停用', className: 'bg-slate-100 text-slate-500' },
};

interface Props {
  status: string;
  size?: 'sm' | 'md';
}

export function StatusBadge({ status, size = 'sm' }: Props) {
  const config = statusMap[status] || { label: status, className: 'bg-slate-100 text-slate-600' };
  const sizeClass = size === 'sm' ? 'text-xs px-2 py-0.5' : 'text-sm px-3 py-1';
  return (
    <span className={`inline-flex items-center rounded-full ${sizeClass} ${config.className}`} style={{ fontWeight: 500 }}>
      {config.label}
    </span>
  );
}

export function WorkTypeBadge({ type }: { type: string }) {
  const map: Record<string, { label: string; color: string }> = {
    IMAGE: { label: '图片', color: 'bg-blue-100 text-blue-700' },
    AUDIO: { label: '音频', color: 'bg-purple-100 text-purple-700' },
    TEXT: { label: '文本', color: 'bg-amber-100 text-amber-700' },
  };
  const cfg = map[type] || { label: type, color: 'bg-slate-100 text-slate-600' };
  return (
    <span className={`inline-flex items-center rounded text-xs px-2 py-0.5 ${cfg.color}`} style={{ fontWeight: 500 }}>
      {cfg.label}
    </span>
  );
}
