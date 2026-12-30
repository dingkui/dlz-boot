# api — 统一 API 响应

## 能力概述

提供面向前后端交互的统一响应模型和结果码体系，确保所有 Controller 接口返回格式一致，便于前端统一处理和错误识别。

## 核心功能

### 1. 统一返回对象 `R<T>`

所有 Controller 统一返回 `R<T>`，包含：

- `code`：业务状态码
- `data`：业务数据
- `msg`：提示信息

```java
@GetMapping("/user/{id}")
public R<User> detail(@PathVariable Long id) {
    return R.data(userService.getById(id));
}
```

前端可以统一按 `code` 判断成功/失败，无需关心具体异常类型。

### 2. 结果码体系 `IResultCode`

定义结果码接口：

```java
public interface IResultCode {
    String getCode();
    String getMsg();
}
```

内置实现：

- `ResultCode`：通用系统码（如 `200` 成功、`500` 系统错误、`401` 未授权）
- 业务模块可扩展自定义 `IResultCode`

### 3. 便捷构造方法

```java
R.success(data)
R.fail(msg)
R.fail(ResultCode.NOT_FOUND)
R.status(boolean)
```

## 使用场景

- **所有 Controller 接口**：统一使用 `R<T>` 返回，避免各自定义返回格式
- **全局异常处理**：异常捕获后包装为 `R`，保证前端始终收到统一结构
- **微服务/feign 调用**：跨服务接口返回格式一致，便于统一反序列化
- **Swagger/API 文档**：`R<T>` 结构在文档中清晰表达响应格式

## 关键类

| 类名 | 说明 |
|---|---|
| `R<T>` | 统一返回对象 |
| `IResultCode` | 结果码接口 |
| `ResultCode` | 通用结果码枚举 |

## 注意事项

- `R.data(null)` 会返回 `code=200`，data 为 null，与异常不同
- 分页场景通常使用 `R.data(PageResult)`，PageResult 内嵌分页信息
