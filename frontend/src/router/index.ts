import { createRouter, createWebHistory, type RouteLocationRaw, type RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore, type UserRole } from '../store/auth'

type AppRouteMeta = {
  public?: boolean
  guestOnly?: boolean
  roles?: UserRole[]
  allowFrozen?: boolean
}

const EmptyRouteView = {
  template: '<div />'
}

const USER_ROLES: UserRole[] = ['BUYER', 'CREATOR', 'ADMIN']
const TRADE_ROLES: UserRole[] = ['BUYER', 'CREATOR']

export function getDefaultRoutePath(role?: UserRole | null): string {
  switch (role) {
    case 'ADMIN':
      return '/admin/users'
    case 'CREATOR':
      return '/creator/works'
    case 'BUYER':
    default:
      return '/works'
  }
}

function getDefaultRouteLocation(role?: UserRole | null): RouteLocationRaw {
  return {
    path: getDefaultRoutePath(role),
    replace: true
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/public/LoginPage.vue'),
    meta: { public: true, guestOnly: true } satisfies AppRouteMeta
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/public/RegisterPage.vue'),
    meta: { public: true, guestOnly: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer',
    name: 'explorer',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer/tx/:txHash',
    name: 'explorer-tx',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer/block/:blockNumber',
    name: 'explorer-block',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer/address/:address',
    name: 'explorer-address',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer/blocks',
    name: 'explorer-blocks',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/explorer/txs',
    name: 'explorer-txs',
    component: () => import('../views/public/BlockchainExplorerPage.vue'),
    meta: { public: true } satisfies AppRouteMeta
  },
  {
    path: '/',
    component: () => import('../layout/AppLayout.vue'),
    children: [
      {
        path: '',
        name: 'root',
        component: EmptyRouteView,
        meta: { public: true } satisfies AppRouteMeta
      },
      {
        path: 'works',
        name: 'works',
        component: () => import('../views/public/WorksPage.vue'),
        meta: { public: true } satisfies AppRouteMeta
      },
      {
        path: 'works/:id',
        name: 'work-detail',
        component: () => import('../views/public/WorkDetailPage.vue'),
        meta: { public: true } satisfies AppRouteMeta
      },

      {
        path: 'me',
        name: 'personal-center',
        component: () => import('../views/common/PersonalCenterPage.vue'),
        meta: { roles: USER_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },
      {
        path: 'security',
        name: 'security',
        component: () => import('../views/common/SecurityPage.vue'),
        meta: { roles: USER_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },
      {
        path: 'messages',
        name: 'messages',
        component: () => import('../views/common/MessagesPage.vue'),
        meta: { roles: USER_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },

      {
        path: 'cart',
        name: 'cart',
        component: () => import('../views/buyer/CartPage.vue'),
        meta: { roles: ['BUYER'] } satisfies AppRouteMeta
      },
      {
        path: 'orders',
        name: 'orders',
        component: () => import('../views/buyer/OrdersPage.vue'),
        meta: { roles: ['BUYER'] } satisfies AppRouteMeta
      },
      {
        path: 'orders/:id',
        name: 'order-detail',
        component: () => import('../views/buyer/OrderDetailPage.vue'),
        meta: { roles: ['BUYER'] } satisfies AppRouteMeta
      },
      {
        path: 'licenses',
        name: 'licenses',
        component: () => import('../views/buyer/LicensesPage.vue'),
        meta: { roles: ['BUYER'] } satisfies AppRouteMeta
      },
      {
        path: 'contracts',
        name: 'contracts',
        component: () => import('../views/buyer/ContractsPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'contracts/:id',
        name: 'contract-detail',
        component: () => import('../views/buyer/ContractDetailPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'reports',
        name: 'reports',
        component: () => import('../views/buyer/ReportsPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'reports/new',
        name: 'new-report',
        component: () => import('../views/buyer/NewReportPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'reports/:id',
        name: 'report-detail',
        component: () => import('../views/buyer/ReportDetailPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'appeals',
        name: 'appeals',
        component: () => import('../views/buyer/AppealsPage.vue'),
        meta: { roles: TRADE_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },
      {
        path: 'appeals/new',
        name: 'appeal-new',
        component: () => import('../views/buyer/AppealsPage.vue'),
        meta: { roles: TRADE_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },
      {
        path: 'appeals/:id',
        name: 'appeal-detail',
        component: () => import('../views/buyer/AppealDetailPage.vue'),
        meta: { roles: TRADE_ROLES, allowFrozen: true } satisfies AppRouteMeta
      },
      {
        path: 'evidence-packs',
        name: 'evidence-packs',
        component: () => import('../views/buyer/EvidencePacksPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },
      {
        path: 'evidence-packs/:id',
        name: 'evidence-pack-detail',
        component: () => import('../views/buyer/EvidencePackDetailPage.vue'),
        meta: { roles: TRADE_ROLES } satisfies AppRouteMeta
      },

      {
        path: 'creator/works/new',
        name: 'upload-work',
        component: () => import('../views/creator/UploadWorkPage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },
      {
        path: 'creator/works/:id/edit',
        name: 'edit-work',
        component: () => import('../views/creator/UploadWorkPage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },
      {
        path: 'creator/works/:id/evidence',
        name: 'work-evidence',
        component: () => import('../views/creator/EvidencePage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },
      {
        path: 'creator/works/:id',
        name: 'work-manage',
        component: () => import('../views/creator/WorkManagePage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },
      {
        path: 'creator/works',
        name: 'my-works',
        component: () => import('../views/creator/MyWorksPage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },
      {
        path: 'creator/onchain',
        name: 'on-chain',
        component: () => import('../views/creator/OnChainPage.vue'),
        meta: { roles: ['CREATOR'] } satisfies AppRouteMeta
      },

      {
        path: 'admin/users',
        name: 'admin-users',
        component: () => import('../views/admin/AdminUsersPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/users/:id',
        name: 'admin-user-detail',
        component: () => import('../views/admin/AdminUserDetailPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/works',
        name: 'admin-works',
        component: () => import('../views/admin/AdminWorksPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/works/:id',
        name: 'admin-work-detail',
        component: () => import('../views/admin/AdminWorkDetailPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/sensitive-words',
        name: 'admin-sensitive-words',
        component: () => import('../views/admin/SensitiveWordsPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/violation-rules',
        name: 'admin-violation-rules',
        component: () => import('../views/admin/ViolationRulesPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/reports',
        name: 'admin-reports',
        component: () => import('../views/admin/AdminReportsPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/reports/:id',
        name: 'admin-report-detail',
        component: () => import('../views/admin/AdminReportDetailPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/appeals',
        name: 'admin-appeals',
        component: () => import('../views/admin/AdminAppealsPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/appeals/:id',
        name: 'admin-appeal-detail',
        component: () => import('../views/admin/AdminAppealDetailPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      },
      {
        path: 'admin/punishments',
        name: 'admin-punishments',
        component: () => import('../views/admin/PunishmentsPage.vue'),
        meta: { roles: ['ADMIN'] } satisfies AppRouteMeta
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/public/NotFoundPage.vue'),
    meta: { public: true, allowFrozen: true } satisfies AppRouteMeta
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

let authInitialized = false

async function ensureAuthInitialized() {
  if (authInitialized) return

  const auth = useAuthStore()
  try {
    await auth.initAuth()
  } finally {
    authInitialized = true
  }
}

function getAccessMeta(routeName: unknown): AppRouteMeta {
  const route = router.getRoutes().find((item) => item.name === routeName)
  return ((route?.meta || {}) as AppRouteMeta)
}

router.beforeEach(async (to) => {
  await ensureAuthInitialized()

  const auth = useAuthStore()
  const meta = getAccessMeta(to.name)

  if (to.name === 'root') {
    if (!auth.isLoggedIn) {
      return { name: 'login', replace: true }
    }
    return getDefaultRouteLocation(auth.user?.role)
  }

  if (!auth.isLoggedIn) {
    if (meta.public || meta.guestOnly) {
      return true
    }

    return {
      name: 'login',
      query: { redirect: to.fullPath }
    }
  }

  if (meta.guestOnly) {
    return getDefaultRouteLocation(auth.user?.role)
  }

  if (!auth.user) {
    auth.logout()
    return { name: 'login', replace: true }
  }

  if (auth.user.status === 'FROZEN' && !meta.allowFrozen) {
    ElMessage.warning('当前账户已被冻结，仅可访问允许申诉和账户处理的页面')
    if (auth.user.role === 'ADMIN') {
      return getDefaultRouteLocation(auth.user.role)
    }
    return { name: 'appeals', replace: true }
  }

  if (meta.roles?.length && !meta.roles.includes(auth.user.role)) {
    ElMessage.warning('当前账户无权访问该页面，已为你跳转到可访问页面')
    return getDefaultRouteLocation(auth.user.role)
  }

  return true
})

export default router
