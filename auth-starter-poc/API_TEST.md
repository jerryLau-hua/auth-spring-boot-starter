# Auth Starter POC API 测试文档

## 测试环境

- **Base URL**: `http://localhost:9090`
- **测试工具**: curl / Postman / REST Client

---

## 1. 登录获取 Token

### 请求

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

### cURL

```bash
curl -X POST http://localhost:9090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 响应

```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "role": "admin",
      "password": null
    }
  }
}
```

**保存 Token** 用于后续请求！

---

## 2. 获取当前用户信息

### 请求

```http
GET /api/users/me
Authorization: Bearer <your-token>
```

### cURL

```bash
curl -X GET http://localhost:9090/api/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### 响应

```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "role": "admin"
  }
}
```

---

## 3. 测试权限注解

### 3.1 查看用户列表（需要 user:view 权限）

**admin / user / guest 都有此权限**

```bash
# admin 用户
curl -X GET http://localhost:9090/api/users/list \
  -H "Authorization: Bearer <admin-token>"

# ✅ 成功
{
  "code": 200,
  "message": "成功",
  "data": "用户列表：[admin, user, guest]"
}
```

### 3.2 编辑用户（需要 user:edit 权限）

**只有 admin 和 user 有此权限，guest 没有**

```bash
# admin 用户
curl -X PUT http://localhost:9090/api/users/1 \
  -H "Authorization: Bearer <admin-token>"

# ✅ 成功

# guest 用户
curl -X PUT http://localhost:9090/api/users/1 \
  -H "Authorization: Bearer <guest-token>"

# ❌ 失败
{
  "code": 403,
  "message": "权限不足：需要权限 user:edit",
  "data": null
}
```

### 3.3 删除用户（需要 user:delete 权限）

**只有 admin 有此权限**

```bash
# admin 用户
curl -X DELETE http://localhost:9090/api/users/1 \
  -H "Authorization: Bearer <admin-token>"

# ✅ 成功

# user 用户
curl -X DELETE http://localhost:9090/api/users/1 \
  -H "Authorization: Bearer <user-token>"

# ❌ 失败
{
  "code": 403,
  "message": "权限不足：需要权限 user:delete",
  "data": null
}
```

---

## 4. 测试角色注解

### 4.1 管理员仪表盘（需要 admin 角色）

```bash
# admin 用户
curl -X GET http://localhost:9090/api/admin/dashboard \
  -H "Authorization: Bearer <admin-token>"

# ✅ 成功
{
  "code": 200,
  "message": "成功",
  "data": "管理员仪表盘数据"
}

# user 用户
curl -X GET http://localhost:9090/api/admin/dashboard \
  -H "Authorization: Bearer <user-token>"

# ❌ 失败
{
  "code": 403,
  "message": "权限不足：需要角色 admin",
  "data": null
}
```

---

## 5. 测试 Token 刷新

```bash
curl -X POST http://localhost:9090/api/auth/refresh-token \
  -H "Authorization: Bearer <your-token>"
```

### 响应

```json
{
  "code": 200,
  "message": "成功",
  "data": "eyJhbGciOiJIUzI1NiJ9..."  // 新的 Token
}
```

---

## 6. 测试未认证访问

```bash
# 不携带 Token 访问
curl -X GET http://localhost:9090/api/users/me

# 响应
{
  "code": 401,
  "message": "请先登录",
  "data": null
}
```

---

## 7. 测试 Token 过期

等待 Token 过期（1小时）或手动修改配置缩短过期时间：

```yaml
auth:
  jwt-expiration: 60000  # 1分钟
```

```bash
# 使用过期的 Token
curl -X GET http://localhost:9090/api/users/me \
  -H "Authorization: Bearer <expired-token>"

# 响应
{
  "code": 401,
  "message": "Token 无效或已过期",
  "data": null
}
```

---

## 8. 测试错误的 Token

```bash
curl -X GET http://localhost:9090/api/users/me \
  -H "Authorization: Bearer invalid-token"

# 响应
{
  "code": 401,
  "message": "Token 无效或已过期",
  "data": null
}
```

---

## 测试矩阵

| 接口                     | admin | user | guest | 未登录 |
| ------------------------ | ----- | ---- | ----- | ------ |
| GET /api/users/me        | ✅     | ✅    | ✅     | ❌      |
| GET /api/users/list      | ✅     | ✅    | ✅     | ❌      |
| PUT /api/users/{id}      | ✅     | ✅    | ❌     | ❌      |
| DELETE /api/users/{id}   | ✅     | ❌    | ❌     | ❌      |
| GET /api/admin/dashboard | ✅     | ❌    | ❌     | ❌      |
| GET /api/admin/system    | ✅     | ❌    | ❌     | ❌      |

---

## Postman Collection

可以导入以下 Postman Collection：

```json
{
  "info": {
    "name": "Auth Starter POC",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "登录",
      "request": {
        "method": "POST",
        "url": "http://localhost:9090/api/auth/login",
        "body": {
          "mode": "raw",
          "raw": "{\"username\":\"admin\",\"password\":\"admin123\"}"
        }
      }
    },
    {
      "name": "获取当前用户",
      "request": {
        "method": "GET",
        "url": "http://localhost:9090/api/users/me",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{token}}"
          }
        ]
      }
    }
  ]
}
```

---

## 预期日志输出

### 登录成功

```
INFO  - 登录请求: username=admin, ip=127.0.0.1
INFO  - 登录成功: userId=1, username=admin
INFO  - ======================== 登录成功 ========================
INFO  - 用户ID: 1
INFO  - IP地址: 127.0.0.1
INFO  - User-Agent: PostmanRuntime/7.32.2
INFO  - 登录时间: 2026-01-15T16:35:00
INFO  - ========================================================
```

### 权限检查失败

```
WARN  - 权限检查失败: userId=2, 需要权限=[user:delete], 用户权限=[user:view, user:edit]
```

---

## 总结

通过以上测试，可以验证：

✅ **基础功能**
- JWT Token 生成和校验
- 用户身份识别
- 自动拦截器

✅ **扩展功能**
- `@RequireRole` 角色验证
- `@RequirePermission` 权限验证
- 用户信息缓存
- Token 刷新
- 登录事件日志

✅ **安全功能**
- 密钥验证
- Token 掩码日志
- 详细异常处理
