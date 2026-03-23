# 启动脚本说明

## 脚本列表

### 1. `start-dev.bat` / `start-dev.sh`
**完整启动脚本** - 自动检测并启动前后端服务
- 如果后端未运行，会自动启动后端
- 然后启动前端服务
- 适用于首次启动或重启整个环境

### 2. `start-backend.bat` / `start-backend.sh`
**仅启动后端服务**
- 启动 Spring Boot 后端服务
- 服务地址: http://localhost:8080
- API 文档: http://localhost:8080/doc.html

### 3. `start-frontend.bat` / `start-frontend.sh`
**仅启动前端服务**（后端已运行时使用）
- 启动 Vite 前端开发服务器
- 服务地址: http://localhost:3000
- 需要后端服务已运行在 localhost:8080

### 4. `run-tests.bat`
**运行自动化测试**
- 运行 Playwright E2E 测试
- 需要前后端服务都已启动

## 使用场景

### 场景 1: 首次启动
```bash
# Windows
scripts\start-dev.bat

# Linux/Mac
./scripts/start-dev.sh
```

### 场景 2: 后端已启动，只需启动前端
```bash
# Windows
scripts\start-frontend.bat

# Linux/Mac
./scripts/start-frontend.sh
```

### 场景 3: 只启动后端
```bash
# Windows
scripts\start-backend.bat

# Linux/Mac
./scripts/start-backend.sh
```

### 场景 4: 运行测试
```bash
# Windows
scripts\run-tests.bat
```

## 注意事项

1. **后端目录**: 项目使用 `server` 目录作为后端根目录（不是 `backend`）
2. **端口配置**:
   - 后端: http://localhost:8080
   - 前端: http://localhost:3000
3. **环境要求**:
   - JDK 17+ (后端)
   - Node.js 16+ (前端)
   - MySQL 8.0+ (数据库)
