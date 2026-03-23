import React from 'react';
import { useNavigate } from 'react-router';
import { Flag, Plus, ChevronRight, Archive } from 'lucide-react';
import { reports } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function ReportsPage() {
  const navigate = useNavigate();

  return (
    <div>
      <PageHeader
        title="举报维权"
        subtitle="我提交的侵权举报工单"
        actions={
          <button
            onClick={() => navigate('/reports/new')}
            className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
            style={{ fontWeight: 500 }}
          >
            <Plus size={14} />
            新建举报
          </button>
        }
      />

      <div className="space-y-4">
        {reports.length === 0 && (
          <div className="bg-white rounded-xl border border-slate-200 py-16 text-center text-slate-400">
            <Flag size={40} className="mx-auto mb-3 opacity-40" />
            <p>暂无举报记录</p>
          </div>
        )}
        {reports.map(report => (
          <div
            key={report.id}
            onClick={() => navigate(`/reports/${report.id}`)}
            className="bg-white rounded-xl border border-slate-200 p-5 cursor-pointer hover:shadow-sm hover:border-indigo-200 transition-all"
          >
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-3">
                <span className="text-xs text-slate-400">工单号</span>
                <span className="text-sm text-slate-700" style={{ fontWeight: 500 }}>{report.reportNo}</span>
                <StatusBadge status={report.status} />
                {report.decision && <StatusBadge status={report.decision} />}
              </div>
              <ChevronRight size={16} className="text-slate-400" />
            </div>
            <p className="text-slate-800 text-sm mb-1">关联作品：{report.workTitle}</p>
            <p className="text-xs text-slate-500 truncate mb-3">侵权链接：{report.infrUrl}</p>
            <div className="flex items-center justify-between">
              <span className="text-xs text-slate-400">提交时间：{report.createdAt.split(' ')[0]}</span>
              {report.evidencePackId && (
                <button
                  onClick={e => { e.stopPropagation(); navigate(`/evidence-packs/${report.evidencePackId}`); }}
                  className="flex items-center gap-1 text-xs text-indigo-600 hover:underline"
                >
                  <Archive size={12} />
                  查看证据包
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
