<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  AlertTriangle,
  Archive,
  Bell,
  BookOpen,
  CheckSquare,
  ChevronLeft,
  ChevronRight,
  FileText,
  Flag,
  Gavel,
  Key,
  LayoutGrid,
  Link,
  Lock,
  LogOut,
  MessageSquare,
  Package,
  Settings,
  Shield,
  ShoppingCart,
  Upload,
  User,
  Users,
  Scale
} from 'lucide-vue-next'
import { useAuthStore } from '../store/auth'

type NavItem = {
  label: string
  path: string
  icon: unknown
  badge?: () => number
}

defineProps<{
  collapsed: boolean
}>()

const emit = defineEmits<{
  'update:collapsed': [value: boolean]
  'close-sidebar': []
}>()

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const buyerNav: NavItem[] = [
  { label: '作品市场', path: '/works', icon: LayoutGrid },
  { label: '购物车', path: '/cart', icon: ShoppingCart, badge: () => auth.cartCount },
  { label: '我的订单', path: '/orders', icon: Package },
  { label: '我的授权', path: '/licenses', icon: Key },
  { label: '我的合同', path: '/contracts', icon: FileText },
  { label: '举报维权', path: '/reports', icon: Flag },
  { label: '我的申诉', path: '/appeals', icon: MessageSquare },
  { label: '证据包', path: '/evidence-packs', icon: Archive }
]

const creatorNav: NavItem[] = [
  { label: '作品市场', path: '/works', icon: LayoutGrid },
  { label: '我的作品', path: '/creator/works', icon: BookOpen },
  { label: '上传作品', path: '/creator/works/new', icon: Upload },
  { label: '确权上链', path: '/creator/onchain', icon: Link },
  { label: '我的合同', path: '/contracts', icon: FileText },
  { label: '举报维权', path: '/reports', icon: Flag },
  { label: '我的申诉', path: '/appeals', icon: MessageSquare },
  { label: '证据包', path: '/evidence-packs', icon: Archive }
]

const adminNav: NavItem[] = [
  { label: '用户审核', path: '/admin/users', icon: Users },
  { label: '作品审核', path: '/admin/works', icon: CheckSquare },
  { label: '敏感词库', path: '/admin/sensitive-words', icon: Settings },
  { label: '违规规则', path: '/admin/violation-rules', icon: AlertTriangle },
  { label: '举报工作台', path: '/admin/reports', icon: Flag },
  { label: '申诉复核', path: '/admin/appeals', icon: Scale },
  { label: '处罚管理', path: '/admin/punishments', icon: Gavel }
]

const commonNav: NavItem[] = [
  { label: '个人中心', path: '/me', icon: User },
  { label: '我的消息', path: '/messages', icon: Bell },
  { label: '安全中心', path: '/security', icon: Lock }
]

const navItems = computed(() => {
  switch (auth.user?.role) {
    case 'ADMIN':
      return adminNav
    case 'CREATOR':
      return creatorNav
    case 'BUYER':
    default:
      return buyerNav
  }
})

const sectionTitle = computed(() => {
  switch (auth.user?.role) {
    case 'ADMIN':
      return '管理功能'
    case 'CREATOR':
      return '创作者功能'
    case 'BUYER':
    default:
      return '买家功能'
  }
})

const roleBadge = computed(() => {
  switch (auth.user?.role) {
    case 'ADMIN':
      return { label: 'ADMIN', cls: 'bg-red-100 text-red-700' }
    case 'CREATOR':
      return { label: 'CREATOR', cls: 'bg-emerald-100 text-emerald-700' }
    case 'BUYER':
    default:
      return { label: 'BUYER', cls: 'bg-blue-100 text-blue-700' }
  }
})

const logout = () => {
  auth.logout()
}

const handleNavClick = async (path: string) => {
  if (route.path === path) return

  await router.push(path)
  if (window.innerWidth < 1024) {
    emit('close-sidebar')
  }
}

const isRouteActive = (path: string) => {
  const currentPath = route.path
  if (currentPath === path) return true

  const exactMatchRoutes = ['/creator/works/new', '/creator/onchain']
  if (exactMatchRoutes.includes(path)) {
    return currentPath === path
  }

  return currentPath.startsWith(path + '/') && !exactMatchRoutes.some((item) => currentPath.startsWith(item))
}
</script>

<template>
  <div
    class="h-full flex flex-col bg-slate-900 text-white transition-all duration-300"
    :class="[collapsed ? 'w-16' : 'w-60']"
    style="min-height: 100vh;"
  >
    <div
      class="flex items-center gap-3 px-4 py-4 border-b border-slate-700"
      :class="{ 'justify-center': collapsed }"
    >
      <div class="w-8 h-8 rounded-lg bg-indigo-500 flex items-center justify-center flex-shrink-0">
        <Shield :size="18" class="text-white" />
      </div>
      <div v-if="!collapsed">
        <div class="text-sm text-white font-semibold">数字版权平台</div>
        <div class="text-xs text-slate-400">IP Rights Hub</div>
      </div>
      <button
        @click="emit('update:collapsed', !collapsed)"
        class="ml-auto text-slate-400 hover:text-white transition-colors"
      >
        <ChevronRight v-if="collapsed" :size="16" />
        <ChevronLeft v-else :size="16" />
      </button>
    </div>

    <div v-if="!collapsed" class="px-4 py-3 border-b border-slate-700">
      <div class="flex items-center gap-3">
        <div class="w-9 h-9 rounded-full bg-indigo-500 flex items-center justify-center text-sm flex-shrink-0 font-semibold">
          {{ auth.user?.realName.charAt(0) }}
        </div>
        <div class="flex-1 min-w-0">
          <div class="text-sm text-white truncate">{{ auth.user?.realName }}</div>
          <div class="text-xs text-slate-400 truncate">@{{ auth.user?.username }}</div>
        </div>
        <span class="text-xs px-2 py-0.5 rounded-full flex-shrink-0 font-semibold" :class="roleBadge.cls">
          {{ roleBadge.label }}
        </span>
      </div>
    </div>

    <div class="flex-1 overflow-y-auto py-3">
      <div v-if="!collapsed" class="px-4 mb-2 text-xs text-slate-500 uppercase tracking-wider">
        {{ sectionTitle }}
      </div>
      <nav class="space-y-0.5 px-2">
        <div
          v-for="item in navItems"
          :key="item.path"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors text-sm relative cursor-pointer"
          :class="[
            isRouteActive(item.path)
              ? 'bg-indigo-600 text-white'
              : 'text-slate-300 hover:bg-slate-800 hover:text-white',
            collapsed ? 'justify-center' : ''
          ]"
          :title="collapsed ? item.label : undefined"
          @click.stop.prevent="handleNavClick(item.path)"
        >
          <component :is="item.icon" :size="18" class="flex-shrink-0" />
          <span v-if="!collapsed">{{ item.label }}</span>
          <span
            v-if="!collapsed && item.badge && item.badge() > 0"
            class="ml-auto bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center font-semibold"
          >
            {{ item.badge() }}
          </span>
        </div>
      </nav>

      <div v-if="!collapsed" class="px-4 mt-4 mb-2 text-xs text-slate-500 uppercase tracking-wider">
        账户
      </div>
      <nav class="space-y-0.5 px-2 mt-2">
        <div
          v-for="item in commonNav"
          :key="item.path"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors text-sm cursor-pointer"
          :class="[
            route.path === item.path
              ? 'bg-indigo-600 text-white'
              : 'text-slate-300 hover:bg-slate-800 hover:text-white',
            collapsed ? 'justify-center' : ''
          ]"
          :title="collapsed ? item.label : undefined"
          @click.stop.prevent="handleNavClick(item.path)"
        >
          <component :is="item.icon" :size="18" class="flex-shrink-0" />
          <span v-if="!collapsed">{{ item.label }}</span>
        </div>
      </nav>
    </div>

    <div class="p-2 border-t border-slate-700">
      <button
        class="w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-slate-300 hover:bg-red-900/40 hover:text-red-400 transition-colors text-sm"
        :class="{ 'justify-center': collapsed }"
        :title="collapsed ? '退出登录' : undefined"
        @click="logout"
      >
        <LogOut :size="18" />
        <span v-if="!collapsed">退出登录</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
/* Layout relies primarily on utility classes. */
</style>
