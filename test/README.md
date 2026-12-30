# 兼容性与集成测试

[demo/admin](../demo/admin/README.md) 是 Boot 3 的默认入口。Boot 2 和 Boot 4 兼容宿主复用它的启动类、[配置](../demo/admin/src/main/resources/application.yml)和页面。三者装配同一个 [app-demo](../demo/app-demo/) 业务模块，执行[同一组集成测试](src/test/java/com/dlz/example/)。每个宿主用自己的 Spring Boot 父 POM 选择框架版本。Maven 处理资源时会把配置与页面中的 `@boot.major@` 替换为对应主版本号，生成独立的应用名、端口和标题。

| 宿主 | Spring Boot | 系统管理和文档 | 本机地址 |
| --- | --- | --- | --- |
| [demo/admin](../demo/admin/README.md) | 3.3.13 | Boot 3 starter + SYS + Swagger | [打开待办](http://127.0.0.1:18703/) |
| [test/boot4](boot4/README.md) | 4.0.0 | Boot 4 starter + SYS + Swagger | [打开待办](http://127.0.0.1:18704/) |
| [test/boot2](boot2/README.md) | 2.7.18 | [All-in-One 兼容包](../starters/dlz-boot2-starter/README.md)，含 SYS 和 Swagger | [打开待办](http://127.0.0.1:18702/) |

## 只运行一个版本

准备 JDK 17 和 Maven。在仓库根目录执行对应的构建命令，随后启动同一行的 JAR。`-am` 会同时构建仓库内的依赖。

| 版本 | 构建和验证 | 启动 |
| --- | --- | --- |
| Boot 3 | `mvn -Ptest -pl demo/admin -am verify` | `java -jar demo/admin/target/dlz-boot-demo-admin-7.0.0.jar` |
| Boot 4 | `mvn -Ptest -pl test/boot4 -am verify` | `java -jar test/boot4/target/dlz-boot4-demo-admin-7.0.0.jar` |
| Boot 2 | `mvn "-Pboot2,test" -pl test/boot2 -am verify` | `java -jar test/boot2/target/dlz-boot2-demo-admin-7.0.0.jar` |

三个版本的监听端口不同，可以同时运行，数据互相独立。下文以 Boot 3 为例。运行其他版本时，将端口换为上表对应值。

## 登录和验证权限

应用默认绑定 `127.0.0.1`，始终使用 SQLite 内存库。[Docker 模式](../README.md#用-docker-运行-sqlite-示例)在容器内监听 `0.0.0.0:8080`，Compose 默认映射到宿主机 `127.0.0.1:18730`。启动时加载 [sys.sql](../demo/admin/src/main/resources/db/sys.sql) 和 [demo.sql](../demo/app-demo/src/main/resources/db/demo.sql)，创建两个演示账号、菜单和两条待办。每次重启都会清空修改并重新生成签名密钥，旧令牌随之失效。以下账号和密码仅供本机示例使用。

| 账号 | 密码 | 可操作范围 |
| --- | --- | --- |
| `devadmin` | `DemoOnly!83` | 管理待办、查看开发配置列表和管理员菜单 |
| `devreader` | `DemoRead!83` | 查看待办列表和详情，无写权限，不能查看开发配置 |

先打开 [公开接口](http://127.0.0.1:18703/test/t)、[分页查询](http://127.0.0.1:18703/test/page)、[Knife4j](http://127.0.0.1:18703/doc.html)、[OpenAPI JSON](http://127.0.0.1:18703/v3/api-docs) 或 [Swagger UI](http://127.0.0.1:18703/swagger-ui/index.html)。匿名访问 [待办列表](http://127.0.0.1:18703/demo/tasks/list) 和 [权限示例](http://127.0.0.1:18703/test/t2) 会收到 HTTP 401。

三个版本的文档入口均为 `/doc.html`。以 Boot 3 为例，可在 [Knife4j](http://127.0.0.1:18703/doc.html) 直接调试。

1. 选择“系统模块 → 授权接口 → 获取认证令牌”，打开调试，表单填写 `grant_type=password` 和上表中的 `username`、`password`。示例已关闭验证码。
2. 复制响应的 `infos.access_token`。切换到“业务示例”，在授权设置中填写 `jwt-auth`，值为 `bearer`、一个空格和令牌。Swagger UI 使用 **Authorize** 设置同一个值。
3. 打开“待办事项 → 分页查询待办”。管理员可新增和修改，只读成员写入时返回 HTTP 403。重启后需重新登录。

“系统模块”和“业务示例”各自生成 JSON，可通过 [swagger-config](http://127.0.0.1:18703/v3/api-docs/swagger-config) 查看地址。SYS 代码生成配置列表不展示在 OpenAPI 文档中，管理员可通过下方命令读取。

### 用 PowerShell 体验待办

保持应用运行，在另一个 PowerShell 窗口执行。以下示例使用管理员账号登录，查看 SYS 菜单、代码生成配置和初始待办。

```powershell
$api = 'http://127.0.0.1:18703'
$login = Invoke-RestMethod -Method Post -Uri "$api/ma-auth/token" -Body @{
    grant_type = 'password'
    username = 'devadmin'
    password = 'DemoOnly!83'
}
$headers = @{ 'jwt-auth' = "bearer $($login.infos.access_token)" }
(Invoke-RestMethod "$api/ma-system/menu/routes" -Headers $headers).data
(Invoke-RestMethod "$api/ge/code/list" -Headers $headers).data.records
(Invoke-RestMethod "$api/demo/tasks/list?current=1&size=10" -Headers $headers).data.records
```

在同一窗口运行下面的命令。它会新增一条待办，标记完成，读取详情，再删除这条记录。最后一行退出登录。

```powershell
$post = @{
    Method = 'Post'
    Headers = $headers
    ContentType = 'application/json; charset=utf-8'
}
$created = Invoke-RestMethod @post -Uri "$api/demo/tasks/save" -Body '{"title":"审核资料"}'
$id = $created.data.id
$body = @{ id = $id; title = '资料已审核'; done = $true } | ConvertTo-Json
Invoke-RestMethod @post -Uri "$api/demo/tasks/update" -Body $body
(Invoke-RestMethod "$api/demo/tasks/detail?id=$id" -Headers $headers).data
Invoke-RestMethod -Method Post -Uri "$api/demo/tasks/remove?ids=$id" -Headers $headers
Invoke-RestMethod "$api/ma-auth/logout" -Headers $headers
```

退出后用原请求头访问待办会返回 HTTP 401。换用只读成员重新登录，查询待办可以成功，新增待办或查看开发配置会返回 HTTP 403。

### 接口与业务代码

[ProfileController](../demo/app-demo/src/main/java/com/dlz/example/app/demo/controller/ProfileController.java) 在 `GET /demo/me` 中通过 `CurrentUser` 读取当前身份，调用 `UserProvider` 和 `DeptProvider` 查询姓名和部门。待办页面登录后显示这些信息。

[TaskController](../demo/app-demo/src/main/java/com/dlz/example/app/demo/controller/TaskController.java) 通过 `@PreAuth` 检查宿主授予的权限，通过 DLZ-DB 访问 `demo_task`。列表和详情返回共享团队数据。

| 请求 | 权限 | 参数 |
| --- | --- | --- |
| `GET /demo/tasks/list` 或 `GET /demo/tasks` | `task_view` | `current` 默认 1，`size` 默认 10、最大 100。支持标题模糊查询 `_like_title` 和完成状态 `done` |
| `GET /demo/tasks/detail` | `task_view` | 查询参数 `id` |
| `POST /demo/tasks/save` | `task_add` | JSON 字段 `title` 去除首尾空白后为 1 至 100 个字符，`done` 默认为 `false` |
| `POST /demo/tasks/update` | `task_edit` | JSON 必填字段 `id`、`title`、`done` |
| `POST /demo/tasks/remove` | `task_delete` | 查询参数 `ids`，每次传一个 ID |

代码生成已集成到 SYS，默认关闭。共用的 [application.yml](../demo/admin/src/main/resources/application.yml) 设置 `dlz.boot.app.code.enabled=true` 并加载 `db/code-templates.sql` 初始化模板。[DemoConfiguration](../demo/admin/src/main/java/com/dlz/example/config/DemoConfiguration.java) 在 GE 接口中仅保留 `GET /ge/code/list`，管理员可查看 `demo_task` 对应的开发配置。示例未开放代码生成、模板管理或数据源管理。可选的匿名地址簿单独使用 `crud-demo` 环境，见[静态资源打包说明](../README.md#可选的-dlz-crud-地址簿)。

## 运行测试

以下命令从 DLZ Boot 仓库根目录执行。

| 命令 | 验证内容 |
| --- | --- |
| `mvn -Ptest -pl "test/starter/boot3,test/starter/boot4" -am test` | 验证[两个纯 Base 测试工程](starter/pom.xml)，检查 starter 不会引入 SYS、数据库或 Redis |
| `mvn -Ptest -pl test/starter/app-without-sys -am test` | [只装配业务模块](starter/app-without-sys/pom.xml)，使用 Session、本地配置和自定义用户名查询，无 SYS 和 Swagger 插件 |
| `mvn -Ptest verify` | 验证框架和独立启动，运行 Boot 3 与 Boot 4 的示例集成测试 |
| `mvn "-Pboot2,test" verify` | 在主线验证基础上增加 Boot 2 兼容包和示例测试 |

[StarterApplicationTest](starter/src/test/java/example/StarterApplicationTest.java) 在只依赖对应 starter 的应用中检查 SYS、DB、Redis 等均未进入运行环境。[DemoApplicationTest](src/test/java/com/dlz/example/DemoApplicationTest.java) 验证登录、路由、权限、开发配置、OpenAPI 和待办增删改查。[CrudDemoTest](src/test/java/com/dlz/example/CrudDemoTest.java) 验证可选地址簿。

默认构建不包含示例。示例与独立启动测试的聚合工程和子模块均跳过 install、deploy 和 Central 发布。
