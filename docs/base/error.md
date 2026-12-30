# error — 异常与错误处理

## 能力概述

建立统一异常体系和全局异常处理机制，让所有异常都能转化为标准化的 `R<T>` 响应，确保前端和调用方始终收到一致的返回格式。

## 核心功能

### 1. 异常分层

- **BaseException**：所有业务异常的基类
- **BusinessException**：业务逻辑异常（如用户不存在、库存不足）
- **SystemException**：系统级异常（如数据库连接失败、服务不可用）
- **ValidateException**：参数校验异常
- **SecureException**（auth 包）：认证授权异常
- **ExcelException**（excel 包）：Excel 处理异常

### 2. 全局异常处理

`GlobalExceptionHandler`（通常放在 web 或 error 包）捕获：

- `BusinessException` -> 返回业务错误码和提示
- `MethodArgumentNotValidException` -> 返回校验失败信息
- `MissingServletRequestParameterException` -> 返回参数缺失提示
- `Exception` -> 兜底捕获，返回系统异常提示

```java
@ExceptionHandler(BusinessException.class)
public R<Void> handleBusiness(BusinessException e) {
    return R.fail(e.getCode(), e.getMessage());
}
```

### 3. 错误码体系

`ErrorType` / `IResultCode`：

- 系统错误：`500` 服务器内部错误
- 业务错误：`400` 参数错误、`404` 资源不存在
- 认证错误：`401` 未登录、`403` 无权限
- 自定义错误：业务模块扩展自己的错误码

### 4. 错误工具 `ErrorUtil`

提供：

- 异常堆栈信息提取
- 友好错误消息格式化
- 错误码快速构建

## 使用场景

- **业务异常**：Service 层抛出 `BusinessException`，Controller 无需 try-catch
- **参数校验失败**：校验不通过自动返回 400 错误
- **未授权访问**：认证失败自动返回 401
- **系统兜底**：未知异常统一捕获，避免暴露堆栈信息
- **微服务调用**：Feign 异常统一转换为 `R<T>`，便于前端处理

## 关键类

| 类名 | 说明 |
|---|---|
| `BaseException` | 异常基类 |
| `BusinessException` | 业务异常 |
| `SystemException` | 系统异常 |
| `ErrorType` | 错误类型枚举 |
| `ErrorUtil` | 错误处理工具 |

## 注意事项

- 生产环境建议不返回详细堆栈，仅返回友好提示
- 开发环境可在日志中打印完整堆栈，便于调试
- 错误码建议统一规划，避免不同模块重复定义
