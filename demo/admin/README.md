# 运行 DLZ Boot 示例

[admin](pom.xml) 是 Spring Boot 3.3.13 的示例宿主。它负责启动、环境配置、选择 `dlz-boot3-starter`、SYS、Swagger 和 [app-demo](../app-demo/)。待办、地址簿、数据模型和业务表脚本都在 `app-demo`。该模块生成普通 JAR，不依赖 SYS，可用[独立宿主](../../test/starter/app-without-sys/)验证。

使用 JDK 17，在 DLZ Boot 仓库根目录执行以下命令。Maven 会同时构建示例需要的框架和业务模块，并将 `application.yml` 中的 `@boot.major@` 替换为 `3`。

```sh
mvn -Pdemo -pl demo/admin -am package
java -jar demo/admin/target/dlz-boot-demo-admin-7.0.0.jar
```

打开 [团队待办](http://127.0.0.1:18703/)，选择管理员或只读成员即可登录。也可以访问 [Knife4j 中文文档](http://127.0.0.1:18703/doc.html)、[Swagger UI](http://127.0.0.1:18703/swagger-ui/index.html) 或 [公开分页接口](http://127.0.0.1:18703/test/page)。默认只允许本机访问，SQLite 内存库在进程退出后清空。

使用管理员 `devadmin / DemoOnly!83` 或只读成员 `devreader / DemoRead!83`。用表单向 `POST /ma-auth/token` 提交 `grant_type=password`、`username`、`password`。将返回的 `infos.access_token` 加上 `bearer ` 前缀作为 `jwt-auth` 请求头。

| 文件 | 作用 |
| --- | --- |
| [DemoApplication](src/main/java/com/dlz/example/DemoApplication.java) | 启动入口 |
| [application.yml](src/main/resources/application.yml) | 端口、SQLite、SYS 与 Swagger |
| [application-docker.yml](src/main/resources/application-docker.yml) | 容器内监听 `0.0.0.0:8080`，仍使用 SQLite 内存库 |
| [DemoConfiguration](src/main/java/com/dlz/example/config/DemoConfiguration.java) | 初始化账号、生成临时签名密钥、限制系统和开发接口 |
| [待办页面](src/main/resources/static/index.html) | 本地页面，无需安装 Node.js，访问权限来自 SYS |
| [ProfileController](../app-demo/src/main/java/com/dlz/example/app/demo/controller/ProfileController.java) | `GET /demo/me` 按当前身份读取姓名、部门 |
| [TaskController](../app-demo/src/main/java/com/dlz/example/app/demo/controller/TaskController.java) | 待办分页、详情、增删改和按钮权限 |
| [DemoTask](../app-demo/src/main/java/com/dlz/example/app/demo/entity/DemoTask.java) | 对应 demo_task 表 |
| [sys.sql](src/main/resources/db/sys.sql) 和 [demo.sql](../app-demo/src/main/resources/db/demo.sql) | 系统与业务初始数据 |
| [DemoApplicationTest](../../test/src/test/java/com/dlz/example/DemoApplicationTest.java) | 登录、角色、待办 CRUD、代码生成配置访问控制和 OpenAPI 验证 |

两个角色均可访问 `GET /demo/tasks/list`。管理员可以写入待办并访问 `GET /ge/code/list`。示例通过 `dlz.boot.app.code.enabled=true` 启用 SYS 的代码生成配置，加载 `db/code-templates.sql` 初始化模板，仅开放配置列表查询。生成代码和管理模板的接口均未开放。仅在本机使用示例账号。

使用 [Boot 2](../../test/boot2/README.md) 或 [Boot 4](../../test/boot4/README.md) 时，兼容宿主复用本目录的源码和资源。详细步骤见[登录和验证权限](../../test/README.md#登录和验证权限)与[运行测试](../../test/README.md#运行测试)。
