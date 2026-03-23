import React from 'react';
import { useParams, useNavigate } from 'react-router';
import { ArrowLeft, Flag, Archive, CheckCircle, XCircle, ExternalLink } from 'lucide-react';
import { reports } from '../../data/mockData';
import { PageHeader } from '../../components/ui/PageHeader';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function ReportDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const report = reports.find(r => r.id === id);

  if (!report) return <div className="text-center py-20 text-slate-400">举报记录不存在</div>;

  return (
    <div>
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/reports')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600">
          <ArrowLeft size={16} />返回举报列表
        </button>
      </div>

      <PageHeader
        title={`举报详情 — ${report.reportNo}`}
        actions={
          <div className="flex gap-2">
            <StatusBadge status={report.status} size="md" />
            {report.decision && <StatusBadge status={report.decision} size="md" />}
          </div>
        }
      />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          {/* Basic info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">举报信息</h3>
            <div className="space-y-3 text-sm">
              <div className="flex gap-4">
                <span className="text-slate-500 w-20 flex-shrink-0">关联作品</span>
                <span className="text-slate-800">{report.workTitle}</span>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-20 flex-shrink-0">侵权链接</span>
                <a href={report.infrUrl} target="_blank" rel="noopener noreferrer" className="text-indigo-600 hover:underline flex items-center gap-1 truncate">
                  {report.infrUrl}
                  <ExternalLink size={12} className="flex-shrink-0" />
                </a>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-20 flex-shrink-0">举报说明</span>
                <span className="text-slate-700">{report.description}</span>
              </div>
              <div className="flex gap-4">
                <span className="text-slate-500 w-20 flex-shrink-0">提交时间</span>
                <span className="text-slate-700">{report.createdAt}</span>
              </div>
            </div>
          </div>

          {/* Evidence files */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4">证据材料</h3>
            <div className="space-y-3">
              {report.evidenceFiles.map((f, i) => (
                <div key={i} className="flex items-center gap-3 p-3 bg-slate-50 rounded-lg">
                  <div className="flex-1">
                    <p className="text-sm text-slate-700">{f.name}</p>
                    <code className="text-xs text-indigo-600">{f.hash}</code>
                  </div>
                  <button className="text-xs text-indigo-600 hover:underline">查看</button>
                </div>
              ))}
            </div>
          </div>

          {/* Decision */}
          {report.decision && (
            <div className={`rounded-xl border p-6 ${report.decision === 'UPHELD' ? 'bg-red-50 border-red-200' : 'bg-slate-50 border-slate-200'}`}>
              <h3 className="text-slate-800 mb-4 flex items-center gap-2">
                {report.decision === 'UPHELD' ? <CheckCircle size={16} className="text-red-500" /> : <XCircle size={16} className="text-slate-500" />}
                裁决结果
              </h3>
              <div className="space-y-3 text-sm">
                <div className="flex gap-4">
                  <span className="text-slate-500 w-20 flex-shrink-0">裁决结论</span>
                  <StatusBadge status={report.decision} />
                </div>
                <div className="flex gap-4">
                  <span className="text-slate-500 w-20 flex-shrink-0">裁决原因</span>
                  <span className="text-slate-700">{report.decisionReason}</span>
                </div>
                <div className="flex gap-4">
                  <span className="text-slate-500 w-20 flex-shrink-0">裁决时间</span>
                  <span className="text-slate-700">{report.decidedAt}</span>
                </div>
              </div>
            </div>
          )}

          {/* Punishments */}
          {report.punishments.length > 0 && (
            <div className="bg-white rounded-xl border border-slate-200 p-6">
              <h3 className="text-slate-800 mb-4">处罚执行情况</h3>
              <div className="space-y-3">
                {report.punishments.map((p, i) => (
                  <div key={i} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg">
                    <span className="text-sm text-slate-700">{p.detail}</span>
                    <StatusBadge status={p.status} />
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Side actions */}
        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">操作</h3>
            <div className="space-y-2">
              {report.evidencePackId ? (
                <button
                  onClick={() => navigate(`/evidence-packs/${report.evidencePackId}`)}
                  className="w-full flex items-center gap-2 px-4 py-2.5 bg-indigo-600 text-white rounded-lg text-sm hover:bg-indigo-700 transition-colors"
                >
                  <Archive size={14} />
                  查看证据包
                </button>
              ) : (
                <button
                  onClick={() => navigate(`/evidence-packs`)}
                  className="w-full flex items-center gap-2 px-4 py-2.5 border border-indigo-300 text-indigo-600 rounded-lg text-sm hover:bg-indigo-50 transition-colors"
                >
                  <Archive size={14} />
                  生成证据包
                </button>
              )}
              <button
                onClick={() => navigate('/appeals/new')}
                className="w-full flex items-center gap-2 px-4 py-2.5 border border-slate-200 text-slate-600 rounded-lg text-sm hover:border-indigo-300 transition-colors"
              >
                提交申诉
              </button>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-slate-200 p-5">
            <h3 className="text-slate-800 mb-3 text-sm">工单摘要</h3>
            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-slate-500">工单号</span>
                <span className="text-slate-700">{report.reportNo}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">证据数量</span>
                <span className="text-slate-700">{report.evidenceFiles.length} 份</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">当前状态</span>
                <StatusBadge status={report.status} />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
