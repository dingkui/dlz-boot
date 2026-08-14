# DLZ.Boot AI 速读指南

> 5分钟掌握 DLZ.Boot 架构核心，快速上手开发

## 核心理念

**极简数据访问** - 无需 Mapper/XML，代码量减少 80%，直接使用 `DB` 静态方法 + 链式 API

## 技术栈速览

```
Spring Boot 2.x + DLZ-DB 6.6.0 + Undertow + Druid + JWT
```

## 项目结构

```
dlz.boot/
├── comm/                  # 通用基础（api/beans/util/utils）
├── core/                  # 核心功能（excel/file/jwt/log/secure）
├── config/                # 配置（filter/mvc/db）
└── app/
    ├── comm/              # 应用通用（base/filter/support/validate）
    └── sys/               # 系统模块（auth/desk/ga/ge/system）
```

## 分层架构

```
Controller (继承 BaseController)
    ↓ 调用
Service (可选，复杂业务才需要)
    ↓ 使用
DLZ-DB (DB.pojo/DB.Sql/DB.Jdbc)
    ↓ 访问
Database (MySQL/SQLite)
```

## 快速开发模板

### 1. Entity（实体类）

```java
@Data
@TableName("sys_user")
public class User extends BaseEntity {
    private String account;
    private String name;
    private Integer status;
    // BaseEntity 已包含: id, createUser, createTime, updateUser, updateTime, status, deleted
}
```

### 2. Controller（控制器）

```java
@RestController
@RequestMapping("/api/system/user")
@AllArgsConstructor
public class UserController extends BaseController {
    
    // 分页查询
    @GetMapping("/page")
    public R<Page<User>> page(User user, Query query) {
        Page<User> pages = DB.pojo.selectWrapper(User.class)
            .like(StringUtil.isNotBlank(user.getName()), User::getName, user.getName())
            .eq(user.getStatus() != null, User::getStatus, user.getStatus())
            .page(query.getCurrent(), query.getSize())
            .queryBeanPage();
        return R.data(pages);
    }
    
    // 新增/修改
    @PostMapping("/submit")
    public R submit(@Valid @RequestBody User user) {
        return R.status(DB.pojo.insertOrUpdate(user));
    }
    
    // 删除（自动逻辑删除）
    @PostMapping("/remove")
    public R remove(@RequestParam String ids) {
        return R.status(DB.pojo.deleteWrapper(User.class)
            .in(User::getId, ids)
            .execute() > 0);
    }
}
```

### 3. Service（可选，复杂业务）

```java
@Service
public class UserServiceImpl implements IUserService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(User user) {
        // 复杂业务逻辑
        if (user.getId() == null) {
            return DB.pojo.insert(user) > 0;
        } else {
            return DB.pojo.updateById(user) > 0;
        }
    }
}
```

## DLZ-DB 核心 API

### 心智模型

```
DB.pojo     —— 有 Bean 的 CRUD（首选）
DB.Table    —— 动态表名（无 Bean 或分表）
DB.Jdbc     —— 一行原生 SQL，占位符 ?
DB.Sql      —— 预设/复杂 SQL，占位符 #{}
DB.Batch    —— 批量写入
DB.Dynamic  —— 数据源切换作用域
```

### 入口职责

| 入口 | 场景 | 占位符 |
|---|---|---|
| `DB.pojo.selectWrapper(T.class)` | 简单 CRUD | 条件构造器 |
| `DB.Table.select("t_202401")` | 运行时表名查询 | 条件构造器 |
| `DB.Jdbc.select("SELECT ... WHERE x=?", v)` | 一次性 SQL | `?` |
| `DB.Sql.select("key.xxx")` | 预设 SQL / 复杂 SQL | `#{key}` |

### 条件方法（统一三参 `(condition, field, value)`）

| 方法 | SQL |
|---|---|
| `eq / ne / gt / ge / lt / le` | `= / <> / > / >= / < / <=` |
| `isn / isnn` | `IS NULL / IS NOT NULL` |
| `in / ni` | `IN / NOT IN`（值可为 `List` / `"1,2,3"` / `"sql:SELECT..."`） |
| `bt / nb` | `BETWEEN / NOT BETWEEN` |
| `lk / ll / lr / nl` | `LIKE '%v%' / 'v%' / '%v' / NOT LIKE` |
| `or(o -> ...)` / `and(a -> ...)` | 嵌套括号 |
| `sql("SQL 片段 #{k}", JSONMap)` | 自定义 SQL 片段（首选） |

**field 形式**：`User::getId`（Lambda，推荐）或 `"id"`（字符串）。
**省略 condition** 即等价于 `true`。

### 返回值规则

| 方法 | 返回 |
|---|---|
| `queryBean()` | `T` 或 `null` |
| `queryBeanList()` | `List<T>` |
| `queryBeanPage()` | `Page<T>` |
| `queryOne()` | `ResultMap` 或 `null`（**非 Bean**） |
| `queryList()` | `List<ResultMap>`（**非 List\<T\>**） |
| `queryPage()` | `Page<ResultMap>` |
| `queryOne(C)` / `queryList(C)` / `queryPage(C)` | 指定类型 |
| `count()` | `long` |

**规则**：带 `Bean` → Bean；不带 → `ResultMap`；带 `(Class)` → 指定类型。

### 硬约束（AI 必须遵守）

1. **无 Mapper / DAO**：不写 `@Mapper`、不 `@Autowired UserDao` / `UserMapper`。CRUD 直接 `DB.pojo.*`。
2. **无 Wrapper 类**：不写 `new LambdaQueryWrapper<>()` / `new QueryWrapper<>()`。用链式 `DB.pojo.selectWrapper(...)`。
3. **无 `selectById` / `selectList` 等 MP 方法**：它们不存在。
4. **占位符不可混用**：`DB.Jdbc` 用 `?`；`DB.Sql` / `sql(...)` 用 `#{key}`；旧 `apply(...)` 用 `{0}`（新代码请用 `sql`）。
5. **`queryList()` 返回 `List<ResultMap>`，不是 `List<Bean>`**。要 Bean 用 `queryBeanList()` 或 `queryList(Class)`。
6. **写操作必须 `.execute()` 结尾**。缺失则不执行。
7. **预设 SQL 调用 key 必须以 `"key."` 开头**，即使 sqlId 本身不含。
8. **`in(field, value)` 的 value** 必须是 `List` / CSV 字符串 `"1,2,3"` / 子查询 `"sql:SELECT ..."`，**不可传单值**。

### 预设 SQL 规则

- XML 配置：`sqlId` 不加 `"key."` 前缀
- Java 调用：必须加 `"key."` 前缀
- 空值忽略：`[AND field = #{key}]` 方括号内参数为 null 时整段删除

### Entity 约定

- 表名：默认类名驼峰转下划线（`User` → `user`）。自定义：`@TableName("t_user")`
- 字段名：默认驼峰转下划线（`createTime` → `create_time`）。自定义：`@TableField("ct")`
- 逻辑删除：Bean 含 `deleted` 字段时自动注入 `deleted=0`

## 统一响应

```java
R.data(data)           // 成功返回数据
R.success("操作成功")   // 成功消息
R.fail("操作失败")      // 失败消息
R.status(boolean)      // 根据布尔值返回
```

## 权限控制

```java
@PreAuth(AuthFun.IS_SYS_ADMIN)  // 角色权限
@PreAuth("user:add")                  // 功能权限
```

## 日志记录

```java
@ApiLog("用户登录")  // 自动记录接口日志
public R login(String username, String password) { }
```

## 参数验证

```java
@PostMapping("/submit")
public R submit(@Valid @RequestBody User user) {
    // @Valid 自动验证 Entity 中的 @NotBlank、@NotNull 等注解
}
```

## BaseController 快捷方法

```java
queryPage(entity, query)     // 分页查询
insertOrUpdate(entity)       // 插入或更新
getUser()                    // 获取当前用户
getFile(file)                // 文件上传
download(file, response)     // 文件下载
```

## 开发流程

1. **创建 Entity** - 继承 `BaseEntity`，添加业务字段
2. **创建 Controller** - 继承 `BaseController`，实现 CRUD
3. **简单业务** - Controller 直接使用 `DB.pojo`
4. **复杂业务** - 创建 Service 层封装业务逻辑
5. **需要 VO** - 创建 VO 和 Wrapper 进行数据转换

## 关键特性

- **无需 Mapper/XML** - 直接使用 DB 静态方法
- **Lambda 表达式** - 类型安全，重构友好
- **自动逻辑删除** - 检测 deleted 字段自动处理
- **SQL 代码定位** - 日志显示调用位置（独家）
- **链式 API** - 流畅的编程体验

## 配置文件

```yaml
# application-db.yml
db:
  host: localhost:3306
  name: dlz
  username: root
  password: password
  
# application-dlzboot.yml
dlz:
  db:
    log:
      show-run-sql: true    # 显示SQL
      show-caller: true     # 显示调用位置
```

## 常用工具类

```java
StringUtil      // 字符串工具
Func            // 函数式工具（类型转换）
BeanUtil        // Bean 拷贝
CollectionUtil  // 集合工具
DateUtil        // 日期工具
DigestUtil      // 加密工具
```

## 注意事项

1. **简单 CRUD** - Controller 直接用 DB.pojo，无需 Service
2. **复杂业务** - 创建 Service 层，使用 @Transactional
3. **逻辑删除** - Entity 有 deleted 字段自动启用
4. **分页查询** - 使用 `.page(pageNum, pageSize).queryBeanPage()`
5. **条件构造** - 第一个参数为条件判断，false 时不拼接

## 示例对比

### 传统方式（MyBatis）
```
需要: UserMapper.java + UserMapper.xml + UserService.java + UserServiceImpl.java
代码量: 500+ 行
```

### DLZ.Boot 方式
```
需要: User.java + UserController.java
代码量: 100 行
```

---

**记住**: 简单的事情简单做，DLZ.Boot 让你专注业务逻辑！
