/**
 * 认证辅助函数
 * 用于测试中的登录、注册等操作
 */
import { Page } from '@playwright/test';

export class AuthHelper {
  /**
   * 登录用户
   * @param page Playwright Page 对象
   * @param username 用户名
   * @param password 密码
   */
  static async login(page: Page, username: string = 'testuser', password: string = 'Test123456') {
    await page.goto('/login');
    await page.fill('input[placeholder*="用户名"], input[name="username"]', username);
    await page.fill('input[placeholder*="密码"], input[name="password"]', password);
    await page.click('button:has-text("登录"), button[type="submit"]');
    await page.waitForURL(/.*(home|dashboard|works)/, { timeout: 10000 });
  }

  /**
   * 注册新用户
   * @param page Playwright Page 对象
   * @param username 用户名
   * @param email 邮箱
   * @param password 密码
   */
  static async register(page: Page, username: string, email: string, password: string = 'Test123456') {
    await page.goto('/register');
    await page.fill('input[placeholder*="用户名"], input[name="username"]', username);
    await page.fill('input[placeholder*="邮箱"], input[name="email"]', email);
    await page.fill('input[placeholder*="密码"], input[name="password"]', password);
    await page.fill('input[placeholder*="确认密码"], input[name="confirmPassword"]', password);
    await page.click('button:has-text("注册"), button[type="submit"]');
    await page.waitForURL(/.*(login|home|dashboard)/, { timeout: 10000 });
  }

  /**
   * 登出
   * @param page Playwright Page 对象
   */
  static async logout(page: Page) {
    await page.click('.user-menu, .logout-button, button:has-text("退出")');
    await page.waitForURL(/.*login/, { timeout: 5000 });
  }
}
