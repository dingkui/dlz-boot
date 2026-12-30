# support — 内部支撑

## 能力概述

提供框架内部使用的底层支撑能力，包括 Spring Bean 辅助、SPI 扩展点、Holder/Provider、基础注解等。这些类不建议业务模块直接依赖，主要用于 `core/web` 内部和其他底层模块的支撑。

## 核心功能

### 1. Spring Bean 辅助 `BinderSupplier`

用于从 Spring 容器中获取 Bean 实例的辅助工具，解决某些场景下无法直接注入 Bean 的问题。

### 2. 条件注解

`@ConditionalOnPropertyMatch` + `PropertyMatchCondition`：

- 自定义条件装配注解
- 根据配置文件属性值决定是否加载某个 Bean
- 扩展 Spring Boot 标准 `@ConditionalOnProperty`

```java
@ConditionalOnPropertyMatch(value = "dlz.boot.feature.enabled", matchs = "true")
@Bean
public MyFeature myFeature() { ... }
```

### 3. Holder / Provider

- `Holder`：泛型 Holder，用于延迟初始化或单例缓存
- `Kv`：键值对数据结构，通用 Map 替代
- `StrSpliter`：字符串切分工具

### 4. IO 辅助

`IMultiOutputStream`：多路输出流，支持同时写入多个目标。

### 5. 图片辅助

`ImagePosition`：图片位置信息，用于图片处理时的坐标定位。

## 使用场景

- **框架内部 Bean 获取**：某些工具类需要访问 Spring 容器，通过 `BinderSupplier` 获取
- **条件装配**：根据配置动态启用/禁用某个功能模块
- **单例缓存**：`Holder` 用于延迟初始化 + 缓存
- **键值对传递**：`Kv` 用于参数传递、配置项组装
- **字符串处理**：`StrSpliter` 用于固定分隔符的字符串切分

## 关键类

| 类名 | 说明 |
|---|---|
| `BinderSupplier` | Bean 获取辅助 |
| `@ConditionalOnPropertyMatch` | 自定义条件装配注解 |
| `PropertyMatchCondition` | 条件装配判断逻辑 |
| `Holder` | 泛型 Holder |
| `Kv` | 键值对 |
| `StrSpliter` | 字符串切分 |
| `IMultiOutputStream` | 多路输出流 |
| `ImagePosition` | 图片位置 |

## 注意事项

- 本包内容主要为内部使用，业务模块不建议直接依赖
- 条件注解使用场景有限，优先使用 Spring 标准条件注解
