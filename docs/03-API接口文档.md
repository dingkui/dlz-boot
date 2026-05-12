# DLZ.Boot API 接口文档

## 文档信息

- **项目名称**: DLZ.Boot 企业级应用开发框架
- **版本**: 6.6.2-SNAPSHOT
- **编写日期**: 2024年
- **文档状态**: 正式版

---

## 1. 接口概述

### 1.1 接口规范

#### 1.1.1 基础信息

- **协议**: HTTP/HTTPS
- **请求方式**: GET、POST、PUT、DELETE
- **数据格式**: JSON
- **字符编码**: UTF-8
- **接口前缀**: `/api`

#### 1.1.2 请求头

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| Content-Type | String | 是 | application/json |
| Authorization | String | 否 | Bearer {token} |
| Tenant-Id | String | 否 | 租户ID（多租户场景） |

#### 1.1.3 统一响应格式

**成功响应**:
```json
{
  "code": 200,
  "success": true,
  "data": {},
  "msg": "操作成功"
}
```

**失败响应**:
```json
{
  "code": 400,
  "success": false,
  "data": null,
  "msg": "操作失败"
}
```

**响应码说明**:

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权，需要登录 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

#### 1.1.4 分页响应格式

```json
{
  "code": 200,
  "success": true,
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "msg": "操作成功"
}
```

---

## 2. 认证授权接口

### 2.1 用户登录

**接口地址**: `POST /api/dlz-auth/oauth/token`

**接口说明**: 用户登录获取 Token

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| tenantId | String | 否 | 租户ID，默认 000000 |
| username | String | 是 | 用户账号 |
| password | String | 是 | 用户密码 |
| grant_type | String | 是 | 授权类型：password |
| scope | String | 是 | 授权范围：all |
| type | String | 否 | 用户类型：web/app |

**请求示例**:
```json
{
  "tenantId": "000000",
  "username": "admin",
  "password": "admin",
  "grant_type": "password",
  "scope": "all",
  "type": "web"
}
```

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "token_type": "bearer",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expires_in": 3600,
    "user_id": 1,
    "user_name": "admin",
    "real_name": "管理员",
    "avatar": "https://xxx.com/avatar.jpg",
    "role_id": "1",
    "role_name": "超级管理员",
    "tenant_id": "000000"
  },
  "msg": "操作成功"
}
```

### 2.2 刷新 Token

**接口地址**: `POST /api/dlz-auth/oauth/token`

**接口说明**: 使用 refresh_token 刷新 access_token

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| tenantId | String | 否 | 租户ID |
| refresh_token | String | 是 | 刷新令牌 |
| grant_type | String | 是 | 授权类型：refresh_token |

**请求示例**:
```json
{
  "tenantId": "000000",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "grant_type": "refresh_token"
}
```

### 2.3 退出登录

**接口地址**: `POST /api/dlz-auth/oauth/logout`

**接口说明**: 用户退出登录

**请求头**:
```
Authorization: Bearer {access_token}
```

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": null,
  "msg": "退出成功"
}
```

---

## 3. 用户管理接口

### 3.1 用户列表（分页）

**接口地址**: `GET /api/dlz-user/page`

**接口说明**: 分页查询用户列表

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| current | Integer | 否 | 当前页，默认 1 |
| size | Integer | 否 | 每页条数，默认 10 |
| account | String | 否 | 账号（模糊查询） |
| realName | String | 否 | 姓名（模糊查询） |
| deptId | Long | 否 | 部门ID |

**请求示例**:
```
GET /api/dlz-user/page?current=1&size=10&realName=张
```

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": {
    "records": [
      {
        "id": 1,
        "account": "admin",
        "name": "admin",
        "realName": "管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "sex": 1,
        "avatar": "https://xxx.com/avatar.jpg",
        "roleId": "1",
        "roleName": "超级管理员",
        "deptId": "1",
        "deptName": "总公司",
        "postId": "1",
        "postName": "董事长",
        "status": 1,
        "createTime": "2024-01-01 00:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "msg": "操作成功"
}
```

### 3.2 用户详情

**接口地址**: `GET /api/dlz-user/detail`

**接口说明**: 查询用户详细信息

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 用户ID |

**请求示例**:
```
GET /api/dlz-user/detail?id=1
```

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": {
    "id": 1,
    "account": "admin",
    "name": "admin",
    "realName": "管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "birthday": "1990-01-01",
    "sex": 1,
    "avatar": "https://xxx.com/avatar.jpg",
    "roleId": "1,2",
    "roleName": "超级管理员,普通用户",
    "deptId": "1,2",
    "deptName": "总公司,技术部",
    "postId": "1",
    "postName": "董事长",
    "status": 1,
    "createTime": "2024-01-01 00:00:00",
    "updateTime": "2024-01-01 00:00:00"
  },
  "msg": "操作成功"
}
```

### 3.3 新增用户

**接口地址**: `POST /api/dlz-user/submit`

**接口说明**: 新增用户

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| account | String | 是 | 账号 |
| password | String | 是 | 密码 |
| name | String | 是 | 昵称 |
| realName | String | 是 | 真实姓名 |
| email | String | 否 | 邮箱 |
| phone | String | 否 | 手机号 |
| sex | Integer | 否 | 性别（1-男，2-女） |
| birthday | String | 否 | 生日（yyyy-MM-dd） |
| roleId | String | 是 | 角色ID（多个用逗号分隔） |
| deptId | String | 是 | 部门ID（多个用逗号分隔） |
| postId | String | 否 | 岗位ID（多个用逗号分隔） |

**请求示例**:
```json
{
  "account": "zhangsan",
  "password": "123456",
  "name": "张三",
  "realName": "张三",
  "email": "zhangsan@example.com",
  "phone": "13800138001",
  "sex": 1,
  "roleId": "2",
  "deptId": "2"
}
```

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": null,
  "msg": "操作成功"
}
```

### 3.4 修改用户

**接口地址**: `POST /api/dlz-user/update`

**接口说明**: 修改用户信息

**请求参数**: 同新增用户，需额外传入 `id`

### 3.5 删除用户

**接口地址**: `POST /api/dlz-user/remove`

**接口说明**: 删除用户（逻辑删除）

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| ids | String | 是 | 用户ID（多个用逗号分隔） |

**请求示例**:
```json
{
  "ids": "1,2,3"
}
```

### 3.6 重置密码

**接口地址**: `POST /api/dlz-user/reset-password`

**接口说明**: 重置用户密码

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userIds | String | 是 | 用户ID（多个用逗号分隔） |

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": {
    "1": "123456",
    "2": "654321"
  },
  "msg": "操作成功"
}
```

---

## 4. 角色管理接口

### 4.1 角色列表

**接口地址**: `GET /api/dlz-system/role/list`

**接口说明**: 查询角色列表（树形结构）

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": [
    {
      "id": 1,
      "parentId": 0,
      "roleName": "超级管理员",
      "roleAlias": "administrator",
      "sort": 1,
      "children": [
        {
          "id": 2,
          "parentId": 1,
          "roleName": "普通管理员",
          "roleAlias": "admin",
          "sort": 2,
          "children": []
        }
      ]
    }
  ],
  "msg": "操作成功"
}
```

### 4.2 角色详情

**接口地址**: `GET /api/dlz-system/role/detail`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 角色ID |

### 4.3 新增/修改角色

**接口地址**: `POST /api/dlz-system/role/submit`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 否 | 角色ID（修改时必填） |
| parentId | Long | 否 | 父角色ID |
| roleName | String | 是 | 角色名称 |
| roleAlias | String | 是 | 角色别名 |
| sort | Integer | 否 | 排序号 |

### 4.4 删除角色

**接口地址**: `POST /api/dlz-system/role/remove`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| ids | String | 是 | 角色ID（多个用逗号分隔） |

### 4.5 角色授权

**接口地址**: `POST /api/dlz-system/role/grant`

**接口说明**: 为角色分配菜单权限

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| roleIds | String | 是 | 角色ID（多个用逗号分隔） |
| menuIds | String | 是 | 菜单ID（多个用逗号分隔） |
| dataScopeIds | String | 否 | 数据权限ID（多个用逗号分隔） |
| apiScopeIds | String | 否 | 接口权限ID（多个用逗号分隔） |

---

## 5. 菜单管理接口

### 5.1 菜单树

**接口地址**: `GET /api/dlz-system/menu/tree`

**接口说明**: 获取菜单树形结构

**响应示例**:
```json
{
  "code": 200,
  "success": true,
  "data": [
    {
      "id": 1,
      "parentId": 0,
      "code": "system",
      "name": "系统管理",
      "path": "/system",
      "source": "icon-system",
      "sort": 1,
      "category": 1,
      "children": [
        {
          "id": 2,
          "parentId": 1,
          "code": "user",
          "name": "用户管理",
          "path": "/system/user",
          "source": "icon-user",
          "sort": 1,
          "category": 1,
          "children": []
        }
      ]
    }
  ],
  "msg": "操作成功"
}
```

---

## 6. 附录

### 6.1 在线接口文档

系统集成了 Knife4j，提供在线接口文档和调试功能。

**访问地址**: `http://localhost/doc.html`

**功能特性**:
- 接口分组展示
- 在线调试
- 参数说明
- 响应示例
- 模型定义

### 6.2 接口调用示例

**JavaScript (Axios)**:
```javascript
// 登录
axios.post('/api/dlz-auth/oauth/token', {
  username: 'admin',
  password: 'admin',
  grant_type: 'password',
  scope: 'all'
}).then(res => {
  const token = res.data.data.access_token;
  // 保存 token
  localStorage.setItem('token', token);
});

// 查询用户列表
axios.get('/api/dlz-user/page', {
  params: { current: 1, size: 10 },
  headers: { 'Authorization': `Bearer ${token}` }
}).then(res => {
  console.log(res.data.data.records);
});
```

**Java (RestTemplate)**:
```java
// 登录
Map<String, String> loginParams = new HashMap<>();
loginParams.put("username", "admin");
loginParams.put("password", "admin");
loginParams.put("grant_type", "password");
loginParams.put("scope", "all");

R<TokenInfo> result = restTemplate.postForObject(
    "http://localhost/api/dlz-auth/oauth/token",
    loginParams,
    R.class
);
String token = result.getData().getAccessToken();

// 查询用户列表
HttpHeaders headers = new HttpHeaders();
headers.set("Authorization", "Bearer " + token);
HttpEntity<String> entity = new HttpEntity<>(headers);

ResponseEntity<R> response = restTemplate.exchange(
    "http://localhost/api/dlz-user/page?current=1&size=10",
    HttpMethod.GET,
    entity,
    R.class
);
```

---

**文档维护**: 开发团队  
**最后更新**: 2024年
