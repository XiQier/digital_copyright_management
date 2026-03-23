<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Bell, Menu, Search, ShoppingCart } from 'lucide-vue-next'
import { useNotificationStore } from '../store/notification'
import { useAuthStore } from '../store/auth'
import Sidebar from './Sidebar.vue'

const auth = useAuthStore()
const notificationStore = useNotificationStore()
const route = useRoute()
const collapsed = ref(false)
const sidebarOpen = ref(false)

const hasUnreadMessages = computed(() => notificationStore.unreadCount > 0)
const showCartEntry = computed(() => auth.user?.role === 'BUYER')

onMounted(() => {
  if (auth.isLoggedIn) {
    notificationStore.refreshUnread().catch(() => {})
  }
})
</script>

<template>
  <div v-if="!auth.isLoggedIn">
    <router-view />
  </div>

  <div v-else class="flex h-screen bg-slate-50 overflow-hidden">
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 bg-black/50 z-40 lg:hidden"
      @click="sidebarOpen = false"
    ></div>

    <div
      class="fixed top-0 left-0 h-full z-50 lg:static lg:z-auto transition-transform duration-300"
      :class="[sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0']"
    >
      <Sidebar v-model:collapsed="collapsed" @close-sidebar="sidebarOpen = false" />
    </div>

    <div class="flex-1 flex flex-col min-w-0 overflow-hidden">
      <header class="h-14 bg-white border-b border-slate-200 flex items-center px-4 gap-4 flex-shrink-0">
        <button
          class="lg:hidden text-slate-500 hover:text-slate-700"
          @click="sidebarOpen = true"
        >
          <Menu :size="20" />
        </button>

        <div class="flex-1 max-w-xl">
          <div class="relative">
            <Search :size="16" class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              placeholder="搜索作品、订单..."
              class="w-full pl-9 pr-4 py-2 text-sm bg-slate-100 rounded-lg border-0 focus:ring-2 focus:ring-indigo-500 focus:bg-white outline-none transition-all"
            />
          </div>
        </div>

        <div class="flex items-center gap-3 ml-auto">
          <router-link
            v-if="showCartEntry"
            to="/cart"
            class="relative p-2 text-slate-500 hover:text-indigo-600 transition-colors"
          >
            <ShoppingCart :size="20" />
            <span
              v-if="auth.cartCount > 0"
              class="absolute top-0.5 right-0.5 bg-red-500 text-white text-xs rounded-full w-4 h-4 flex items-center justify-center font-bold"
              style="font-size: 10px;"
            >
              {{ auth.cartCount }}
            </span>
          </router-link>

          <router-link
            to="/messages"
            class="relative p-2 text-slate-500 hover:text-indigo-600 transition-colors"
          >
            <Bell :size="20" />
            <span
              v-if="hasUnreadMessages"
              class="absolute top-0.5 right-0.5 bg-red-500 rounded-full w-2 h-2"
            ></span>
          </router-link>

          <router-link
            to="/me"
            class="w-8 h-8 rounded-full bg-indigo-500 flex items-center justify-center text-white text-sm flex-shrink-0 font-semibold"
          >
            {{ auth.user?.realName.charAt(0) }}
          </router-link>
        </div>
      </header>

      <main class="flex-1 overflow-y-auto">
        <div class="max-w-7xl mx-auto px-3 py-6">
          <router-view :key="route.fullPath" />
        </div>
      </main>
    </div>
  </div>
</template>
