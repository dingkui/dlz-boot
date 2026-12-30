# DLZ Boot Base 模块文档

## 总览

Base 指 starter 提供的基础能力。Spring Boot 3 和 4 分别使用 `dlz-boot3-starter` 和 `dlz-boot4-starter`，两者共用 [core/web/src](../../core/web/src) 中的源码。

它为业务 Boot 项目提供通用能力、标准约定、基础配置和可复用组件，同时通过抽象层预留扩展点，让具体业务实现（如认证逻辑）可以下沉到上层业务模块。

## 定位

- **基座**：提供所有 Boot 项目都会依赖的基础运行能力
- **标准**：统一 JSON、日志、异常、响应模型等工程约定
- **抽象**：默认使用服务端会话认证，宿主可自定义认证实现或引入同版本的 SYS 应用
- **复用**：文件上传、Excel 导入导出、日志切面、通用工具等开箱即用

## 模块结构

```text
com.dlz.boot.base
├── api         统一 API 响应模型
├── auth        认证安全基础能力
├── config      基座自动配置
├── constant    全局常量
├── context     请求级上下文
├── convert     类型转换器
├── db          数据库基础能力
├── dto         标准 DTO
├── error       异常与错误处理
├── excel       Excel 导入导出
├── file        文件上传下载
├── json        JSON 标准定制
├── launch      启动扩展
├── log         日志基础能力
├── support     内部支撑
├── util        通用工具
├── validation  参数校验增强
└── web         Web 层基础能力
```

此外，`com.dlz.boot` 下还有两个顶级包同属 base 模块、随 starter 自动装配：

- `com.dlz.boot.cache`：内存缓存默认后端、可切换 Redis 后端、缓存注解切面
- `com.dlz.boot.redis`：`@EnableRedisQueue`、Redis 队列 Provider 注册、延迟投递与定时器装配（底层实现需引入 `top.dlzio:dlz-redis`）

## 各板块速览

| 板块 | 核心能力 | 典型使用场景 |
|---|---|---|
| api | 统一返回 `R<T>`、结果码 | Controller 统一返回格式 |
| cache | `ICache` 注入、默认内存缓存、切 Redis、缓存注解 | 本地缓存、分布式缓存共享、方法结果缓存 |
| auth | Token 拦截、当前用户、权限注解 | 接口鉴权、获取登录用户 |
| config | MVC、跨域、DB、JSON、Filter 配置 | 项目启动自动加载 |
| context | 请求上下文、用户上下文、租户上下文 | 跨层传递 traceId、用户信息 |
| convert | 枚举 ↔ 字符串转换 | 接口参数枚举自动转换 |
| db | DB 配置、查询辅助 | 数据库初始化配置 |
| dto | 分页查询、通用请求/响应 | 接口入参标准化 |
| error | 异常体系、全局异常处理 | 统一错误响应、业务异常 |
| excel | Excel 导入导出 | 数据批量导入、报表导出 |
| file | 文件上传下载 | 附件上传、图片处理 |
| json | Jackson 定制、序列化器 | Long 精度、null 处理 |
| launch | 启动信息、Banner | 启动日志、环境信息 |
| log | 操作日志注解、切面、事件 | 自动记录接口出入参 |
| redis | `@EnableRedisQueue`、队列生产/消费、延迟投递与定时器 | 异步任务、延时消息、轻量调度 |
| support | Bean 辅助、SPI、Holder | 内部框架支撑 |
| util | 加密、编码、字符串、反射等 | 通用工具调用 |
| validation | 自定义校验注解 | 参数校验增强 |
| web | BaseController、Filter、Interceptor | Web 开发基础支撑 |

## 文档索引

- [api.md](api.md) — 统一 API 响应
- [auth.md](auth.md) — 认证安全
- [cache.md](cache.md) — 缓存能力（内存默认、切换 Redis 与缓存注解）
- [config.md](config.md) — 基座配置
- [constant.md](constant.md) — 全局常量
- [context.md](context.md) — 请求上下文
- [convert.md](convert.md) — 类型转换
- [db.md](db.md) — 数据库能力
- [dto.md](dto.md) — 标准 DTO
- [error.md](error.md) — 异常处理
- [excel.md](excel.md) — Excel 能力
- [file.md](file.md) — 文件能力
- [json.md](json.md) — JSON 定制
- [launch.md](launch.md) — 启动扩展
- [log.md](log.md) — 日志能力
- [redis.md](redis.md) — Redis 队列、延迟投递与轻量定时器
- [support.md](support.md) — 内部支撑
- [util.md](util.md) — 通用工具
- [validation.md](validation.md) — 参数校验
- [web.md](web.md) — Web 基础

## 依赖关系

```text
业务项目（以 Spring Boot 3 为例）
├── dlz-boot3-starter
│   ├── dlz-boot-core
│   ├── dlz-kit
│   └── Spring Boot（Spring MVC、Jackson、Validation 等）
└── dlz-boot-app-sys（按需添加）
    ├── dlz-boot3-starter
    ├── dlz-db-spring-boot-starter
    └── spring-boot-starter-jdbc
```

## 使用方式

以 Spring Boot 3 为例，在[业务项目](../../README.md#业务应用接入)的 `pom.xml` 中声明以下依赖。Boot 4 请查看[版本对照表](../../README.md#选择-starter)。

```xml
<dependency>
    <groupId>top.dlzio</groupId>
    <artifactId>dlz-boot3-starter</artifactId>
    <version>7.0.0</version>
</dependency>
```

需要用户、角色和菜单管理时，宿主再添加[对应的 SYS 应用](../../README.md#切换到-sys)。只引入 starter 时无需数据库或 Redis，即可使用以下能力。

- 统一响应模型 `R<T>`
- 认证拦截与当前用户获取
- 全局异常处理
- 日志切面与事件（默认不写日志表）
- Jackson 标准定制
- MVC 配置与跨域
- 文件上传下载
- Excel 导入导出
- 参数校验增强
- 通用工具类
- 缓存抽象与默认内存缓存（引入 `dlz-redis` 并设 `dlz.cache.type=redis` 可切 Redis）
