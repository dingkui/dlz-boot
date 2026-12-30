# DLZ Boot 工程结构与依赖边界

应用从 `demo/admin` 启动，业务代码放在 `demo/app-demo`。开发新项目时可以复制这两个模块，给业务应用换名，在宿主里选择需要的 starter、系统能力和扩展。

## 目录结构

```text
dlz-boot/
├── pom.xml                          父 POM、模块聚合和依赖版本管理
├── core/
│   ├── core/                        业务契约、接口、模型和鉴权注解
│   └── web/                         通用 Web 能力和自动配置
├── addon/
│   └── swagger/                     OpenAPI 文档和分组，共享源码
├── app/
│   └── sys/                         内置管理应用，共享源码和数据脚本
├── starters/
│   ├── dlz-boot2-starter/           按需构建的 All-in-One 兼容包
│   ├── dlz-boot3-starter/           Boot 3 依赖聚合入口
│   └── dlz-boot4-starter/           Boot 4 基础包、适配代码和 compat.xml
│       ├── sys/                     Boot 4 SYS 的构建配置
│       └── swagger/                 Boot 4 文档组件的构建配置
├── demo/
│   ├── admin/                       默认 Boot 3 宿主、配置、SQLite、示例页面
│   └── app-demo/                    待办、个人资料、地址簿和业务 SQL
├── test/
│   ├── src/test/java/               三个版本共用的集成用例
│   ├── boot2/                       Boot 2 验证宿主
│   ├── boot4/                       Boot 4 验证宿主
│   └── starter/                     纯 starter 和无 SYS 业务验证
├── docs/                            使用说明、数据库脚本和迁移指南
├── Dockerfile                       编译或选用本地 Demo JAR
└── compose.yaml                     本地演示环境
```

## 版本管理和打包

[根 POM](../pom.xml) 的 `dependencyManagement` 集中管理 DLZ 组件和配套库版本。继承它的框架模块只声明依赖，各 starter 按需覆盖 Spring Boot 基线。外部应用可以保留自己的 Spring Boot 父 POM，给直接使用的 DLZ Boot 依赖指定同一个 `dlz.boot.version`，参见 [Admin POM](../demo/admin/pom.xml)。无需额外导入版本清单。

| 宿主 | 基础入口 | 可选 SYS | 可选 Swagger |
| --- | --- | --- | --- |
| Boot 3.3.13 | [dlz-boot3-starter](../starters/dlz-boot3-starter/pom.xml) | [dlz-boot-app-sys](../app/sys/pom.xml) | [dlz-boot-plugin-swagger](../addon/swagger/pom.xml) |
| Boot 4.0.0 | [dlz-boot4-starter](../starters/dlz-boot4-starter/pom.xml) | [dlz-boot4-app-sys](../starters/dlz-boot4-starter/sys/pom.xml) | [dlz-boot4-plugin-swagger](../starters/dlz-boot4-starter/swagger/pom.xml) |
| Boot 2.7.18 | [dlz-boot2-starter](../starters/dlz-boot2-starter/pom.xml) | 内置 | 内置 |

根 POM 分别聚合每个打包模块。Boot 3、4 的 `sys/` 和 `swagger/` 各自生成独立 JAR，基础 starter 不依赖这两个包。Boot 3 的 SYS 和 starter 分别依赖 [dlz-boot-web](../core/web/pom.xml)，Boot 4 的 SYS 依赖 Boot 4 starter。Swagger 可单独引入。

- [Core](../core/core/src/main/java/com/dlz/boot/base/) 单独生成 `dlz-boot-core`。Boot 3、4 共享契约，按各自版本编译 [Web](../core/web/src/) 的认证拦截、异常、日志、缓存和配置。
- [SYS](../app/sys/) 只维护一份实现。Boot 3 直接编译，Boot 4 使用 [compat.xml](../starters/dlz-boot4-starter/compat.xml) 在 `target` 目录生成适配源码，处理 Jackson 3 序列化注解等差异。
- [Swagger](../addon/swagger/) 共用分组和鉴权逻辑。Boot 3 由 Knife4j 的 Jakarta starter 集成，Boot 4 由 springdoc 3 和 Knife4j UI 组合提供。通过类路径下的 `META-INF/dlz/swagger-groups` 接收应用自报的分组，每行写 `包名 分组名`，编码为 UTF-8。
- Boot 2 由 [assemble.xml](../starters/dlz-boot2-starter/assemble.xml) 合并 Core、Web、SYS 和 Swagger，转换 Servlet、Validation 和 springdoc 的 API。主线应用无须引入该包。

## 业务和宿主

[示例业务](../demo/app-demo/) 编译成普通 JAR。编译时的框架、数据库和 OpenAPI 注解依赖标为 `provided`。三版宿主运行同一个业务 JAR，各自决定运行时用哪个 starter。公共测试使用宿主的实际 Spring Boot 版本验证登录、授权、文档和业务流程。

[默认宿主](../demo/admin/) 负责启动和选择 SYS、Swagger、SQLite，持有系统初始化配置。[Boot 2](../test/boot2/pom.xml) 和 [Boot 4](../test/boot4/pom.xml) 复用相同启动源码和资源。Maven 构建时填入各版端口、文档标题和页面中的版本号。Boot 3 直接由 Admin 运行测试。Demo 和测试模块跳过 Maven 仓库发布。

[隔离测试](../test/starter/app-without-sys/pom.xml) 直接依赖相同的业务 JAR，仅加载 [demo.sql](../demo/app-demo/src/main/resources/db/demo.sql)，验证没有 SYS 和系统表时的会话身份、显示名称、授权与待办分页。

| 业务需要 | 放在哪里 |
| --- | --- |
| 取当前身份、判断权限、按 ID 查名称、取字典和系统参数 | Core 定义接口，Web 提供轻量默认实现，宿主可以替换 |
| 维护用户、密码、角色、菜单、字典和对应数据表 | SYS 或宿主接入的管理系统 |
| 业务数据模型、控制器、业务模块间调用和业务 SQL | 各自的 App 内 |
| 选择组件、数据库、运行配置和启动入口 | 宿主 Admin |

App 内部的模块可直接调用。业务代码需要用户姓名时注入 `UserProvider`，需要维护用户时进入管理应用。跨 App 查询不引用 SYS 的 User 实体、内部缓存或表。迁移项目时复制业务包和对应的资源、测试，修改包名、组件扫描范围及文档分组。

## 同一份业务代码

```java
// 通过构造器注入 CurrentUser、UserProvider、DeptProvider。
var me = current.require();
var displayName = users.name(me.getUserId()).orElse(me.getName());
boolean canEdit = current.hasPermission("task_edit");
Map<Long, String> labels = departments.names(departmentIds);
```

[ProfileController](../demo/app-demo/src/main/java/com/dlz/example/app/demo/controller/ProfileController.java) 的 `GET /demo/me` 从认证身份取得用户 ID 和部门 ID。显示名称只用于展示。编辑和删除等操作在服务端通过 `@PreAuth` 再次校验权限。

## 选择宿主能力

1. **轻量宿主**按 Spring Boot 版本引入 `dlz-boot3-starter` 或 `dlz-boot4-starter`。宿主验证身份后将 `TokenUser` 放入服务端会话。角色与权限来自会话，字典和参数来自指定配置段。未配置的用户、部门和字典返回空结果，缺少参数可由调用方给出默认值。Base 默认不写日志表。
2. **已有用户体系**可以逐个声明同类型 Bean。比如只替换用户查询，部门仍来自配置。宿主 Bean 优先，接着是 SYS 实现，最后是 Base 的默认实现。身份解析、角色和权限要使用同一套可信标识。
3. **使用内置管理**时保留 starter，在宿主中追加[对应的 SYS 应用](../README.md#选择-starter)，配置 JDBC、系统表和 JWT 密钥。默认使用系统账号、JWT 和菜单权限。需要 OpenAPI 文档时再引入 Swagger。

以上三种组合面向 Boot 3 和 Boot 4。仍在使用 Boot 2.7.18 的项目可通过 `-Pboot2` 构建 [dlz-boot2-starter](../starters/dlz-boot2-starter/README.md)，其兼容包已包含 SYS。

```yaml
dlz:
  boot:
    directory:
      users:
        9: Alice
      departments:
        3: 研发部
    dictionaries:
      order:
        paid: 已支付
    parameters:
      order.limit: "20"
```

若只需要纯业务服务的跨版本契约，可以单独依赖 `top.dlzio:dlz-boot-core`。它保留 DLZ Kit 和 Spring Core 的基础类型，不会自动注册控制器或创建数据源。Boot 3 和 Boot 4 的 HTTP 项目通常引入对应的 starter 即可。基础 starter 不依赖 SYS。待办还用到 DLZ DB、JDBC、数据库驱动、Lombok 和 OpenAPI 注解，独立工程的依赖可参考[验证工程 POM](../test/starter/app-without-sys/pom.xml)。

## 代码生成与业务运行

在受控开发环境中，SYS 宿主可设置 `dlz.boot.app.code.enabled=true` 启用[代码生成管理](../app/sys/CODE.md)。模板保存在数据库中，初始内容见 [code-templates.sql](../app/sys/src/main/resources/db/code-templates.sql)。Demo 显式开启此功能，但只允许访问受权限保护的配置列表 `GET /ge/code/list`。

生成的 Java 控制器通过 Base 的 `@PreAuth` 和 DLZ-DB 访问业务数据，可以打包进独立 App。若选择由 SYS 的 GE 接口处理请求，宿主还需提供相应的资源配置和权限。

## 查询与缓存

- 单个 ID 用 `name(id)`。SYS 按 ID 缓存名称，沿用 `ICache` 的内存或 Redis 后端。用户和部门写入流程负责清除相应缓存。绕过服务直接修改数据库时须同步失效。
- 列表页收集 ID 后调用 `names(ids)`。SYS 去重后每批最多 500 个 ID，只查 ID 和名称。批量查询直接读库，不逐行读 Redis，也不缓存任意组合。缺失和已删除的记录不返回。
- 字典通过 `entries(code)` 一次读取，参数通过 `find(key)` 或 `getInt(key, fallback)` 获取。按需加载和失效策略属于实现层。Core 不要求所有读操作都经过缓存。
- Web 请求只解析一次当前身份，通用查询没有额外的请求级缓存。认证、权限与名称查询相互独立。

## 验证

在仓库根目录执行以下命令。依次构建默认宿主、验证业务脱离 SYS 运行、验证主线版本和验证全部版本。

```shell
mvn -Pdemo -pl demo/admin -am package
mvn -Ptest -pl test/starter/app-without-sys -am test
mvn -Ptest verify
mvn "-Pboot2,test" verify
```

切换源码目录后，首次构建应清理旧的生成源码和编译输出。确保待清理的示例 JAR 没有在运行，或用 `-Ddemo.build.path=target/refactor` 选择独立的示例构建目录。
