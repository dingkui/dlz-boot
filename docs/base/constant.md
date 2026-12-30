# constant — 全局常量

## 能力概述

定义跨模块复用的基础常量，包括系统标识、默认编码、公共 Header 名称、路径前缀等。避免各模块各自定义相同常量，减少魔法字符串的散布。

## 核心功能

### 1. 系统常量 `Const`

包含全局基础常量：

- 默认编码：`UTF-8`
- 默认日期格式：`yyyy-MM-dd HH:mm:ss`
- 系统名称/版本标识
- 公共 Header 名称（如 `X-Request-Id`、`X-Token`）

### 2. 领域常量分层

除了全局常量外，各包内部维护领域常量：

- `auth.constant`：Token 相关常量、权限相关常量
- `log.constant`：日志相关常量
- `file.constant`：文件上传相关常量

## 使用场景

- **统一编码**：所有模块使用 `Charsets.UTF_8`，避免 `UTF-8` 字符串散落
- **Header 名称统一**：认证、traceId 等 Header 名称集中管理
- **默认配置值**：超时时间、分页默认值等统一常量
- **版本标识**：系统版本号、API 版本前缀

## 关键类

| 类名 | 说明 |
|---|---|
| `Const` | 全局常量 |
| `JwtConstant`（auth） | JWT 相关常量 |
| `ContextConst`（context） | 上下文相关常量 |

## 注意事项

- 只放真正跨模块复用的常量
- 业务常量放在各自业务模块，不要放入 base.constant
- 常量命名使用大写下划线风格
