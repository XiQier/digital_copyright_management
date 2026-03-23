/**
 * 系统功能模块测试脚本
 * 使用 Playwright MCP 测试系统各功能模块是否存在问题
 */

// 测试结果收集
const testResults = {
  passed: [],
  failed: [],
  warnings: []
}

// 测试配置
const config = {
  baseUrl: 'http://localhost:3000',
  apiBaseUrl: 'http://localhost:8080',
  testUsers: {
    buyer: { username: 'buyer', password: '12345678' },
    creator: { username: 'creator', password: '12345678' },
    admin: { username: 'admin', password: '12345678' }
  }
}

// 测试模块列表
const testModules = [
  {
    name: '公开页面模块',
    routes: [
      { path: '/', name: '首页' },
      { path: '/works', name: '作品市场' },
      { path: '/login', name: '登录页' },
      { path: '/register', name: '注册页' }
    ],
    requiresAuth: false
  },
  {
    name: '买家功能模块',
    routes: [
      { path: '/cart', name: '购物车' },
      { path: '/orders', name: '我的订单' },
      { path: '/licenses', name: '我的授权' },
      { path: '/contracts', name: '我的合同' },
      { path: '/reports', name: '举报列表' },
      { path: '/reports/new', name: '新建举报' },
      { path: '/appeals', name: '申诉列表' },
      { path: '/evidence-packs', name: '证据包列表' }
    ],
    requiresAuth: true,
    role: 'buyer'
  },
  {
    name: '创作者功能模块',
    routes: [
      { path: '/creator/works', name: '我的作品' },
      { path: '/creator/works/new', name: '上传作品' },
      { path: '/creator/onchain', name: '确权上链' }
    ],
    requiresAuth: true,
    role: 'creator'
  },
  {
    name: '管理功能模块',
    routes: [
      { path: '/admin/users', name: '用户审核' },
      { path: '/admin/works', name: '作品审核' },
      { path: '/admin/sensitive-words', name: '敏感词库' },
      { path: '/admin/violation-rules', name: '违规规则' },
      { path: '/admin/reports', name: '举报处理' },
      { path: '/admin/appeals', name: '申诉复核' },
      { path: '/admin/punishments', name: '处罚管理' }
    ],
    requiresAuth: true,
    role: 'admin'
  },
  {
    name: '通用功能模块',
    routes: [
      { path: '/me', name: '个人中心' },
      { path: '/security', name: '安全中心' },
      { path: '/messages', name: '消息中心' }
    ],
    requiresAuth: true
  }
]

console.log('=== 系统功能模块测试开始 ===\n')
console.log(`测试目标: ${config.baseUrl}\n`)

// 导出测试配置和模块
module.exports = {
  testResults,
  config,
  testModules
}
