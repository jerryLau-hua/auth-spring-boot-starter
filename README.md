# Auth Spring Boot Starter

<div align="center">

**🔐 开箱即用的 JWT 认证 Spring Boot Starter**

让你从繁琐的认证代码中解放出来，专注于业务逻辑！

[![Version](https://img.shields.io/badge/version-1.0.1-blue.svg)](https://github.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

[快速开始](#-快速开始) • [功能特性](#-功能特性) • [完整文档](#-完整文档) • [流程图](auth-spring-boot-starter/流程图.md)

</div>

---

## 📖 简介

Auth Spring Boot Starter 是一个通用的 JWT 认证组件，提供完整的认证授权解决方案。通过 Spring Boot 自动配置机制，实现**零代码侵入**的认证功能集成。

### 为什么选择它？

- ✅ **零学习成本**：开箱即用，无需编写拦截器和工具类
- ✅ **灵活配置**：支持路径级别的认证控制和权限管理
- ✅ **声明式权限**：通过注解实现角色和权限控制
- ✅ **高扩展性**：提供多个扩展点，适应不同业务需求
- ✅ **生产就绪**：内置安全校验、日志记录、事件发布

---

## ✨ 功能特性

### 核心功能

| 功能                 | 说明                                           |
| -------------------- | ---------------------------------------------- |
| 🔑 **JWT Token 管理** | 生成、校验、刷新 JWT Token                     |
| 🛡️ **自动拦截器**     | 自动注册认证拦截器，无需手动配置               |
| 👤 **用户信息管理**   | ThreadLocal 存储，线程安全，自动清理           |
| 🌐 **IP 地址获取**    | 支持代理、负载均衡、CDN 等场景的真实 IP 获取   |
| ⚙️ **灵活配置**       | 支持自定义拦截路径、排除路径、Token 过期时间等 |
| 📊 **详细日志**       | 完整的认证流程日志，便于调试和审计             |

### 扩展功能

| 功能             | 说明                                                  |
| ---------------- | ----------------------------------------------------- |
| 🎯 **权限注解**   | `@RequireRole` 和 `@RequirePermission` 声明式权限控制 |
| 💾 **用户缓存**   | 自动缓存用户信息到 ThreadLocal，减少数据库查询        |
| 🔄 **Token 刷新** | 内置 Token 刷新机制，无缝续期                         |
| 📝 **登录日志**   | 发布登录事件，支持自定义监听器记录日志                |
| 🔌 **扩展接口**   | 提供 `UserInfoProvider` 和 `UserRoleProvider` 接口    |

---

## 🚀 快速开始

### 1. 编译安装

```bash
cd auth-spring-boot-starter
mvn clean install
```

### 2. 添加依赖

在你的项目 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.jerry</groupId>
    <artifactId>auth-spring-boot-starter</artifactId>
    <version>1.0.1</version>
</dependency>
```

### 3. 配置 application.yml

**最简配置（开发环境）：**

```yaml
auth:
  jwt-secret: your-256-bit-secret-key-please-change-in-production
  intercept-paths:
    - /api/**
  exclude-paths:
    - /api/auth/**
    - /api/public/**
```

**推荐配置（生产环境）：**

```yaml
auth:
  enabled: true
  jwt-secret: ${JWT_SECRET}  # 通过环境变量配置
  jwt-expiration: 86400000   # 1天（毫秒）
  
  # 拦截路径配置
  intercept-paths:
    - /api/v1/**
  exclude-paths:
    - /api/v1/auth/**
    - /api/v1/public/**
  
  # 扩展功能
  permission-enabled: true      # 启用权限检查
  user-cache-enabled: true      # 启用用户缓存
  login-log-enabled: true       # 启用登录日志
  detailed-error-message: false # 生产环境不暴露详细错误
```

### 4. 编写代码

#### 4.1 登录接口 - 生成 Token

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public BaseResponse<LoginResult> login(@RequestBody LoginRequest request,
                                           HttpServletRequest httpRequest) {
        // 获取客户端真实 IP（支持代理/CDN）
        String ip = IpUtil.getClientIp(httpRequest);
        log.info("登录请求: username={}, ip={}", request.getUsername(), ip);
        
        // 验证用户凭证
        User user = userService.validateCredentials(request.getUsername(), request.getPassword());
        
        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId());
        
        return ResultUtils.success(new LoginResult(token, user));
    }
}
```

#### 4.2 业务接口 - 获取当前用户

```java
@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    
    @GetMapping("/profile")
    public BaseResponse<UserProfile> getProfile() {
        // 从 ThreadLocal 获取当前用户 ID（拦截器已自动注入）
        Long userId = TokenHolder.getUserId();
        
        // 执行业务逻辑
        UserProfile profile = userService.getProfile(userId);
        
        return ResultUtils.success(profile);
    }
    
    @PostMapping("/update")
    public BaseResponse<Void> updateProfile(@RequestBody UserProfile profile) {
        Long userId = TokenHolder.getUserId();
        userService.updateProfile(userId, profile);
        return ResultUtils.success(null);
    }
}
```

### 5. 启动验证

启动应用后，查看控制台日志：

```
========================================
Auth Spring Boot Starter 自动配置已启用
拦截路径: [/api/v1/**]
排除路径: [/api/v1/auth/**, /api/v1/public/**]
权限检查: 启用
用户缓存: 启用
JWT 密钥验证通过
========================================
认证拦截器已注册
权限拦截器已注册
```

**就这么简单！** 不需要编写任何拦截器、工具类代码！🎉

---

## 📚 完整文档

### 核心组件说明

| 组件                    | 说明                                                                 |
| ----------------------- | -------------------------------------------------------------------- |
| `AuthAutoConfiguration` | Spring Boot 自动配置类，启动时自动注册所有组件                       |
| `AuthInterceptor`       | 认证拦截器，校验 JWT Token 并提取用户信息                            |
| `PermissionInterceptor` | 权限拦截器，检查方法上的 `@RequireRole` 和 `@RequirePermission` 注解 |
| `JwtUtil`               | JWT 工具类，提供 Token 生成、解析、验证、刷新等功能                  |
| `TokenHolder`           | ThreadLocal 用户信息持有者，线程安全的用户信息存储                   |
| `IpUtil`                | IP 地址工具类，获取客户端真实 IP，支持代理/负载均衡/CDN              |
| `AuthProperties`        | 配置属性类，绑定 `auth.*` 配置项                                     |

详细的代码逻辑和执行流程请查看 **[流程图文档](auth-spring-boot-starter/流程图.md)**。

---

## 🔐 扩展功能详解

### 1. 权限注解系统

启用权限检查后，可以使用注解控制接口访问：

#### 1.1 启用权限检查

**步骤 1：配置**

```yaml
auth:
  permission-enabled: true
```

**步骤 2：实现 UserRoleProvider 接口**

```java
@Component
public class MyUserRoleProvider implements UserRoleProvider {
    
    @Autowired
    private UserService userService;
    
    @Override
    public List<String> getUserRoles(Long userId) {
        // 从数据库查询用户角色
        return userService.getUserRoles(userId);
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        // 从数据库查询用户权限
        return userService.getUserPermissions(userId);
    }
}
```

#### 1.2 使用注解

```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    // 需要 admin 角色
    @RequireRole("admin")
    @GetMapping("/dashboard")
    public BaseResponse<Dashboard> getDashboard() {
        return ResultUtils.success(dashboardService.getData());
    }
    
    // 需要 admin 或 manager 角色（任意一个）
    @RequireRole(value = {"admin", "manager"}, logical = Logical.OR)
    @GetMapping("/reports")
    public BaseResponse<List<Report>> getReports() {
        return ResultUtils.success(reportService.getAll());
    }
    
    // 需要 user:edit 权限
    @RequirePermission("user:edit")
    @PutMapping("/users/{id}")
    public BaseResponse<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResultUtils.success(userService.update(id, user));
    }
    
    // 需要 user:create 和 user:edit 权限（同时拥有）
    @RequirePermission(value = {"user:create", "user:edit"}, logical = Logical.AND)
    @PostMapping("/users")
    public BaseResponse<User> createUser(@RequestBody User user) {
        return ResultUtils.success(userService.create(user));
    }
}

// 类级别注解（整个 Controller 都需要 admin 角色）
@RestController
@RequireRole("admin")
@RequestMapping("/api/system")
public class SystemController {
    // 所有方法都需要 admin 角色
}
```

---

### 2. 用户信息缓存

启用用户缓存后，每次请求只查询一次数据库，用户信息自动缓存到 ThreadLocal。

#### 2.1 启用用户缓存

**步骤 1：配置**

```yaml
auth:
  user-cache-enabled: true
```

**步骤 2：实现 UserInfoProvider 接口**

```java
@Component
public class MyUserInfoProvider implements UserInfoProvider {
    
    @Autowired
    private UserService userService;
    
    @Override
    public Object getUserInfo(Long userId) {
        // 从数据库查询用户信息
        return userService.getById(userId);
    }
}
```

#### 2.2 使用缓存

```java
@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    
    @GetMapping("/me")
    public BaseResponse<User> getCurrentUser() {
        // 从 ThreadLocal 获取缓存的用户信息（无需查询数据库）
        User user = TokenHolder.getUser();
        return ResultUtils.success(user);
    }
    
    @GetMapping("/profile")
    public BaseResponse<UserProfile> getProfile() {
        // 也可以只获取 userId，然后根据需要查询
        Long userId = TokenHolder.getUserId();
        
        // 如果需要用户信息，推荐直接使用缓存
        User user = TokenHolder.getUser();
        UserProfile profile = new UserProfile(user);
        
        return ResultUtils.success(profile);
    }
}
```

**优势**：
- ✅ 每次请求只查询一次数据库
- ✅ 自动注入，无需手动查询
- ✅ 减少重复查询，提升性能
- ✅ 请求结束后自动清理，防止内存泄漏

---

### 3. Token 刷新

提供 Token 刷新功能，避免用户频繁重新登录。

#### 3.1 后端实现

```java
@PostMapping("/refresh-token")
public BaseResponse<String> refreshToken(@RequestHeader("Authorization") String authHeader) {
    try {
        // 提取旧 Token
        String oldToken = jwtUtil.extractTokenFromHeader(authHeader, "Bearer ");
        
        // 刷新 Token（生成新 Token，保留原有信息）
        String newToken = jwtUtil.refreshToken(oldToken);
        
        return ResultUtils.success(newToken);
    } catch (TokenException e) {
        return ResultUtils.error(401, "Token 刷新失败");
    }
}
```

#### 3.2 前端自动刷新示例

```javascript
// Axios 响应拦截器
axios.interceptors.response.use(async (response) => {
  const token = localStorage.getItem('token');
  
  if (token) {
    // 解析 Token 过期时间
    const payload = JSON.parse(atob(token.split('.')[1]));
    const expiryTime = payload.exp * 1000;
    
    // 如果即将过期（剩余时间 < 1 天），自动刷新
    if (expiryTime - Date.now() < 24 * 60 * 60 * 1000) {
      const { data } = await axios.post('/api/auth/refresh-token');
      localStorage.setItem('token', data.data);
    }
  }
  
  return response;
});
```

---

### 4. 登录日志

发布登录事件，支持记录登录日志、风控检测等。

#### 4.1 启用登录日志

**步骤 1：配置**

```yaml
auth:
  login-log-enabled: true
```

**步骤 2：实现事件监听器**

```java
@Component
@Slf4j
public class LoginEventListener {
    
    @Autowired
    private LoginLogService loginLogService;
    
    @EventListener
    public void handleLoginEvent(LoginEvent event) {
        if (event.isSuccess()) {
            // 登录成功
            log.info("用户登录成功: userId={}, ip={}, userAgent={}", 
                event.getUserId(), event.getIp(), event.getUserAgent());
            
            // 保存到数据库
            loginLogService.saveSuccessLog(
                event.getUserId(), 
                event.getIp(), 
                event.getUserAgent(), 
                event.getTimestamp()
            );
        } else {
            // 登录失败
            log.warn("用户登录失败: ip={}, message={}", 
                event.getIp(), event.getMessage());
            
            // 保存失败记录，用于风控
            loginLogService.saveFailureLog(
                event.getIp(), 
                event.getUserAgent(), 
                event.getMessage(), 
                event.getTimestamp()
            );
            
            // 检查是否需要锁定 IP
            if (loginLogService.getFailureCount(event.getIp()) > 5) {
                log.error("IP {} 登录失败次数过多，建议封禁", event.getIp());
            }
        }
    }
}
```

**步骤 3：在登录接口发布事件**

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private LoginEventPublisher loginEventPublisher;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public BaseResponse<LoginResult> login(@RequestBody LoginRequest request, 
                                           HttpServletRequest httpRequest) {
        // 使用 IpUtil 获取真实 IP（支持代理/CDN）
        String ip = IpUtil.getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        try {
            // 验证用户
            User user = userService.validateCredentials(request.getUsername(), request.getPassword());
            String token = jwtUtil.generateToken(user.getId());
            
            // 发布登录成功事件
            loginEventPublisher.publishLoginSuccess(user.getId(), ip, userAgent);
            
            return ResultUtils.success(new LoginResult(token, user));
        } catch (Exception e) {
            // 发布登录失败事件
            loginEventPublisher.publishLoginFailure(ip, userAgent, e.getMessage());
            
            return ResultUtils.error(401, "登录失败");
        }
    }
}
```

---

## 🔧 配置项详解

### 完整配置清单

```yaml
auth:
  # ========== 基础配置 ==========
  enabled: true                    # 是否启用认证模块（默认 true）
  jwt-secret: your-secret-key      # JWT 密钥（至少 32 位，生产环境必须修改）
  jwt-expiration: 604800000        # Token 过期时间（毫秒，默认 7 天）
  token-header: Authorization      # Token Header 名称
  token-prefix: "Bearer "          # Token 前缀
  detailed-error-message: true     # 是否返回详细错误（生产环境建议 false）
  
  # ========== 路径配置 ==========
  intercept-paths:                 # 需要拦截的路径（需要登录）
    - /**                          # 默认拦截所有路径
  exclude-paths:                   # 排除的路径（不需要登录）
    - /auth/**
    - /public/**
    - /error
  
  # ========== 扩展功能 ==========
  permission-enabled: false        # 是否启用权限检查（需要实现 UserRoleProvider）
  user-cache-enabled: false        # 是否启用用户信息缓存（需要实现 UserInfoProvider）
  login-log-enabled: false         # 是否启用登录日志（需要实现 LoginEventListener）
```

### 配置项说明

| 配置项                        | 类型    | 默认值            | 必填   | 说明                               |
| ----------------------------- | ------- | ----------------- | ------ | ---------------------------------- |
| `auth.enabled`                | Boolean | `true`            | 否     | 是否启用认证模块                   |
| `auth.jwt-secret`             | String  | 默认密钥          | **是** | JWT 签名密钥，**生产环境必须修改** |
| `auth.jwt-expiration`         | Long    | `604800000`       | 否     | Token 过期时间（毫秒），默认 7 天  |
| `auth.intercept-paths`        | List    | `["/**"]`         | 否     | 需要认证的路径模式                 |
| `auth.exclude-paths`          | List    | 见配置            | 否     | 不需要认证的路径模式               |
| `auth.token-header`           | String  | `"Authorization"` | 否     | Token Header 名称                  |
| `auth.token-prefix`           | String  | `"Bearer "`       | 否     | Token 前缀                         |
| `auth.detailed-error-message` | Boolean | `true`            | 否     | 是否返回详细错误信息               |
| `auth.permission-enabled`     | Boolean | `false`           | 否     | 是否启用权限检查                   |
| `auth.user-cache-enabled`     | Boolean | `false`           | 否     | 是否启用用户缓存                   |
| `auth.login-log-enabled`      | Boolean | `false`           | 否     | 是否启用登录日志                   |

---

## 🌐 前端集成

### JavaScript / TypeScript 示例

```javascript
// ========== 登录获取 Token ==========
async function login(username, password) {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password })
  });
  
  const result = await response.json();
  
  if (result.code === 200) {
    // 保存 Token
    localStorage.setItem('token', result.data.token);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// ========== 携带 Token 请求接口 ==========
async function getUserProfile() {
  const token = localStorage.getItem('token');
  
  const response = await fetch('/api/v1/user/profile', {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  return await response.json();
}

// ========== Axios 拦截器配置 ==========
import axios from 'axios';

// 请求拦截器 - 自动添加 Token
axios.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 响应拦截器 - 处理 401 错误
axios.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token 失效，跳转登录页
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

---

## 💡 最佳实践

### 1. 安全配置建议

#### 生产环境配置

```yaml
auth:
  jwt-secret: ${JWT_SECRET}      # 必须通过环境变量配置
  jwt-expiration: 86400000       # 缩短为 1 天
  detailed-error-message: false  # 不暴露详细错误
  permission-enabled: true       # 启用权限检查
  login-log-enabled: true        # 启用登录日志
```

#### 密钥管理

**生成安全的密钥：**

```bash
# 生成 256 位随机密钥
openssl rand -base64 32
```

**通过环境变量配置：**

```bash
# Linux / macOS
export JWT_SECRET=your-very-secure-256-bit-secret-key

# Windows (PowerShell)
$env:JWT_SECRET="your-very-secure-256-bit-secret-key"
```

### 2. 性能优化建议

#### 启用用户和角色权限缓存

```java
@Component
public class CachedUserRoleProvider implements UserRoleProvider {
    
    @Autowired
    private RedisTemplate<String, List<String>> redisTemplate;
    
    @Autowired
    private UserService userService;
    
    @Override
    public List<String> getUserRoles(Long userId) {
        String cacheKey = "user:roles:" + userId;
        
        // 先从 Redis 获取
        List<String> roles = redisTemplate.opsForValue().get(cacheKey);
        if (roles != null) {
            return roles;
        }
        
        // 缓存 miss，查询数据库
        roles = userService.getUserRoles(userId);
        
        // 写入缓存（1 小时过期）
        redisTemplate.opsForValue().set(cacheKey, roles, 1, TimeUnit.HOURS);
        
        return roles;
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        // 同理实现权限缓存
        // ...
    }
}
```

### 3. 权限设计建议

#### 角色（Role）- 粗粒度

```
admin          - 管理员
manager        - 经理
user           - 普通用户
guest          - 访客
```

#### 权限（Permission）- 细粒度

```
user:view      - 查看用户
user:create    - 创建用户
user:edit      - 编辑用户
user:delete    - 删除用户
order:create   - 创建订单
order:cancel   - 取消订单
```

---

## 📊 API 文档

### JwtUtil API

| 方法                                         | 参数                                                | 返回值    | 说明                   |
| -------------------------------------------- | --------------------------------------------------- | --------- | ---------------------- |
| `generateToken(userId)`                      | `Long userId`                                       | `String`  | 生成 JWT Token         |
| `generateToken(userId, extraClaims)`         | `Long userId`<br/>`Map<String, Object> extraClaims` | `String`  | 生成带额外信息的 Token |
| `getUserIdFromToken(token)`                  | `String token`                                      | `Long`    | 从 Token 解析用户 ID   |
| `getClaimFromToken(token, claimName)`        | `String token`<br/>`String claimName`               | `Object`  | 获取指定的 Claim       |
| `validateToken(token)`                       | `String token`                                      | `boolean` | 校验 Token 是否有效    |
| `refreshToken(token)`                        | `String token`                                      | `String`  | 刷新 Token             |
| `extractTokenFromHeader(authHeader, prefix)` | `String authHeader`<br/>`String prefix`             | `String`  | 从 Header 提取 Token   |

### TokenHolder API

| 方法                | 参数          | 返回值  | 说明                               |
| ------------------- | ------------- | ------- | ---------------------------------- |
| `setUserId(userId)` | `Long userId` | `void`  | 设置当前用户 ID                    |
| `getUserId()`       | -             | `Long`  | 获取当前用户 ID                    |
| `setUser(user)`     | `Object user` | `void`  | 设置当前用户信息                   |
| `getUser()`         | -             | `<T> T` | 获取当前用户信息                   |
| `clear()`           | -             | `void`  | 清除 ThreadLocal（拦截器自动调用） |

### IpUtil API

| 方法                           | 参数                 | 返回值    | 说明                                               |
| ------------------------------ | -------------------- | --------- | -------------------------------------------------- |
| `getClientIp(request)`         | `HttpServletRequest` | `String`  | 获取客户端真实 IP（支持代理/CDN）                  |
| `isInternalIp(ip)`             | `String ip`          | `boolean` | 判断是否为内网 IP                                  |
| `getIpType(ip)`                | `String ip`          | `String`  | 获取 IP 类型（内网/外网/未知）                     |
| `getClientIpWithType(request)` | `HttpServletRequest` | `String`  | 获取客户端 IP 并附带类型信息（如：1.2.3.4 [外网]） |

**支持的代理头**：
- `X-Forwarded-For`（Nginx/Apache）
- `X-Real-IP`（Nginx）
- `CF-Connecting-IP`（Cloudflare CDN）
- `Proxy-Client-IP`（Apache）
- `WL-Proxy-Client-IP`（WebLogic）
- `HTTP_CLIENT_IP`、`HTTP_X_FORWARDED_FOR`
- `RemoteAddr`（直连）

**使用示例**：

```java
@PostMapping("/login")
public BaseResponse<LoginResult> login(@RequestBody LoginRequest request,
                                       HttpServletRequest httpRequest) {
    // 获取客户端真实 IP
    String ip = IpUtil.getClientIp(httpRequest);
    
    // 或者获取 IP + 类型信息
    String ipWithType = IpUtil.getClientIpWithType(httpRequest); // "1.2.3.4 [外网]"
    
    // 判断是否为内网 IP
    boolean isInternal = IpUtil.isInternalIp(ip);
    
    log.info("登录请求: ip={}, 类型={}", ip, isInternal ? "内网" : "外网");
    
    // 业务逻辑...
}
```


---

## ❓ 常见问题

### Q: 如何禁用认证模块？

A: 在 `application.yml` 中设置：

```yaml
auth:
  enabled: false
```

### Q: 如何自定义 Token Header？

A: 修改配置：

```yaml
auth:
  token-header: X-Auth-Token
  token-prefix: "Token "
```

前端请求示例：

```javascript
headers: {
  'X-Auth-Token': 'Token your-jwt-token'
}
```

### Q: ThreadLocal 会导致内存泄漏吗？

A: 不会。拦截器的 `afterCompletion` 方法会在每次请求结束后自动清理 ThreadLocal。

### Q: 权限注解和拦截器的执行顺序？

A: 执行顺序如下：

1. **AuthInterceptor**（Order=1）：认证拦截器，校验 Token
2. **PermissionInterceptor**（Order=2）：权限拦截器，检查角色/权限

先认证后鉴权，确保安全。

### Q: 如何在生成 Token 时添加自定义信息？

A: 使用 `generateToken` 的重载方法：

```java
Map<String, Object> extraClaims = new HashMap<>();
extraClaims.put("username", user.getUsername());
extraClaims.put("email", user.getEmail());

String token = jwtUtil.generateToken(user.getId(), extraClaims);
```

获取自定义信息：

```java
String username = (String) jwtUtil.getClaimFromToken(token, "username");
```

### Q: 如何实现 Token 黑名单（退出登录）？

A: 可以使用 Redis 实现 Token 黑名单：

```java
@Service
public class TokenBlacklistService {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 将 Token 加入黑名单
    public void addToBlacklist(String token) {
        // 获取 Token 剩余有效期
        long expiration = jwtUtil.getExpirationFromToken(token);
        long ttl = expiration - System.currentTimeMillis();
        
        if (ttl > 0) {
            redisTemplate.opsForValue().set(
                "token:blacklist:" + token, 
                "1", 
                ttl, 
                TimeUnit.MILLISECONDS
            );
        }
    }
    
    // 检查 Token 是否在黑名单中
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(
            redisTemplate.hasKey("token:blacklist:" + token)
        );
    }
}
```

在拦截器中检查：

```java
// 自定义拦截器，继承 AuthInterceptor
@Override
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    // 先调用父类方法进行认证
    boolean result = super.preHandle(request, response, handler);
    
    if (result) {
        // 获取 Token
        String token = jwtUtil.extractTokenFromHeader(
            request.getHeader("Authorization"), 
            "Bearer "
        );
        
        // 检查是否在黑名单中
        if (tokenBlacklistService.isBlacklisted(token)) {
            sendErrorResponse(response, 401, "Token 已失效");
            return false;
        }
    }
    
    return result;
}
```

---

## 📦 工作原理

详细的代码逻辑和执行流程图请查看 **[流程图文档](auth-spring-boot-starter/流程图.md)**。

### 简要流程

```
客户端请求 (携带 Token)
   ↓
AuthInterceptor (认证拦截器)
   ├─ 提取 Authorization Header
   ├─ 校验 Token 签名和过期时间
   ├─ 解析用户 ID
   ├─ 查询并缓存用户信息（可选）
   └─ 存入 ThreadLocal
   ↓
PermissionInterceptor (权限拦截器，可选)
   ├─ 检查 @RequireRole 注解
   └─ 检查 @RequirePermission 注解
   ↓
Controller (业务处理)
   ├─ TokenHolder.getUserId()
   ├─ TokenHolder.getUser()
   └─ 执行业务逻辑
   ↓
返回响应
   ↓
AfterCompletion (清理 ThreadLocal)
```

---

## 🔄 版本更新

### v1.0.1 (2026-01-16)

- ✅ 完善文档和流程图
- ✅ 优化 JWT 密钥验证逻辑
- ✅ 增强日志输出

### v1.0.0 (2026-01-15)

- 🎉 首次发布
- ✅ JWT Token 生成和校验
- ✅ 自动拦截器配置
- ✅ ThreadLocal 用户信息管理
- ✅ 权限注解系统
- ✅ 用户缓存机制
- ✅ 登录事件发布

---

## 📝 许可证

MIT License

---

## 👨‍💻 作者

Jerry Auth Team

---

## 🎉 总结

Auth Spring Boot Starter 提供了：

- ✅ **完整的认证授权体系**：JWT Token + 权限注解
- ✅ **零代码侵入**：Spring Boot 自动配置，无需手动编写拦截器
- ✅ **声明式权限控制**：通过注解实现角色和权限管理
- ✅ **高性能用户缓存**：ThreadLocal 缓存，减少数据库查询
- ✅ **灵活的扩展机制**：多个扩展点，适应不同业务场景
- ✅ **生产级别的安全特性**：密钥验证、日志记录、事件发布

**现在就开始使用，让认证变得简单！** 🚀

---

<div align="center">

**[⬆ 回到顶部](#auth-spring-boot-starter)**

</div>
