# 快速开始指南

## 当前状态

✅ **后端服务**: 已部署在 `server` 目录，运行在 http://localhost:8080  
✅ **前端服务**: 已启动，运行在 http://localhost:3000

## 快速操作

### 1. 检查服务状态

```bash
# Windows
scripts\check-services.bat

# Linux/Mac
./scripts/check-services.sh
```

### 2. 如果服务未运行，启动服务

**仅启动后端**:
```bash
# Windows
scripts\start-backend.bat

# Linux/Mac
./scripts/start-backend.sh
```

**仅启动前端**（后端已运行时）:
```bash
# Windows
scripts\start-frontend.bat

# Linux/Mac
./scripts/start-frontend.sh
```

**启动所有服务**:
```bash
# Windows
scripts\start-dev.bat

# Linux/Mac
./scripts/start-dev.sh
```

### 3. 运行自动化测试

```bash
# Windows
scripts\run-tests.bat

# Linux/Mac
cd e2e-tests
npm install  # 首次运行
npm test
```

## 访问地址

- **前端应用**: http://localhost:3000
- **后端 API**: http://localhost:8080
- **API 文档**: http://localhost:8080/doc.html

## 项目结构

```
qukuailian/
├── server/          # 后端项目（Spring Boot）
├── frontend/        # 前端项目（Vue 3 + Vite）
├── e2e-tests/       # 自动化测试（Playwright）
└── scripts/         # 启动脚本
```

## 更多信息

- 详细文档: `doc/前后端联调和自动化测试指南.md`
- 脚本说明: `scripts/README.md`
