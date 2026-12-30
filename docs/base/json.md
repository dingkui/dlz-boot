# json — JSON 标准定制

## 能力概述

提供 Jackson 序列化与反序列化的标准定制，解决 Java 类型与 JSON 交互中的常见问题，包括 Long 精度丢失、null 值处理、日期格式统一、枚举序列化等。

## 核心功能

### 1. 大数字序列化 `DlzNumberModule`

防止 Long / BigInteger / BigDecimal 在传给前端时丢失精度。

**规则**：

- Long / BigInteger 超过 JS 安全整数范围时输出字符串
- BigDecimal 统一输出字符串

```json
{"id": "9223372036854775807", "amount": "123.456"}
```

前端推荐使用 `decimal.js` 或 `bignumber.js` 处理字符串型数字。

### 2. Null 值处理 `DlzBeanSerializerModifier`

将 Java 对象中的 `null` 字段按类型输出为默认值：

| Java 类型 | null 输出 |
|---|---|
| Number | -1 |
| String | "" |
| Boolean | false |
| Date / LocalDateTime | "" |
| Array / Collection | [] |
| Object | {} |

**目的**：避免移动端因字段缺失或 null 导致闪退、解析异常。

**注意**：可通过 `DlzJacksonProperties.nullToEmpty = false` 关闭。

### 3. JSONMap 反序列化

为 `com.dlz.kit.json.JSONMap` 提供自定义反序列化器，确保 `@RequestBody JSONMap` 请求体通过 `JSONMap` 自身的 JSON 字符串构造方式解析，而非 Jackson 默认的 Map 构建逻辑。

### 4. 配置属性 `DlzJacksonProperties`

通过 YAML 控制 Jackson 定制行为：

```yaml
dlz:
  boot:
    jackson:
      null-to-empty: true
      big-num-to-string: true
      support-text-plain: false
```

### 5. 其他 Jackson 扩展

- `BigNumberSerializer`：大数字安全序列化
- 日期格式统一：`yyyy-MM-dd HH:mm:ss`

## 使用场景

- **数据库 ID 为 Long 型**：避免前端 JS 精度丢失，ID 自动输出字符串
- **金额字段**：BigDecimal 输出字符串，前端用 decimal.js 精确计算
- **App 端兼容**：null 字段自动转默认值，防止 App 解析异常
- **JSONMap 入参**：Controller 接收 `@RequestBody JSONMap` 时使用自定义构造
- **接口一致性**：所有项目 Jackson 行为一致，避免因项目不同导致 JSON 格式差异

## 关键类

| 类名 | 说明 |
|---|---|
| `DlzNumberModule` | 大数字序列化 Module |
| `BigNumberSerializer` | 大数字自定义序列化器 |
| `DlzBeanSerializerModifier` | null 默认值序列化修改器 |
| `DlzJacksonProperties` | Jackson 配置属性 |
| `JSONMapDeserializer` | JSONMap 自定义反序列化器 |

## 注意事项

- `nullToEmpty` 会改变接口语义，建议在 App 项目开启，Web 管理端项目可关闭
- 关闭 `nullToEmpty` 后，null 字段默认不输出（Jackson 默认行为）
- 需要确认 `DlzMvcConfiguration` 中是否保留了 Jackson HttpMessageConverter
