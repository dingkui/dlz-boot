# dto — 标准数据传输对象

## 能力概述

定义跨项目复用的通用 DTO，包括分页查询、通用请求/响应对象、排序对象等。让业务接口的入参和出参更加标准化，避免各项目各自定义一套分页结构。

## 核心功能

### 1. 分页查询 `Query` / `PageQuery`

通用分页入参：

```java
public class Query {
    private long current = 1;   // 当前页
    private long size = 10;     // 每页条数
    private String sort;        // 排序字段
    private String order;       // 排序方式（asc/desc）
}
```

BaseController 中自动解析分页参数，调用分页查询。

### 2. 通用请求 DTO

- `IdRequest`：仅包含 ID 的请求，用于删除、详情查询
- `IdsRequest`：批量 ID 请求，用于批量删除

### 3. 通用响应 DTO

- `OptionDTO`：下拉选项（label + value）
- `TreeDTO`：树形结构节点
- `Kv`：键值对（key + value）

### 4. 排序对象

支持多字段排序封装，用于复杂列表查询场景。

## 使用场景

- **列表查询接口**：统一使用 `Query` 作为分页入参
- **下拉选项接口**：返回 `List<OptionDTO>`，前端直接用于 select 组件
- **树形菜单**：返回 `List<TreeDTO>`，前端直接渲染树形结构
- **单条操作**：删除、详情使用 `IdRequest`
- **批量操作**：批量删除使用 `IdsRequest`

## 关键类

| 类名 | 说明 |
|---|---|
| `Query` | 分页查询入参 |
| `PageQuery` | 扩展分页查询 |
| `IdRequest` | 单 ID 请求 |
| `IdsRequest` | 批量 ID 请求 |
| `OptionDTO` | 下拉选项 |
| `TreeDTO` | 树形节点 |
| `Kv` | 键值对 |

## 注意事项

- 只放跨项目复用的通用 DTO，业务专属 DTO 放在各自业务模块
- `Query` 中的 sort/order 需要配合后端白名单校验，防止 SQL 注入
- 分页参数默认值可通过配置调整
