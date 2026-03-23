import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router';
import {
  ShoppingCart, Flag, Copy, ExternalLink, CheckCircle, Music, ImageIcon, FileText,
  ArrowLeft, Link as LinkIcon, Hash
} from 'lucide-react';
import { works } from '../../data/mockData';
import { useAuth } from '../../context/AuthContext';
import { StatusBadge, WorkTypeBadge } from '../../components/ui/StatusBadge';

export function WorkDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isLoggedIn, cartCount, setCartCount } = useAuth();
  const [added, setAdded] = useState(false);
  const [copied, setCopied] = useState<string | null>(null);

  const work = works.find(w => w.id === id);
  if (!work) {
    return (
      <div className="text-center py-20 text-slate-400">
        <p className="text-lg">作品不存在</p>
        <button onClick={() => navigate('/works')} className="mt-4 text-indigo-600 hover:underline text-sm">返回市场</button>
      </div>
    );
  }

  const handleAddToCart = () => {
    if (!isLoggedIn) { navigate('/login'); return; }
    setCartCount(cartCount + 1);
    setAdded(true);
    setTimeout(() => setAdded(false), 2000);
  };

  const handleCopy = (text: string, key: string) => {
    navigator.clipboard.writeText(text).catch(() => {});
    setCopied(key);
    setTimeout(() => setCopied(null), 2000);
  };

  const canBuy = work.status === 'ONLINE';

  return (
    <div>
      {/* Breadcrumb */}
      <div className="flex items-center gap-2 mb-6">
        <button onClick={() => navigate('/works')} className="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600 transition-colors">
          <ArrowLeft size={16} />
          返回市场
        </button>
        <span className="text-slate-300">/</span>
        <span className="text-sm text-slate-700">{work.title}</span>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Preview */}
        <div className="lg:col-span-2 space-y-6">
          {/* Main preview */}
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <div className="relative">
              {work.type === 'IMAGE' && (
                <img src={work.thumbnail} alt={work.title} className="w-full h-80 object-cover" />
              )}
              {work.type === 'AUDIO' && (
                <div className="h-80 bg-gradient-to-br from-purple-900 to-indigo-900 flex flex-col items-center justify-center">
                  <Music size={60} className="text-white opacity-80 mb-4" />
                  <p className="text-white opacity-60 text-sm">音频预览（30秒试听）</p>
                  <div className="mt-4 bg-white/20 rounded-full px-6 py-2 text-white text-sm cursor-pointer hover:bg-white/30 transition-colors">
                    ▶ 播放试听
                  </div>
                </div>
              )}
              {work.type === 'TEXT' && (
                <div className="h-80 bg-amber-50 p-6 overflow-hidden relative">
                  <p className="text-slate-700 text-sm leading-relaxed">
                    这是文本作品的片段预览。作品描述：{work.description}
                    <br /><br />
                    [此处为内容节选，购买授权后可获得完整内容...]
                  </p>
                  <div className="absolute bottom-0 left-0 right-0 h-16 bg-gradient-to-t from-amber-50"></div>
                </div>
              )}

              <div className="absolute top-3 left-3 flex gap-2">
                <WorkTypeBadge type={work.type} />
                {!canBuy && <StatusBadge status={work.status} />}
              </div>

              {work.isOnChain && (
                <div className="absolute top-3 right-3 bg-indigo-600/90 backdrop-blur text-white text-xs px-3 py-1 rounded-full flex items-center gap-1" style={{ fontWeight: 500 }}>
                  <LinkIcon size={12} />
                  区块链已确权
                </div>
              )}
            </div>
          </div>

          {/* Work info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h1 className="text-slate-900 mb-2">{work.title}</h1>
            <div className="flex items-center gap-3 mb-4">
              <span className="text-sm text-slate-500">创作者：<span className="text-slate-700">{work.author}</span></span>
              <span className="text-slate-300">·</span>
              <span className="text-sm text-slate-500">发布于 {work.createdAt}</span>
              <span className="text-slate-300">·</span>
              <span className="text-sm text-slate-500">已售 {work.sales} 次</span>
            </div>
            <p className="text-slate-600 text-sm leading-relaxed">{work.description}</p>
          </div>

          {/* Blockchain info */}
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <h3 className="text-slate-800 mb-4 flex items-center gap-2">
              <Hash size={18} className="text-indigo-500" />
              确权存证信息
            </h3>
            <div className="space-y-3">
              <div className="flex items-start gap-3">
                <span className="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">文件哈希</span>
                <div className="flex items-center gap-2 flex-1 min-w-0">
                  <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{work.fileHash}</code>
                  <button onClick={() => handleCopy(work.fileHash, 'fileHash')} className="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                    {copied === 'fileHash' ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                  </button>
                </div>
              </div>

              {work.evidenceHash && (
                <div className="flex items-start gap-3">
                  <span className="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">存证哈希</span>
                  <div className="flex items-center gap-2 flex-1 min-w-0">
                    <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{work.evidenceHash}</code>
                    <button onClick={() => handleCopy(work.evidenceHash!, 'evidenceHash')} className="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                      {copied === 'evidenceHash' ? <CheckCircle size={14} className="text-green-500" /> : <Copy size={14} />}
                    </button>
                  </div>
                </div>
              )}

              {work.txHash && (
                <>
                  <div className="flex items-start gap-3">
                    <span className="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">交易哈希</span>
                    <div className="flex items-center gap-2 flex-1 min-w-0">
                      <code className="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate">{work.txHash}</code>
                      <a href={work.explorerUrl!} target="_blank" rel="noopener noreferrer" className="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                        <ExternalLink size={14} />
                      </a>
                    </div>
                  </div>
                  <div className="flex items-start gap-3">
                    <span className="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">区块高度</span>
                    <code className="text-xs text-slate-700">{work.blockNumber}</code>
                  </div>
                </>
              )}

              {!work.isOnChain && (
                <div className="text-xs text-slate-400 italic">该作品暂未上链确权</div>
              )}
            </div>
          </div>
        </div>

        {/* Right: Purchase panel */}
        <div className="space-y-4">
          <div className="bg-white rounded-xl border border-slate-200 p-6 sticky top-6">
            <div className="mb-4">
              <span className="text-3xl text-indigo-600" style={{ fontWeight: 700 }}>¥{work.price}</span>
              <span className="text-slate-400 text-sm ml-2">/ 次授权</span>
            </div>

            {canBuy ? (
              <div className="space-y-3">
                <button
                  onClick={handleAddToCart}
                  className={`w-full flex items-center justify-center gap-2 py-3 rounded-xl transition-all ${
                    added ? 'bg-green-500 text-white' : 'bg-indigo-600 hover:bg-indigo-700 text-white'
                  }`}
                  style={{ fontWeight: 600 }}
                >
                  <ShoppingCart size={18} />
                  {added ? '✓ 已加入购物车' : '加入购物车'}
                </button>
                <button
                  onClick={() => { handleAddToCart(); navigate('/cart'); }}
                  className="w-full py-3 border border-indigo-600 text-indigo-600 hover:bg-indigo-50 rounded-xl transition-colors"
                  style={{ fontWeight: 600 }}
                >
                  立即购买
                </button>
              </div>
            ) : (
              <div className="text-center py-3 bg-slate-100 rounded-xl text-slate-500 text-sm">
                该作品当前不可购买
              </div>
            )}

            <div className="mt-4 pt-4 border-t border-slate-100">
              <button
                onClick={() => navigate(`/reports/new?workId=${work.id}&workTitle=${encodeURIComponent(work.title)}`)}
                className="w-full flex items-center justify-center gap-2 py-2 text-sm text-slate-500 hover:text-red-500 transition-colors"
              >
                <Flag size={14} />
                举报侵权
              </button>
            </div>

            {/* License brief */}
            <div className="mt-4 pt-4 border-t border-slate-100">
              <p className="text-xs text-slate-500 mb-2" style={{ fontWeight: 600 }}>授权说明</p>
              <ul className="text-xs text-slate-400 space-y-1">
                <li>• 仅限个人非商业使用</li>
                <li>• 购买后获得授权令牌</li>
                <li>• 区块链确权保障权益</li>
                <li>• 不得转让或二次分发</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
