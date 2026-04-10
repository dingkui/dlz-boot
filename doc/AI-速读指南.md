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
DLZ-DB (DB.Pojo/DB.Sql/DB.Jdbc)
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
    // BaseEntity 已包含: id, createUser, createTime, updateUser, updateTime, status, isDeleted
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
        Page<User> pages = DB.Pojo.select(User.class)
            .like(StringUtil.isNotBlank(user.getName()), User::getName, user.getName())
            .eq(user.getStatus() != null, User::getStatus, user.getStatus())
            .page(query.getCurrent(), query.getSize())
            .queryBeanPage();
        return R.data(pages);
    }
    
    // 新增/修改
    @PostMapping("/submit")
    public R submit(@Valid @RequestBody User user) {
        return R.status(DB.Pojo.insertOrUpdate(user));
    }
    
    // 删除（自动逻辑删除）
    @PostMapping("/remove")
    public R remove(@RequestParam String ids) {
        return R.status(DB.Pojo.delete(User.class)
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
            return DB.Pojo.insert(user).execute() > 0;
        } else {
            return DB.Pojo.updateById(user) > 0;
        }
    }
}
```

## DLZ-DB 核心 API

### 查询

```java
// 单条
User user = DB.Pojo.select(User.class).eq(User::getId, 1).queryOne();

// 列表
List<User> list = DB.Pojo.select(User.class)
    .eq(User::getStatus, 1)
    .like(User::getName, "张")
    .in(User::getDeptId, deptIds)
    .orderByDesc(User::getCreateTime)
    .list();

// 分页
Page<User> page = DB.Pojo.select(User.class)
    .eq(User::getStatus, 1)
    .page(1, 10)
    .queryBeanPage();
```

### 插入

```java
DB.Pojo.insert(user).execute();
DB.Pojo.insertBatch(userList).execute();
```

### 更新

```java
// 根据ID更新
DB.Pojo.updateById(user);

// 条件更新
DB.Pojo.update(User.class)
    .set(User::getStatus, 0)
    .eq(User::getId, userId)
    .execute();
```

### 删除

```java
// 逻辑删除（自动检测 isDeleted 字段）
DB.Pojo.delete(User.class).eq(User::getId, userId).execute();
```

### 条件构造器

```java
.eq(User::getStatus, 1)              // 等于
.ne(User::getStatus, 0)              // 不等于
.gt(User::getAge, 18)                // 大于
.lt(User::getAge, 60)                // 小于
.like(User::getName, "张")           // 模糊
.in(User::getDeptId, deptIds)        // IN
.between(User::getAge, 18, 60)       // BETWEEN
.orderByDesc(User::getCreateTime)    // 排序
```

## 统一响应

```java
R.data(data)           // 成功返回数据
R.success("操作成功")   // 成功消息
R.fail("操作失败")      // 失败消息
R.status(boolean)      // 根据布尔值返回
```

## 权限控制

```java
@PreAuth(RoleConstant.IS_SYS_ADMIN)  // 角色权限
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
3. **简单业务** - Controller 直接使用 `DB.Pojo`
4. **复杂业务** - 创建 Service 层封装业务逻辑
5. **需要 VO** - 创建 VO 和 Wrapper 进行数据转换

## 关键特性

- **无需 Mapper/XML** - 直接使用 DB 静态方法
- **Lambda 表达式** - 类型安全，重构友好
- **自动逻辑删除** - 检测 isDeleted 字段自动处理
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

1. **简单 CRUD** - Controller 直接用 DB.Pojo，无需 Service
2. **复杂业务** - 创建 Service 层，使用 @Transactional
3. **逻辑删除** - Entity 有 isDeleted 字段自动启用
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
