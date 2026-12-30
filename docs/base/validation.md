# validation — 参数校验增强

## 能力概述

在 Spring Validation 基础上提供自定义校验注解和校验器，扩展标准校验能力，覆盖枚举值、手机号、身份证、条件必填等业务常见校验场景。

## 核心功能

### 1. 自定义校验注解

- **@EnumValue**：校验参数值是否在指定枚举中
- **@Mobile**：校验手机号格式
- **@IdCard**：校验身份证号格式
- **@RequiredIf**：条件必填，当某字段满足条件时，当前字段必填

```java
public class UserDTO {
    @EnumValue(enumClass = StatusEnum.class, message = "状态值不合法")
    private String status;

    @Mobile(message = "手机号格式错误")
    private String mobile;
}
```

### 2. 校验器实现

每个注解对应一个 `ConstraintValidator` 实现：

- `EnumValueValidator`：枚举值校验
- `MobileValidator`：正则校验手机号
- `IdCardValidator`：身份证格式与校验码校验

### 3. 校验错误处理

校验失败时，Spring 抛出 `MethodArgumentNotValidException`，由全局异常处理统一转为：

```json
{"code": "400", "msg": "手机号格式错误", "data": null}
```

### 4. 与 Spring Validation 集成

完全兼容 Spring 标准校验：

- `@NotNull`、`@NotBlank`、`@Size`、`@Pattern` 等标准注解仍然可用
- 自定义注解和标准注解可以混合使用

## 使用场景

- **接口入参校验**：Controller DTO 字段上标注，自动校验
- **枚举参数校验**：防止前端传入非法枚举值
- **手机号/身份证校验**：用户注册、实名认证场景
- **条件必填**：如选择 "其他" 时必须填写备注
- **表单提交**：统一校验规则，减少 Controller 内手动校验代码

## 关键类

| 类名 | 说明 |
|---|---|
| `@EnumValue` | 枚举值校验注解 |
| `@Mobile` | 手机号校验注解 |
| `@IdCard` | 身份证校验注解 |
| `EnumValueValidator` | 枚举校验器实现 |
| `MobileValidator` | 手机号校验器实现 |

## 扩展建议

- 可增加 `@Email`、`@URL`、`@IP` 等常见格式校验
- 可增加 `@DateRange` 校验日期范围
- 可增加 `@JsonFormat` 配合，统一日期格式校验
- 条件校验类注解（如 `@RequiredIf`）可支持更复杂的 SpEL 表达式
