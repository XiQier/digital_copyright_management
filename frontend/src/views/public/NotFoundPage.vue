<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../store/auth'

const auth = useAuthStore()
const router = useRouter()

const homePath = computed(() => {
  if (!auth.isLoggedIn) return '/login'
  if (auth.user?.role === 'ADMIN') return '/admin/users'
  if (auth.user?.role === 'CREATOR') return '/creator/works'
  return '/works'
})

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
    return
  }
  router.replace(homePath.value)
}
</script>

<template>
  <div class="min-h-screen bg-slate-950 text-white flex items-center justify-center px-6">
    <div class="max-w-xl text-center">
      <p class="text-sm uppercase tracking-[0.35em] text-indigo-300 mb-4">404</p>
      <h1 class="text-4xl font-semibold mb-4">页面不存在</h1>
      <p class="text-slate-300 leading-7 mb-8">
        当前地址没有对应页面，或者你刚刚访问了一个已经失效的路由。
      </p>

      <div class="flex flex-wrap items-center justify-center gap-3">
        <el-button type="primary" @click="router.replace(homePath)">
          返回首页
        </el-button>
        <el-button @click="goBack">
          返回上一页
        </el-button>
      </div>
    </div>
  </div>
</template>
