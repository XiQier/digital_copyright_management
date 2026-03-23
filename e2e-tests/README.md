# 自动化测试快速开始

## 快速开始

### 1. 安装依赖

```bash
npm install
npx playwright install
```

### 2. 启动前后端服务

确保前后端服务已启动：
- 后端: http://localhost:8080 (项目目录: `server`)
- 前端: http://localhost:3000

**检查服务状态**:
```bash
# Windows
..\scripts\check-services.bat

# Linux/Mac
../scripts/check-services.sh
```

**启动服务**:
```bash
# 如果后端未启动
# Windows
..\scripts\start-backend.bat

# Linux/Mac
../scripts/start-backend.sh

# 如果前端未启动
# Windows
..\scripts\start-frontend.bat

# Linux/Mac
../scripts/start-frontend.sh

# 或者一次性启动所有服务
# Windows
..\scripts\start-dev.bat

# Linux/Mac
../scripts/start-dev.sh
```

### 3. 运行测试

```bash
# 运行所有测试
npm test

# UI 模式（推荐）
npm run test:ui

# 显示浏览器
npm run test:headed

# 调试模式
npm run test:debug
```

### 4. 查看报告

```bash
npm run report
```

## 测试用例

- `tests/auth.spec.ts` - 认证模块测试
- `tests/work.spec.ts` - 作品模块测试
- `tests/trade.spec.ts` - 交易模块测试

## 更多信息

查看完整文档: `../doc/前后端联调和自动化测试指南.md`
