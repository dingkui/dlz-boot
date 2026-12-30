# db — 数据库基础能力

## 能力概述

只引入 DLZ Boot starter 时无需数据库。业务应用可以单独接入 DLZ-DB 8，使用查询辅助和分页能力。引入 SYS 应用时，Maven 会同时带入 DLZ-DB 和 JDBC。Boot 3 的 SYS 直接依赖 `dlz-boot-web`，Boot 4 的 SYS 依赖 `dlz-boot4-starter`。

## 核心功能

### 1. DB 自动配置 `SpringDlzDbAutoConfiguration`

只用 Base 的项目按[接入示例](../../README.md#只用数据库不引入-sys)加入 `top.dlzio:dlz-db-spring-boot-starter` 和 `org.springframework.boot:spring-boot-starter-jdbc`。应用还需提供 JDBC 驱动和 `spring.datasource.*` 配置。

Spring Boot 与 DLZ-DB 8 的自动配置负责以下工作。

- 数据源初始化
- `dlz-db` 核心 Bean 注册
- 分页插件配置
- 查询辅助 Bean 初始化

可以运行[使用 SQLite 的多版本示例](../../test/README.md)，通过 `GET /test/page` 验证数据库和分页。

### 2. 查询辅助

使用 `BaseDbController` 中的查询辅助方法或直接调用 DLZ-DB。

- **分页查询**：自动解析 `Query` 参数，调用分页查询
- **条件查询**：支持动态 SQL 拼接
- **单条查询**：根据 ID 查询
- **列表查询**：支持排序和条件过滤

### 3. 分页支持

与 `dlz-db` 的 `Page` 对象配合：

```java
Page<User> page = queryPage(User.class, query, null);
```

自动处理：

- 页码、页大小解析
- 总条数统计
- 排序字段映射

### 4. 预留扩展

- **字段自动填充**：创建时间、更新时间、创建人、修改人自动填充（预留）
- **数据权限**：基于角色的数据范围过滤（预留）
- **审计字段**：操作日志与数据变更审计（预留）

## 使用场景

- **单表 CRUD**：继承 BaseDbController，快速实现单表增删改查
- **分页列表**：传入 Query 参数，自动返回分页结果
- **动态条件查询**：根据前端传入条件动态拼接 SQL
- **数据初始化**：项目启动时自动创建表或初始化数据

## 关键类

| 类名 | 说明 |
|---|---|
| `SpringDlzDbAutoConfiguration` | DLZ-DB 8 自动配置类 |
| `BaseDb` | DB 操作基类 |
| `BaseEntity` | 实体基类（含通用字段） |
| `BaseEntityWrapper` | 实体包装器 |

## 注意事项

- 只使用 Base 和数据库时，无需创建 SYS 表。日志默认不写入数据库
- 分页排序字段需要做白名单校验，防止 SQL 注入
- 字段自动填充建议结合 `context.UserContextHolder` 获取当前用户
