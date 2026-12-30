# web — Web 层基础能力

## 能力概述

提供 Web 开发的基础支撑能力，包括控制器基类、通用过滤器、拦截器、参数解析器和 Web 工具类。减少业务 Controller 的重复代码。

## 核心功能

### 1. BaseController

所有业务 Controller 的基类，封装：

- **分页查询**：统一处理分页参数和分页结果
- **DB 操作辅助**：简化常见 CRUD 调用
- **统一返回**：内置 `R.success()`、`R.fail()` 快捷方法
- **请求获取**：`getRequest()`、`getResponse()` 快捷访问

```java
@RestController
public class UserController extends BaseController {
    @GetMapping("/list")
    public R<Page<User>> list(Query query) {
        return R.data(pageQuery(User.class, query));
    }
}
```

### 2. Web 工具类

`WebUtil` 提供：

- `getRequest()` / `getResponse()`：获取当前请求/响应
- `getIp()`：获取客户端真实 IP
- `getParam()`：快捷参数获取
- `renderJson()`：直接输出 JSON

### 3. 过滤器与拦截器

Web 层与 `config.filter` 配合，提供：

- 请求日志记录
- 请求参数预处理
- 认证拦截（TokenInterceptor 实际在 auth 包）

### 4. 全局异常处理

结合 `error` 包，Web 层统一捕获异常并返回标准化 `R<T>` 响应。

### 5. 跨域支持

`DlzMvcConfiguration` 提供 CORS 配置，Web 层直接受益。

## 使用场景

- **业务 Controller 继承**：使用 `BaseController` 减少样板代码
- **获取当前请求**：任意位置 `WebUtil.getRequest()` 获取 HttpServletRequest
- **输出纯 JSON**：绕过 Spring 返回值包装，直接 `renderJson()` 输出
- **IP 获取**：记录访问日志、防刷、限流时获取真实客户端 IP

## 关键类

| 类名 | 说明 |
|---|---|
| `BaseController` | 控制器基类，封装分页、DB、统一返回 |
| `WebUtil` | Web/Servlet 工具类 |

## 扩展建议

- 后续可增加 `PageController` 专门处理分页场景
- 可增加 `TenantController` 基类，自动注入租户上下文
- 可增加 `BaseEntityController` 基类，封装单表 CRUD
