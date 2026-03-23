import { defineConfig, devices } from '@playwright/test';

/**
 * Playwright 自动化测试配置
 * 用于前后端联调和网页自动化测试
 * 
 * 使用说明：
 * 1. 确保前后端服务都已启动
 * 2. 运行测试：npm run test:e2e (在 frontend 目录)
 * 3. 或直接运行：npx playwright test
 */
export default defineConfig({
  testDir: './tests',
  /* 测试超时时间 */
  timeout: 30 * 1000,
  expect: {
    /* 断言超时时间 */
    timeout: 5000
  },
  /* 并行运行测试 */
  fullyParallel: false,
  /* 失败时不继续运行 */
  forbidOnly: !!process.env.CI,
  /* 在 CI 模式下重试 */
  retries: process.env.CI ? 2 : 0,
  /* 并行工作进程数 */
  workers: 1,
  /* 测试报告配置 */
  reporter: [
    ['html'],
    ['list'],
    ['json', { outputFile: 'test-results/results.json' }]
  ],
  /* 共享测试配置 */
  use: {
    /* 基础 URL */
    baseURL: process.env.PLAYWRIGHT_BASE_URL || 'http://localhost:3000',
    /* 收集跟踪信息 */
    trace: 'on-first-retry',
    /* 截图配置 */
    screenshot: 'only-on-failure',
    /* 视频配置 */
    video: 'retain-on-failure',
    /* 操作超时 */
    actionTimeout: 10000,
    /* 导航超时 */
    navigationTimeout: 30000,
  },

  /* 配置测试项目 - 支持多浏览器测试 */
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
    // 可以取消注释以启用其他浏览器测试
    // {
    //   name: 'firefox',
    //   use: { ...devices['Desktop Firefox'] },
    // },
    // {
    //   name: 'webkit',
    //   use: { ...devices['Desktop Safari'] },
    // },
  ],

  /* 运行本地开发服务器 */
  // webServer: {
  //   command: 'npm run dev',
  //   url: 'http://localhost:3000',
  //   reuseExistingServer: !process.env.CI,
  //   timeout: 120 * 1000,
  // },
});
