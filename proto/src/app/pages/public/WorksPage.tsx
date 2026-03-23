import React, { useState } from 'react';
import { useNavigate } from 'react-router';
import { Search, Filter, ShoppingCart, Eye, ChevronDown, Music, ImageIcon, FileText, Link } from 'lucide-react';
import { works } from '../../data/mockData';
import { useAuth } from '../../context/AuthContext';
import { StatusBadge, WorkTypeBadge } from '../../components/ui/StatusBadge';
import { PageHeader } from '../../components/ui/PageHeader';

const typeIcons: Record<string, React.ReactNode> = {
  IMAGE: <ImageIcon size={14} />,
  AUDIO: <Music size={14} />,
  TEXT: <FileText size={14} />,
};

export function WorksPage() {
  const { isLoggedIn, cartCount, setCartCount } = useAuth();
  const navigate = useNavigate();
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [sortBy, setSortBy] = useState('LATEST');
  const [addedId, setAddedId] = useState<string | null>(null);

  const filtered = works
    .filter(w => w.status === 'ONLINE')
    .filter(w => typeFilter === 'ALL' || w.type === typeFilter)
    .filter(w => !search || w.title.includes(search) || w.author.includes(search))
    .sort((a, b) => {
      if (sortBy === 'PRICE_ASC') return a.price - b.price;
      if (sortBy === 'PRICE_DESC') return b.price - a.price;
      if (sortBy === 'HOT') return b.sales - a.sales;
      return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
    });

  const handleAddToCart = (e: React.MouseEvent, workId: string) => {
    e.stopPropagation();
    if (!isLoggedIn) { navigate('/login'); return; }
    setCartCount(cartCount + 1);
    setAddedId(workId);
    setTimeout(() => setAddedId(null), 2000);
  };

  return (
    <div>
      <PageHeader
        title="作品市场"
        subtitle="发现优质数字创意作品，安全交易，区块链确权"
      />

      {/* Search & Filters */}
      <div className="bg-white rounded-xl border border-slate-200 p-4 mb-6">
        <div className="flex flex-wrap gap-3">
          <div className="flex-1 min-w-[200px] relative">
            <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="搜索作品名称、作者..."
              className="w-full pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
          <div className="flex gap-2">
            <select
              value={typeFilter}
              onChange={e => setTypeFilter(e.target.value)}
              className="px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            >
              <option value="ALL">所有类型</option>
              <option value="IMAGE">图片</option>
              <option value="AUDIO">音频</option>
              <option value="TEXT">文本</option>
            </select>
            <select
              value={sortBy}
              onChange={e => setSortBy(e.target.value)}
              className="px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
            >
              <option value="LATEST">最新发布</option>
              <option value="HOT">最受欢迎</option>
              <option value="PRICE_ASC">价格从低到高</option>
              <option value="PRICE_DESC">价格从高到低</option>
            </select>
          </div>
        </div>
      </div>

      {/* Stats bar */}
      <div className="flex items-center gap-2 mb-4 text-sm text-slate-500">
        <span>共 <strong className="text-slate-800">{filtered.length}</strong> 件作品</span>
        {search && <span>· 搜索"{search}"</span>}
        {typeFilter !== 'ALL' && <span>· 类型：{typeFilter}</span>}
      </div>

      {/* Works Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
        {filtered.map(work => (
          <div
            key={work.id}
            onClick={() => navigate(`/works/${work.id}`)}
            className="bg-white rounded-xl border border-slate-200 overflow-hidden hover:shadow-lg hover:border-indigo-300 transition-all cursor-pointer group"
          >
            {/* Thumbnail */}
            <div className="relative h-48 overflow-hidden bg-slate-100">
              <img
                src={work.thumbnail}
                alt={work.title}
                className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
              />
              <div className="absolute top-2 left-2 flex gap-1">
                <WorkTypeBadge type={work.type} />
                {work.isOnChain && (
                  <span className="bg-indigo-600/90 text-white text-xs px-2 py-0.5 rounded flex items-center gap-1" style={{ fontWeight: 500 }}>
                    <Link size={10} />已上链
                  </span>
                )}
              </div>
            </div>

            {/* Info */}
            <div className="p-4">
              <h3 className="text-slate-800 truncate mb-1" style={{ fontSize: '0.9rem' }}>{work.title}</h3>
              <p className="text-xs text-slate-500 mb-3">创作者：{work.author} · {work.sales} 次授权</p>
              <div className="flex items-center justify-between">
                <span className="text-indigo-600" style={{ fontSize: '1.1rem', fontWeight: 700 }}>¥{work.price}</span>
                <button
                  onClick={(e) => handleAddToCart(e, work.id)}
                  className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs transition-all ${
                    addedId === work.id
                      ? 'bg-green-500 text-white'
                      : 'bg-indigo-600 hover:bg-indigo-700 text-white'
                  }`}
                  style={{ fontWeight: 500 }}
                >
                  <ShoppingCart size={14} />
                  {addedId === work.id ? '已加入' : '加入购物车'}
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {filtered.length === 0 && (
        <div className="text-center py-16 text-slate-400">
          <Search size={40} className="mx-auto mb-3 opacity-40" />
          <p>没有找到符合条件的作品</p>
        </div>
      )}
    </div>
  );
}
