# context — 请求级上下文

## 能力概述

提供跨层传递请求级信息的能力，避免将 traceId、用户 ID、租户 ID 等通用信息通过方法签名层层透传。基于 ThreadLocal 实现，确保线程安全。

## 核心功能

### 1. 请求上下文 `RequestContext`

保存当前请求的通用信息：

- `traceId`：请求链路追踪 ID
- `requestUri`：请求地址
- `clientIp`：客户端 IP
- `startTime`：请求开始时间

通过 `RequestContextHolder` 存取：

```java
String traceId = RequestContextHolder.getTraceId();
```

### 2. 用户上下文 `UserContext`

保存当前登录用户关键信息：

- `userId`：用户 ID
- `username`：用户名
- `tenantId`：租户 ID

通过 `UserContextHolder` 存取：

```java
Long userId = UserContextHolder.getUserId();
```

### 3. 租户上下文 `TenantContext`（预留）

多租户场景下保存当前租户标识，用于数据隔离。

### 4. ThreadLocal 管理

所有上下文基于 `InheritableThreadLocal` 或 `TransmittableThreadLocal`，支持：

- 子线程继承父线程上下文（异步任务场景）
- 请求结束后自动清理，防止内存泄漏

## 使用场景

- **日志追踪**：在任意位置获取 traceId，写入日志，便于链路追踪
- **获取当前用户**：Service 层无需传参，直接获取当前用户 ID
- **多租户隔离**：DAO 层自动拼接租户条件，无需每个 SQL 手动加租户过滤
- **审计字段自动填充**：创建人、修改人自动从 UserContext 获取
- **异步任务**：异步线程中仍然能获取 traceId 和用户信息

## 关键类

| 类名 | 说明 |
|---|---|
| `RequestContext` | 请求上下文 |
| `RequestContextHolder` | 请求上下文 Holder |
| `UserContext` | 用户上下文 |
| `UserContextHolder` | 用户上下文 Holder |
| `TenantContext` | 租户上下文（预留） |

## 注意事项

- 请求结束后必须清理 ThreadLocal，防止线程池复用时数据污染
- 建议在 Filter 或 Interceptor 的 `finally` 块中调用 `Holder.clear()`
- 异步任务使用线程池时，需要确保上下文正确传递
