# Auth Starter POC 项目

这是一个用于验证 **auth-spring-boot-starter** 的 POC (Proof of Concept) 项目。

## 项目结构

```
auth-starter-poc/
├── src/main/java/com/example/poc/
│   ├── AuthStarterPocApplication.java    # 启动类
│   ├── controller/
│   │   ├── AuthController.java           # 认证接口
│   │   ├── UserController.java           # 用户接口
│   │   └── AdminController.java          # 管理员接口
│   ├── service/
│   │   └── UserService.java              # 用户服务
│   ├── provider/
│   │   ├── UserRoleProviderImpl.java     # 角色权限提供者
│   │   └── UserInfoProviderImpl.java     # 用户信息提供者
│   ├── listener/
│   │   └── LoginEventListener.java       # 登录事件监听器
│   └── model/
│       ├── User.java                     # 用户实体
│       └── BaseResponse.java             # 响应封装
└── src/main/resources/
    └── application.yml                   # 配置文件
```

## 快速开始

### 1. 编译安装 Starter

```bash
cd ../auth-spring-boot-starter
mvn clean install
```

### 2. 启动 POC 项目

```bash
cd ../auth-starter-poc
mvn spring-boot:run
```

服务将在 `http://localhost:9090` 启动

### 3. 测试接口

参见 [API_TEST.md](API_TEST.md)

## 测试账号

| 用户名 | 密码     | 角色  | 权限                                             |
| ------ | -------- | ----- | ------------------------------------------------ |
| admin  | admin123 | admin | user:view, user:edit, user:delete, system:manage |
| user   | user123  | user  | user:view, user:edit                             |
| guest  | guest123 | guest | user:view                                        |

## 功能验证

### ✅ 基础功能

- [x] JWT Token 生成
- [x] Token 校验
- [x] ThreadLocal 用户信息管理
- [x] 自动拦截器配置

### ✅ 扩展功能

- [x] 权限注解 (`@RequireRole`, `@RequirePermission`)
- [x] 用户信息缓存
- [x] Token 刷新
- [x] 登录事件监听

### ✅ 安全功能

- [x] 密钥验证（启动时检查）
- [x] Token 日志掩码
- [x] 异常处理
- [x] 输入验证

## 配置说明

```yaml
auth:
  enabled: true                           # 启用认证
  jwt-secret: your-secret-key             # JWT 密钥
  jwt-expiration: 3600000                 # Token 过期时间（1小时）
  permission-enabled: true                # 启用权限检查
  user-cache-enabled: true                # 启用用户缓存
  login-log-enabled: true                 # 启用登录日志
```

## 日志输出

启动时会看到：

```
========================================
Auth Spring Boot Starter 自动配置已启用
拦截路径: [/api/**]
排除路径: [/api/auth/**, /api/public/**]
权限检查: 启用
用户缓存: 启用
JWT 密钥验证通过
========================================
认证拦截器已注册
权限拦截器已注册
```

登录成功时：

```
======================== 登录成功 ========================
用户ID: 1
IP地址: 127.0.0.1
User-Agent: PostmanRuntime/7.32.2
登录时间: 2026-01-15T16:35:00
========================================================
```

## 相关文档

- [API 测试文档](API_TEST.md)
- [Auth Starter README](../README.md)
- [Auth Starter 代码审查](../auth-spring-boot-starter/CODE_REVIEW.md)
