import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { Shield, CheckCircle, Info } from 'lucide-react';

export function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    username: '', password: '', confirmPwd: '', realName: '', idNumber: '', email: '', role: 'BUYER'
  });
  const [submitted, setSubmitted] = useState(false);
  const [errors, setErrors] = useState<Record<string, string>>({});

  const validate = () => {
    const errs: Record<string, string> = {};
    if (!form.username) errs.username = '请输入用户名';
    if (!form.password || form.password.length < 8) errs.password = '密码至少8位';
    if (form.password !== form.confirmPwd) errs.confirmPwd = '两次密码不一致';
    if (!form.realName) errs.realName = '请输入真实姓名';
    if (!form.idNumber) errs.idNumber = '请输入证件号码';
    if (!form.email) errs.email = '请输入邮箱';
    return errs;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }
    await new Promise(r => setTimeout(r, 800));
    setSubmitted(true);
  };

  if (submitted) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-indigo-900 to-slate-900 flex items-center justify-center p-4">
        <div className="bg-white rounded-2xl p-10 max-w-md w-full text-center shadow-2xl">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <CheckCircle size={32} className="text-green-600" />
          </div>
          <h2 className="text-slate-800 mb-2">注册申请已提交</h2>
          <p className="text-slate-500 text-sm mb-6">您的注册申请已提交，平台将在1-3个工作日内完成审核。审核通过后，平台将签发数字证书，您即可进行确权、签署等关键操作。</p>
          <div className="bg-indigo-50 rounded-lg p-4 text-sm text-indigo-700 mb-6 text-left">
            <p className="flex items-start gap-2">
              <Info size={16} className="flex-shrink-0 mt-0.5" />
              <span>审核通过后平台将签发数字证书，才能进行确权/签署等关键操作。请耐心等待管理员审核。</span>
            </p>
          </div>
          <button onClick={() => navigate('/login')} className="w-full bg-indigo-600 text-white py-2.5 rounded-lg hover:bg-indigo-700 transition-colors" style={{ fontWeight: 600 }}>
            前往登录
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-indigo-900 to-slate-900 flex items-center justify-center p-4">
      <div className="w-full max-w-lg relative">
        <div className="text-center mb-6">
          <div className="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-indigo-600 mb-3">
            <Shield size={28} className="text-white" />
          </div>
          <h1 className="text-white" style={{ fontSize: '1.5rem', fontWeight: 700 }}>注册账号</h1>
          <p className="text-indigo-300 text-sm">数字版权平台 — 实名注册</p>
        </div>

        <div className="bg-white rounded-2xl shadow-2xl p-8">
          {/* Notice */}
          <div className="bg-amber-50 border border-amber-200 rounded-lg p-3 mb-6 flex items-start gap-2 text-sm text-amber-700">
            <Info size={16} className="flex-shrink-0 mt-0.5" />
            <span>注册需要实名认证，审核通过后平台将签发数字证书，才能进行确权/签署等关键操作。</span>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">用户名 <span className="text-red-500">*</span></label>
                <input
                  value={form.username}
                  onChange={e => setForm({ ...form, username: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  placeholder="字母+数字"
                />
                {errors.username && <p className="text-xs text-red-500 mt-1">{errors.username}</p>}
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">账号角色</label>
                <select
                  value={form.role}
                  onChange={e => setForm({ ...form, role: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                >
                  <option value="BUYER">购买者 (Buyer)</option>
                  <option value="CREATOR">创作者 (Creator)</option>
                </select>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">密码 <span className="text-red-500">*</span></label>
                <input
                  type="password"
                  value={form.password}
                  onChange={e => setForm({ ...form, password: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  placeholder="至少8位"
                />
                {errors.password && <p className="text-xs text-red-500 mt-1">{errors.password}</p>}
              </div>
              <div>
                <label className="text-sm text-slate-700 block mb-1.5">确认密码 <span className="text-red-500">*</span></label>
                <input
                  type="password"
                  value={form.confirmPwd}
                  onChange={e => setForm({ ...form, confirmPwd: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  placeholder="再次输入密码"
                />
                {errors.confirmPwd && <p className="text-xs text-red-500 mt-1">{errors.confirmPwd}</p>}
              </div>
            </div>

            <div className="border-t border-slate-100 pt-4">
              <p className="text-xs text-slate-500 mb-3 uppercase tracking-wide">实名认证信息</p>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="text-sm text-slate-700 block mb-1.5">真实姓名 <span className="text-red-500">*</span></label>
                  <input
                    value={form.realName}
                    onChange={e => setForm({ ...form, realName: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                    placeholder="身份证姓名"
                  />
                  {errors.realName && <p className="text-xs text-red-500 mt-1">{errors.realName}</p>}
                </div>
                <div>
                  <label className="text-sm text-slate-700 block mb-1.5">证件号码 <span className="text-red-500">*</span></label>
                  <input
                    value={form.idNumber}
                    onChange={e => setForm({ ...form, idNumber: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                    placeholder="身份证/学号"
                  />
                  {errors.idNumber && <p className="text-xs text-red-500 mt-1">{errors.idNumber}</p>}
                </div>
              </div>
            </div>

            <div>
              <label className="text-sm text-slate-700 block mb-1.5">邮箱 <span className="text-red-500">*</span></label>
              <input
                type="email"
                value={form.email}
                onChange={e => setForm({ ...form, email: e.target.value })}
                className="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                placeholder="用于接收审核通知"
              />
              {errors.email && <p className="text-xs text-red-500 mt-1">{errors.email}</p>}
            </div>

            <button
              type="submit"
              className="w-full bg-indigo-600 hover:bg-indigo-700 text-white py-2.5 rounded-lg transition-colors"
              style={{ fontWeight: 600 }}
            >
              提交注册申请
            </button>
          </form>

          <p className="text-center text-sm text-slate-500 mt-5">
            已有账号？{' '}
            <Link to="/login" className="text-indigo-600 hover:underline">前往登录</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
