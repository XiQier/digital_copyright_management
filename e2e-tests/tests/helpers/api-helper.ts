/**
 * API 辅助函数
 * 用于在测试中直接调用后端 API
 */
import { Page } from '@playwright/test';

export class ApiHelper {
  /**
   * 通过 API 登录并获取 token
   * @param page Playwright Page 对象
   * @param username 用户名
   * @param password 密码
   * @returns JWT token
   */
  static async loginViaApi(page: Page, username: string, password: string): Promise<string> {
    const response = await page.request.post('http://localhost:8080/api/auth/login', {
      data: {
        username,
        password,
      },
    });

    const data = await response.json();
    if (data.code === 0 && data.data?.token) {
      // 将 token 存储到 localStorage
      await page.addInitScript((token: string) => {
        localStorage.setItem('token', token);
      }, data.data.token);
      
      return data.data.token;
    }
    throw new Error('登录失败: ' + (data.msg || '未知错误'));
  }

  /**
   * 创建测试用户
   * @param page Playwright Page 对象
   * @param username 用户名
   * @param email 邮箱
   * @param password 密码
   */
  static async createUser(page: Page, username: string, email: string, password: string = 'Test123456') {
    const response = await page.request.post('http://localhost:8080/api/auth/register', {
      data: {
        username,
        email,
        password,
      },
    });

    const data = await response.json();
    if (data.code !== 0) {
      throw new Error('注册失败: ' + (data.msg || '未知错误'));
    }
    return data.data;
  }

  /**
   * 使用 token 调用 API
   * @param page Playwright Page 对象
   * @param method HTTP 方法
   * @param url API 路径
   * @param data 请求数据
   * @param token JWT token
   */
  static async callApi(
    page: Page,
    method: 'GET' | 'POST' | 'PUT' | 'DELETE',
    url: string,
    data?: any,
    token?: string
  ) {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    };

    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const options: any = {
      headers,
    };

    if (data && (method === 'POST' || method === 'PUT')) {
      options.data = data;
    }

    return await page.request[method.toLowerCase()](`http://localhost:8080${url}`, options);
  }
}
