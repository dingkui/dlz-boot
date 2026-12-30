# config — 基座自动配置

## 能力概述

引入[对应版本的 starter](../../README.md#选择-starter) 后，应用可使用 MVC、跨域、JSON、线程池和请求过滤等配置。数据库能力按需接入。

## 核心功能

### 1. MVC 配置 `DlzMvcConfiguration`

- **消息转换器**：移除默认 Jackson 和 StringHttpMessageConverter，替换为自定义配置
- **日期格式化**：统一 `yyyy-MM-dd`、`yyyy-MM-dd HH:mm:ss` 格式
- **枚举转换**：支持枚举 ↔ 字符串自动转换
- **参数解析器预留**：`addArgumentResolvers` 已预留扩展点

### 2. 跨域配置

`DlzMvcConfiguration` 中配置 CORS：

```java
registry.addMapping("/cors/**")
    .allowedOrigins("*")
    .allowedHeaders("*")
    .allowedMethods("*")
    .maxAge(3600)
    .allowCredentials(true);
```

### 3. DB 配置（可选）

按[数据库接入说明](db.md)添加 DLZ-DB starter 和 JDBC 依赖，并提供驱动和数据源配置。数据库相关功能包括

- 自动配置数据源
- 提供 DB 查询辅助封装
- 支持分页查询基础能力

### 4. 请求过滤 `config.filter`

- **TraceFilter**：生成 traceId，便于日志链路追踪
- **DlzRequestFilter**：通用请求处理
- **XssFilter/XssHtmlFilter**：XSS 攻击防护，过滤恶意脚本
- **DlzHttpServletRequestWrapper**：包装请求，支持多次读取 Body

### 5. 线程池配置 `DlzExecutorConfiguration`

提供异步任务执行器配置，支持：

- 自定义线程池参数
- 线程命名规范
- 拒绝策略配置

### 6. 可运行包装 `DlzRunnableWrapper`

包装 Runnable，自动传递线程上下文（如 traceId、用户信息）。

## 使用场景

- **新项目启动**：引入 DLZ Boot starter 后，MVC、跨域、JSON、过滤等自动就绪
- **统一日期格式**：避免不同接口日期格式不一致
- **接口安全**：XSS 过滤自动生效，无需每个接口处理
- **日志追踪**：TraceFilter 自动生成 traceId，贯穿请求链路
- **异步任务**：使用 DlzExecutorConfiguration 的线程池执行异步逻辑

## 关键类

| 类名 | 说明 |
|---|---|
| `DlzMvcConfiguration` | MVC 消息转换、日期格式、枚举转换、跨域 |
| `SpringDlzDbAutoConfiguration` | DLZ-DB 8 starter 提供的自动配置 |
| `DlzExecutorConfiguration` | 线程池配置 |
| `DlzRunnableWrapper` | Runnable 上下文包装 |
| `TraceFilter` | traceId 生成 |
| `DlzRequestFilter` | 通用请求过滤 |
| `XssHtmlFilter` | XSS 过滤 |
| `DlzHttpServletRequestWrapper` | 请求 Body 多次读取包装 |
| `RequestConfiguration` / `RequestProperties` | 请求配置属性 |
| `XssProperties` | XSS 配置属性 |

## 注意事项

- `DlzMvcConfiguration` 移除了默认 `AbstractJackson2HttpMessageConverter`，需要确认是否有自定义 Jackson Converter 补充注册
- XSS 过滤可能影响富文本提交场景，可通过配置白名单调整
