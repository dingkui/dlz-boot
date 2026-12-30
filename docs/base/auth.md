# 认证与权限

[Core](../../core/core/src/main/java/com/dlz/boot/base/auth/) 定义用户模型、角色和权限接口。Base 提供会话认证、拦截器和权限表达式。宿主选择登录入口，SYS 提供一种完整的用户、角色、菜单与 JWT 实现。

## Base 会话

宿主先验证身份，再写入服务端会话。以下示例中的角色和权限应由服务端授予。

```java
TokenUser user = new TokenUser();
user.setUserId(9L);
user.setAccount("alice");
user.setRoles(List.of("reader"));
user.setPermission(List.of("task_view"));
request.getSession().setAttribute(SessionUserExtractor.SESSION_USER, user);
```

注入 `CurrentUser` 后，`find()` 返回可选的当前身份，`require()` 要求已登录。需要判断权限时使用 `hasRole("reader")` 和 `hasPermission("task_view")`，未登录时这两项返回 false。已有 Web 代码可继续使用 `AuthUtil`。后台任务需要显式传递所需身份。

## 接口保护

使用 `com.dlz.boot.base.auth.annotation.PreAuth`。方法声明优先于类声明。

| 用法 | 访问条件 |
| --- | --- |
| 普通控制器，无注解 | 默认要求登录，可用 `dlz.boot.secure.skip-url` 配置开放路径 |
| `@PreAuth("permitAll()")` | 公开方法 |
| `@PreAuth("hasAuth()")` | 已登录 |
| `@PreAuth("hasRole('reader')")` | 具有指定角色 |
| `@PreAuth("hasPermission('task_edit')")` | 拥有指定权限 |
| `@PreAuth("isAdministrator()")` | 具有 `administrator` 角色 |

未登录访问受保护接口返回 HTTP 401，身份已确认但无权访问返回 403。权限表达式写在受信任的服务端代码中。姓名和部门名称仅供展示。

## 更换身份来源

- `ITokenUserExtractor` 负责从请求取得可信的 `TokenUser`。
- `RoleProvider` 和 `PermissionChecker` 分别返回角色别名和判断权限码。
- 默认由 Base 读取服务端 Session。使用 SYS 后，内置实现读取请求头或 Cookie 中的 `jwt-auth`，根据角色菜单校验权限。JWT 密钥和建库步骤见[切换到 SYS](../../README.md#切换到-sys)。
- 每个接口可单独提供宿主 Bean。宿主实现优先于 SYS，SYS 优先于 Base。各实现要对用户 ID 和角色的含义保持一致。

可参考[无 SYS 的业务测试](../../test/starter/app-without-sys/src/test/java/example/StandaloneAppTest.java)、[会话及注解测试](../../core/web/src/test/java/example/BaseApplicationTest.java)和[业务接入说明](../architecture.md)。
