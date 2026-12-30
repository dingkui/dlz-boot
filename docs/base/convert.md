# convert — 类型转换

## 能力概述

提供 Spring MVC 中的枚举 ↔ 字符串自动转换能力，以及日期格式转换辅助。让 Controller 接口可以直接接收字符串枚举参数，无需手动解析。

## 核心功能

### 1. 枚举转换器

`EnumToStringConverter` + `StringToEnumConverter`：

- `String -> Enum`：接口参数为字符串时，自动转为对应枚举
- `Enum -> String`：序列化时枚举自动转为字符串

```java
@GetMapping("/list")
public R<List<User>> list(@RequestParam StatusEnum status) {
    // status 自动从字符串 "ACTIVE" 转为 StatusEnum.ACTIVE
}
```

### 2. 日期格式化

`DlzMvcConfiguration` 中统一注册日期格式：

- `yyyy-MM-dd`
- `yyyy-MM-dd HH:mm:ss`

前端传入字符串日期，Spring 自动解析为 `LocalDate` / `LocalDateTime` / `Date`。

### 3. Spring Converter 注册

通过 `FormatterRegistry` 统一注册：

```java
@Override
public void addFormatters(FormatterRegistry registry) {
    registry.addFormatter(new DateFormatter(DateUtil.PATTERN_DATE));
    registry.addFormatter(new DateFormatter(DateUtil.PATTERN_DATETIME));
    registry.addConverter(new EnumToStringConverter());
    registry.addConverter(new StringToEnumConverter());
}
```

## 使用场景

- **枚举参数**：接口接收枚举状态值，如 `status=ACTIVE`
- **日期参数**：接口接收日期字符串，如 `startTime=2024-01-01`
- **枚举序列化**：响应中枚举自动输出为字符串，而非默认索引值
- **减少手动转换**：Controller 中无需手动 `StatusEnum.valueOf(status)`

## 关键类

| 类名 | 说明 |
|---|---|
| `EnumToStringConverter` | 枚举转字符串 |
| `StringToEnumConverter` | 字符串转枚举 |
| `DlzConversionService` | 转换服务扩展 |
| `DlzConverter` | 转换器基类 |

## 注意事项

- 枚举名称必须与前端传入的字符串完全匹配（区分大小写）
- 若需要支持中文或别名，建议枚举实现自定义 `fromValue` 方法
- 日期格式可通过配置文件调整
