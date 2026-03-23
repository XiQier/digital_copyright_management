<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { AlertCircle, Eye, EyeOff, Shield } from 'lucide-vue-next'
import { useAuthStore, type UserRole } from '../../store/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const username = ref('')
const password = ref('')
const showPwd = ref(false)
const role = ref<UserRole>('BUYER')
const error = ref('')
const loading = ref(false)

const getDefaultPathByRole = (userRole?: UserRole | null) => {
  switch (userRole) {
    case 'ADMIN':
      return '/admin/users'
    case 'CREATOR':
      return '/creator/works'
    case 'BUYER':
    default:
      return '/works'
  }
}

const getRedirectTarget = () => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  if (!redirect.startsWith('/')) return ''
  if (redirect === '/login' || redirect === '/register') return ''
  return redirect
}

const handleSubmit = async () => {
  error.value = ''
  if (!username.value || !password.value) {
    error.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  try {
    const result = await auth.login(username.value, password.value)
    if (!result.success) {
      error.value = result.error || '登录失败'
      return
    }

    const redirectTarget = getRedirectTarget()
    if (redirectTarget) {
      await router.replace(redirectTarget)
      return
    }

    await router.replace(getDefaultPathByRole(auth.user?.role))
  } catch (err: any) {
    error.value = err.message || '登录失败'
  } finally {
    loading.value = false
  }
}

const quickLogin = (nextRole: UserRole) => {
  role.value = nextRole
  const accountMap: Record<UserRole, string> = {
    BUYER: 'xiqi123',
    CREATOR: 'creator_1',
    ADMIN: 'admin'
  }

  username.value = accountMap[nextRole]
  password.value = '12345678'
}
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-slate-900 via-indigo-900 to-slate-900 flex items-center justify-center p-4 relative">
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
      <div class="absolute top-1/4 left-1/4 w-64 h-64 bg-indigo-500/10 rounded-full blur-3xl"></div>
      <div class="absolute bottom-1/4 right-1/4 w-96 h-96 bg-purple-500/10 rounded-full blur-3xl"></div>
    </div>

    <div class="w-full max-w-md relative">
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-indigo-600 mb-4">
          <Shield :size="32" class="text-white" />
        </div>
        <h1 class="text-white text-2xl font-bold">数字版权平台</h1>
        <p class="text-indigo-300 text-sm mt-1">IP Rights Hub · 区块链确权存证</p>
      </div>

      <div class="bg-white rounded-2xl shadow-2xl p-8">
        <h2 class="text-slate-800 mb-6 text-center text-xl">用户登录</h2>

        <div class="mb-5">
          <p class="text-xs text-slate-500 mb-2">快速演示登录</p>
          <div class="grid grid-cols-3 gap-2">
            <button
              v-for="item in (['BUYER', 'CREATOR', 'ADMIN'] as UserRole[])"
              :key="item"
              type="button"
              class="py-2 text-xs rounded-lg border transition-colors"
              :class="role === item ? 'bg-indigo-600 text-white border-indigo-600' : 'border-slate-200 text-slate-600 hover:border-indigo-400 hover:text-indigo-600'"
              @click="quickLogin(item)"
            >
              {{
                item === 'ADMIN'
                  ? '管理员'
                  : item === 'CREATOR'
                    ? '创作者'
                    : '买家'
              }}
            </button>
          </div>
        </div>

        <form class="space-y-4" @submit.prevent="handleSubmit">
          <div>
            <label class="text-sm text-slate-700 block mb-1.5">用户名</label>
            <input
              v-model="username"
              type="text"
              data-testid="login-username"
              placeholder="请输入用户名"
              class="w-full px-4 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none transition-all"
            />
          </div>

          <div>
            <label class="text-sm text-slate-700 block mb-1.5">密码</label>
            <div class="relative">
              <input
                v-model="password"
                :type="showPwd ? 'text' : 'password'"
                data-testid="login-password"
                placeholder="请输入密码"
                class="w-full px-4 py-2.5 border border-slate-200 rounded-lg text-sm focus:ring-2 focus:ring-indigo-500 focus:border-transparent outline-none transition-all pr-11"
              />
              <button
                type="button"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"
                @click="showPwd = !showPwd"
              >
                <EyeOff v-if="showPwd" :size="16" />
                <Eye v-else :size="16" />
              </button>
            </div>
          </div>

          <div v-if="error" class="flex items-center gap-2 text-sm text-red-600 bg-red-50 px-3 py-2 rounded-lg">
            <AlertCircle :size="14" />
            {{ error }}
          </div>

          <button
            type="submit"
            data-testid="login-submit"
            :disabled="loading"
            class="w-full bg-indigo-600 hover:bg-indigo-700 text-white py-2.5 rounded-lg transition-colors disabled:opacity-60 disabled:cursor-not-allowed font-semibold"
          >
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>

        <p class="text-center text-sm text-slate-500 mt-5">
          还没有账号？
          <router-link to="/register" class="text-indigo-600 hover:underline">立即注册</router-link>
        </p>
      </div>
    </div>
  </div>
</template>
