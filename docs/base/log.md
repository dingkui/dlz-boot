 log — 日志基础能力

## 能力概述

提供可插拔的操作日志、访问日志、日志事件和异步处理能力。通过注解 + AOP 切面的方式，自动记录 Controller 方法的出入参和执行结果，减少业务代码中手动写日志的重复工作。

## 核心功能

### 1. 操作日志注解 `@ApiLog`

在 Controller 方法上标注，自动记录：

- 请求 URL、方法名
- 请求参数（入参）
- 响应结果（出参）
- 执行耗时
- 操作用户
- 操作时间

```java
@ApiLog("新增用户")
@PostMapping("/save")
public R<User> save(@RequestBody User user) {
    return R.data(userService.save(user));
}
```

### 2. 日志切面 `LogAspect`

自动拦截标注了 `@ApiLog` 的方法，在方法执行前后采集日志信息，并发布日志事件。

### 3. 日志事件 `ErrorLogPublisher`

基于 Spring Event 的异步事件机制：

- 日志采集与业务逻辑解耦
- 支持异步写入，不影响接口响应时间
- 支持多监听器扩展（写入数据库、写入文件、推送消息等）

### 4. 日志模型

定义标准日志数据结构：

```java
LogModel {
    title        // 操作标题
    method       // 方法名
    requestUri   // 请求地址
    params       // 请求参数
    result       // 响应结果
    spendTime    // 耗时(ms)
    createBy     // 操作人
    createTime   // 操作时间
}
```

### 5. 异常日志

`DlzErrorAttributes`：

- 捕获 Spring Boot 默认错误属性
- 将异常信息转为标准错误响应
- 触发异常日志事件

## 使用场景

- **操作审计**：自动记录谁、什么时候、做了什么操作
- **接口调试**：通过日志查看接口入参和出参，便于排查问题
- **性能监控**：通过 `spendTime` 识别慢接口
- **安全追溯**：异常操作时回溯请求链路
- **异步日志存储**：日志事件由监听器异步写入数据库或发送到日志中心

## 关键类

| 类名 | 说明 |
|---|---|
| `@ApiLog` | 操作日志注解 |
| `LogAspect` | 日志切面 |
| `ErrorLogPublisher` | 异常日志事件发布器 |
| `LogModel` | 日志数据模型 |
| `DlzErrorAttributes` | 错误属性处理 |

## 扩展建议

- 日志存储方式由业务模块决定：可写入数据库、ES、Kafka、本地文件
- 可增加 `LogEventListener` 接口，让业务模块实现自定义存储逻辑
- 支持日志分级：`INFO`（正常操作）、`WARN`（耗时较长）、`ERROR`（异常操作）
- 敏感字段脱敏：切面中可对密码、手机号等参数自动脱敏
