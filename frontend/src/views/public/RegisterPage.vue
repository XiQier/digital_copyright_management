<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Shield, CheckCircle, Info } from 'lucide-vue-next'
import { useAuthStore } from '../../store/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({
  username: '',
  password: '',
  confirmPwd: '',
  realName: '',
  idNumber: '',
  email: '',
})

const submitted = ref(false)
const loading = ref(false)
const errors = reactive<Record<string, string>>({})

const validate = () => {
  const errs: Record<string, string> = {}
  if (!form.username) errs.username = '请输入用户名'
  if (!form.password || form.password.length < 8) errs.password = '密码至少8位'
  if (form.password !== form.confirmPwd) errs.confirmPwd = '两次密码不一致'
  if (!form.realName) errs.realName = '请输入真实姓名'
  if (!form.idNumber) errs.idNumber = '请输入证件号码'
  if (!form.email) errs.email = '请输入邮箱'
  return errs
}

const handleSubmit = async () => {
  Object.keys(errors).forEach(k => delete errors[k])

  const errs = validate()
  if (Object.keys(errs).length > 0) {
    Object.assign(errors, errs)
    return
  }

  loading.value = true
  try {
    const result = await auth.register({
      username: form.username,
      password: form.password,
      realName: form.realName,
      idNumber: form.idNumber,
      email: form.email,
      // 前端不再区分购买者/创作者角色，统一按普通用户注册，后端仍可根据业务需要区分
      role: 'BUYER'
    })
    
    if (result.success) {
      submitted.value = true
    } else {
      errors.submit = result.error || '注册失败'
    }
  } catch (err: any) {
    errors.submit = err.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-slate-900 via-indigo-900 to-slate-900 flex items-center justify-center p-4">
    <div v-if="submitted" class="bg-white rounded-2xl p-10 max-w-md w-full text-center shadow-2xl">
      <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
        <CheckCircle :size="32" class="text-green-600" />
      </div>
      <h2 class="text-slate-800 mb-2 text-xl">注册申请已提交</h2>
      <p class="text-slate-500 text-sm mb-6">
        您的注册申请已提交，平台将在1-3个工作日内完成审核。审核通过后，平台将签发数字证书，您即可进行确权、签署等关键操作。
      </p>
      <div class="bg-indigo-50 rounded-lg p-4 text-sm text-indigo-700 mb-6 text-left">
        <p class="flex items-start gap-2">
          <Info :size="16" class="flex-shrink-0 mt-0.5" />
          <span>审核通过后平台将签发数字证书，才能进行确权/签署等关键操作。请耐心等待管理员审核。</span>
        </p>
      </div>
      <button
        type="button"
        data-testid="register-go-login"
        @click="router.push('/login')"
        class="w-full bg-indigo-600 text-white py-2.5 rounded-lg hover:bg-indigo-700 transition-colors font-semibold"
      >
        前往登录
      </button>
    </div>

    <div v-else class="w-full max-w-lg relative">
      <div class="text-center mb-6">
        <div class="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-indigo-600 mb-3">
          <Shield :size="28" class="text-white" />
        </div>
        <h1 class="text-white text-2xl font-bold">注册账号</h1>
        <p class="text-indigo-300 text-sm">数字版权平台 — 实名注册</p>
      </div>

      <div class="bg-white rounded-2xl shadow-2xl p-8">
        <!-- Notice -->
        <div class="bg-amber-50 border border-amber-200 rounded-lg p-3 mb-6 flex items-start gap-2 text-sm text-amber-700">
          <Info :size="16" class="flex-shrink-0 mt-0.5" />
          <span>注册需要实名认证，审核通过后平台将签发数字证书，才能进行确权/签署等关键操作。</span>
        </div>

        <form @submit.prevent="handleSubmit" class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-sm text-slate-700 block mb-1.5">用户名 <span class="text-red-500">*</span></label>
              <input
                v-model="form.username"
                data-testid="register-username"
                class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                placeholder="字母+数字"
              />
              <p v-if="errors.username" class="text-xs text-red-500 mt-1">{{ errors.username }}</p>
            </div>
            <div>
              <label class="text-sm text-slate-700 block mb-1.5">账号类型</label>
              <div class="text-xs text-slate-500 mt-1">普通用户（既可发布作品也可购买授权）</div>
            </div>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-sm text-slate-700 block mb-1.5">密码 <span class="text-red-500">*</span></label>
              <input
                v-model="form.password"
                data-testid="register-password"
                type="password"
                class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                placeholder="至少8位"
              />
              <p v-if="errors.password" class="text-xs text-red-500 mt-1">{{ errors.password }}</p>
            </div>
            <div>
              <label class="text-sm text-slate-700 block mb-1.5">确认密码 <span class="text-red-500">*</span></label>
              <input
                v-model="form.confirmPwd"
                data-testid="register-confirm-password"
                type="password"
                class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                placeholder="再次输入密码"
              />
              <p v-if="errors.confirmPwd" class="text-xs text-red-500 mt-1">{{ errors.confirmPwd }}</p>
            </div>
          </div>

          <div class="border-t border-slate-100 pt-4">
            <p class="text-xs text-slate-500 mb-3 uppercase tracking-wide">实名认证信息</p>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="text-sm text-slate-700 block mb-1.5">真实姓名 <span class="text-red-500">*</span></label>
                <input
                  v-model="form.realName"
                  data-testid="register-real-name"
                  class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  placeholder="身份证姓名"
                />
                <p v-if="errors.realName" class="text-xs text-red-500 mt-1">{{ errors.realName }}</p>
              </div>
              <div>
                <label class="text-sm text-slate-700 block mb-1.5">证件号码 <span class="text-red-500">*</span></label>
                <input
                  v-model="form.idNumber"
                  data-testid="register-id-number"
                  class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
                  placeholder="身份证/学号"
                />
                <p v-if="errors.idNumber" class="text-xs text-red-500 mt-1">{{ errors.idNumber }}</p>
              </div>
            </div>
          </div>

          <div>
            <label class="text-sm text-slate-700 block mb-1.5">邮箱 <span class="text-red-500">*</span></label>
            <input
              v-model="form.email"
              data-testid="register-email"
              type="email"
              class="w-full px-3 py-2 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 outline-none"
              placeholder="用于接收审核通知"
            />
            <p v-if="errors.email" class="text-xs text-red-500 mt-1">{{ errors.email }}</p>
          </div>

          <div v-if="errors.submit" class="text-sm text-red-600 bg-red-50 px-3 py-2 rounded-lg">
            {{ errors.submit }}
          </div>

          <button
            type="submit"
            data-testid="register-submit"
            :disabled="loading"
            class="w-full bg-indigo-600 hover:bg-indigo-700 text-white py-2.5 rounded-lg transition-colors font-semibold disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {{ loading ? '提交中...' : '提交注册申请' }}
          </button>
        </form>

        <p class="text-center text-sm text-slate-500 mt-5">
          已有账号？
          <router-link to="/login" class="text-indigo-600 hover:underline">前往登录</router-link>
        </p>
      </div>
    </div>
  </div>
</template>
