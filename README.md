# DLZ Boot 7

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

主线以 Spring Boot 3.3.13 为开发基线，兼容 Spring Boot 4.0.0。使用 JDK 17 和 DLZ Kit 6.8.0。Boot 3 和 4 各提供一个 starter，默认只装配基础能力（Base）。需要系统管理时，宿主另行添加内置应用 SYS。应用可以继续使用自有父工程，无需扫描整个 `com.dlz.boot`。应用名、环境、端口和数据源均由宿主设置。

DLZ Boot 的 starter、功能模块及依赖的 `dlz-kit:6.8.0`、`dlz-db:8.0.0` 使用同一个 groupId `top.dlzio`。若 Maven Central 尚无所需的新坐标，请按下文的构建范围在本地安装。完整文档索引见 [docs/README.md](docs/README.md)。

## 选择 starter

| Spring Boot | starter | SYS 的接入方式 |
| --- | --- | --- |
| 2.7.18 | [dlz-boot2-starter](starters/dlz-boot2-starter/README.md) | All-in-One，已包含 SYS 和 Swagger |
| 3.3.13 | [dlz-boot3-starter](starters/dlz-boot3-starter/pom.xml) | [dlz-boot-app-sys](app/sys/pom.xml) |
| 4.0.0 | [dlz-boot4-starter](starters/dlz-boot4-starter/pom.xml) | [dlz-boot4-app-sys](starters/dlz-boot4-starter/sys/pom.xml) |

按宿主版本选择同一行的依赖。Boot 3 和 4 只引入 starter 就能使用 Session 认证、权限检查、日志和异常处理，无需 SYS、数据库或 Redis。旧坐标的替换方式见[迁移指南](docs/migration/6-to-7.md)。这两个版本均使用 `jakarta.servlet`。Boot 4 的 Web 层使用 Jackson 3 处理 JSONMap、树节点和大整数。

仍需运行 Spring Boot 2.7.18 的项目，可按需构建 [Boot 2 All-in-One 兼容包](starters/dlz-boot2-starter/README.md)。它合并 Core、Web、SYS 和 Swagger，默认构建不包含此模块。

## 从源码构建

本节供框架二次开发或本地联调使用。使用已发布的 Kit 6.8.0 和插件。若使用本地源码，先在 `dlzio/dlz-kit` 执行 `mvn install`。本仓库为独立 Maven 工程（根 POM 不继承外部 `dlz.parent`），克隆后直接在本仓库根目录执行下列命令。Boot 7 已移除对 dlz-spring 的依赖。

| 命令 | 构建范围 |
| --- | --- |
| `mvn package` | 构建 Core、Boot 3 和 4 的 starter、SYS 和 Swagger，执行模块测试，默认不构建示例 |
| `mvn install` | 将框架安装到本地 Maven 仓库，供其他应用使用 |
| `mvn -Pdemo -pl demo/admin -am package` | 构建 Boot 3 可执行示例及其依赖 |
| `mvn -Pboot2 -pl starters/dlz-boot2-starter -am install` | 仅安装 Boot 2 兼容包和父 POM |
| `mvn -Ptest verify` | 验证 Boot 3 和 4 的框架、独立业务包和完整示例 |
| `mvn "-Pboot2,test" verify` | 在主线验证基础上增加 Boot 2 兼容包和示例测试 |

默认导入 Maven 工程即可在 IDE 中运行模块测试。根目录执行 `mvn test` 运行主线模块测试，执行 `mvn -pl core/web -am test` 单独验证 Web 及其依赖。仅打包时可加 `-DskipTests`。

Maven 的 `demo` profile 引入默认示例。`test` 已包含 `demo` 和兼容性测试，增加 `boot2` 后还会验证 Boot 2。示例和测试模块均跳过 install 和 deploy。首次切换分支或升级模块结构，建议先清理旧的 `target`。

### 运行带权限的待办示例

[demo/admin](demo/admin/README.md) 是 Spring Boot 3 启动入口，在 POM 中装配 starter、SYS、Swagger 和 [demo/app-demo](demo/app-demo/) 业务模块。Boot 2 和 4 的[兼容性测试](test/README.md)复用同一套入口、配置和业务代码。待办模块使用 SYS 的账号、角色菜单和 JWT，通过 DLZ-DB 访问 SQLite。示例默认只监听 `127.0.0.1`，每次启动都会重建内存数据库并生成新的签名密钥。以下命令只构建和启动 Boot 3 示例。

```sh
mvn -Pdemo -pl demo/admin -am package
java -jar demo/admin/target/dlz-boot-demo-admin-7.0.0.jar
```

打开 [团队待办](http://127.0.0.1:18703/)、[Knife4j 接口文档](http://127.0.0.1:18703/doc.html)、[Swagger UI](http://127.0.0.1:18703/swagger-ui/index.html) 或 [OpenAPI JSON](http://127.0.0.1:18703/v3/api-docs)。按[示例说明](test/README.md)分别用管理员、只读成员登录，验证待办增删改查、菜单路由和开发配置列表。仅验证 Base 独立启动时使用 `mvn -Ptest -pl "test/starter/boot3,test/starter/boot4" -am test`。

### 用 Docker 运行 SQLite 示例

在本仓库根目录执行以下命令。默认构建 Boot 3，打开[团队待办](http://127.0.0.1:18730/) 或 [Knife4j 接口文档](http://127.0.0.1:18730/doc.html)。按 `Ctrl+C` 停止，执行 `docker compose down` 清理容器。

```sh
docker compose up --build
```

[Compose](compose.yaml) 只启动一个 Java 服务。容器使用 `docker` 配置监听 `0.0.0.0:8080`，宿主机只发布到 `127.0.0.1`。SQLite 内存库随应用启动自动初始化，无需 MySQL、数据库容器或数据卷。重启后待办和账号恢复初始状态，旧令牌失效。示例账号公开，请保留本机端口绑定。容器禁止同时启用匿名地址簿 `crud-demo`。

[Dockerfile](Dockerfile) 使用 BuildKit，可独立构建。以下示例选择 Boot 4，`BOOT_MAJOR` 默认取 `3`，也可选 `4`。设置为 `2` 会启用 All-in-One 兼容构建。镜像包含待办模块和自带的简单页面，构建过程无需 DLZ Boot UI。

```sh
docker build --build-arg BOOT_MAJOR=4 -t dlz-boot-demo:boot4 .
docker run --rm -p 127.0.0.1:18730:8080 dlz-boot-demo:boot4
```

源码构建需要容器内的 Maven 能下载 DLZ Kit、DLZ DB 等依赖。需要自定义仓库时，可给 `docker build` 加上 `--secret id=maven_settings,src=/path/to/settings.xml`。如果依赖仅安装在本机，先用本机 Maven 打包，再用 `local` 阶段复制可执行 JAR。以 Boot 3 为例，其他版本请按[对应的构建命令](test/README.md#只运行一个版本)生成 JAR，再设置相同的 `BOOT_MAJOR`。

```sh
mvn -Pdemo -pl demo/admin -am -DskipTests clean package
docker build --target local --build-arg BOOT_MAJOR=3 -t dlz-boot-demo:boot3 .
docker run --rm -p 127.0.0.1:18730:8080 dlz-boot-demo:boot3
```

使用 Compose 时可以通过环境变量选择 `BOOT_MAJOR`（默认 `3`）、`DEMO_PORT`（默认 `18730`）和 `DEMO_TARGET`（默认 `demo`，使用本机打包的 JAR 时设为 `local`）。

### 可选的 DLZ CRUD 地址簿

地址簿是独立的匿名 CRUD 示例。以下以 Boot 3 为例。已有 DLZ CRUD 的 `offline` 目录时，可将地址簿、设计器与指南一起打入本地示例。先在前端项目执行 `npm ci` 和 `npm run build`，再在本仓库根目录执行以下命令。将前端路径改成实际的绝对路径。

```sh
mvn -Ptest -pl demo/admin -am "-Ddlz.crud.ui=/path/to/dlz-crud/offline" "-Dtest=DemoApplicationTest,CrudDemoTest" "-Dsurefire.failIfNoSpecifiedTests=false" package
java -jar demo/admin/target/crud-ui/dlz-boot-demo-admin-7.0.0.jar --spring.profiles.active=crud-demo --server.port=18707
```

- [地址簿](http://127.0.0.1:18707/dlz-crud/boot.html) 使用 `/demo/crud/address` 和 `/demo/crud/region/select`，可以实际新增、查询、编辑和删除测试数据。[设计器](http://127.0.0.1:18707/dlz-crud/designer.html?example=boot) 可导出 Vue 或静态页面。
- 指定 `dlz.crud.ui` 才打包前端。Spring 环境 `crud-demo` 额外启用地址簿控制器。待办接口仍按 SYS 权限校验。进程退出后丢弃数据。已有的系统登录、权限规则和业务数据库均无需修改。
- 已开放区划接口的 SYS 业务应用可直接用 `bootRegionColumns()` 接入已登录的 `GET /ma-system/region/select?code=00`。上级编码为 `0` 时传入 `{ root: '0' }`。业务库应事先具备区划数据。本地 demo 只开放示例区划接口 `/demo/crud/region/select`。详见[接入指南](http://127.0.0.1:18707/dlz-crud/guide.html#boot)。

## 业务应用接入

框架内部通过[根 POM](pom.xml) 的 `dependencyManagement` 统一管理依赖版本。业务项目继续使用自己的 Spring Boot parent 或依赖管理，在直接引入的 DLZ 依赖上指定版本。下面以 Spring Boot 3 为例，使用同一个属性管理 starter 和可选模块的版本。

```xml
<properties>
    <dlz.boot.version>7.0.0</dlz.boot.version>
</properties>
<dependencies>
    <dependency>
        <groupId>top.dlzio</groupId>
        <artifactId>dlz-boot3-starter</artifactId>
        <version>${dlz.boot.version}</version>
    </dependency>
</dependencies>
```

上面的配置使用 Session 认证。若需要系统账号、角色菜单和 JWT，在同一份 `<dependencies>` 中追加以下 SYS 依赖，并按[切换到 SYS](#切换到-sys)配置数据库和密钥。

```xml
<dependency>
    <groupId>top.dlzio</groupId>
    <artifactId>dlz-boot-app-sys</artifactId>
    <version>${dlz.boot.version}</version>
</dependency>
```

## Core、Addon 和 App

| 目录 | 职责 |
| --- | --- |
| [core/core](core/core) | 跨版本契约 `dlz-boot-core`，包括身份、权限、用户和部门名称、字典、参数、错误码和日志注解 |
| [core/web](core/web) | 各版本的共享实现，负责 Web、异常、日志、会话认证、配置查询、缓存、文件和 Excel。默认无需 SYS、数据库和 Redis |
| [addon/swagger](addon/swagger) | 可选的 OpenAPI 3、Knife4j 和 Swagger UI，可独立引入 |
| [app/sys](app/sys) | 内置管理应用，用 JWT、角色菜单和系统表实现 Core 接口，维护用户、部门、授权等数据 |
| [GE 代码管理](app/sys/CODE.md) | SYS 内置的代码工具，按需启用。使用数据库模板生成 DLZ-DB 源码、DLZ CRUD option、查询和权限 |
| [starters](starters/) | Boot 3 依赖聚合、Boot 2 和 4 兼容构建 |
| [demo/admin](demo/admin/README.md) | 启动入口、环境配置、依赖组装和演示页面 |
| [demo/app-demo](demo/app-demo/) | 独立业务模块，包含待办、地址簿与业务表脚本 |
| [test](test/README.md) | 跨版本集成测试和无 SYS 的业务验证 |

Boot 2 直接合并源码构建 All-in-One。Boot 3 由 [Web](core/web/pom.xml)、[SYS](app/sys/pom.xml) 和 [Swagger](addon/swagger/pom.xml) 独立编译，starter 聚合 `dlz-boot-web`。Boot 4 的 Web 和 SYS 通过 [compat.xml](starters/dlz-boot4-starter/compat.xml) 在各模块的 `target` 生成适配源码。Boot 3、4 的 SYS 和 Swagger 分别打包，单独引入 starter 不会引入这两个模块。

业务工程可以复制 `demo/app-demo` 并改为自己的应用名。包内模块可以直接调用，跨应用的基础数据查询走 Core。参见[业务应用接入和独立运行验证](docs/architecture.md)。

### 可选模块

可选模块和 starter 使用相同版本。Swagger 可以独立于 SYS 使用，代码生成工具由 SYS 提供。

| Spring Boot | SYS | Swagger | 文档组件 |
| --- | --- | --- | --- |
| 3.3.13 | [dlz-boot-app-sys](app/sys/pom.xml) | [dlz-boot-plugin-swagger](addon/swagger/pom.xml) | Knife4j OpenAPI 3 Jakarta |
| 4.0.0 | [dlz-boot4-app-sys](starters/dlz-boot4-starter/sys/pom.xml) | [dlz-boot4-plugin-swagger](starters/dlz-boot4-starter/swagger/pom.xml) | springdoc 3.0 + Knife4j UI |

在受控开发环境中通过 `dlz.boot.app.code.enabled=true` 启用[代码生成和模板管理](app/sys/CODE.md)。各版本的依赖组合见 [Boot 3](demo/admin/pom.xml) 和 [Boot 4](test/boot4/pom.xml)。

### 使用 Knife4j 调试接口

Boot 3 和 Boot 4 共用同一套配置。引入对应版本的 Swagger 插件后，打开 `/doc.html` 使用中文 Knife4j，也可以访问 `/swagger-ui/index.html` 或下载 `/v3/api-docs`。新版使用 OpenAPI 3，原有的 `dockers` 包名与中文分组写法仍可使用。

```yaml
dlz:
  boot:
    swagger:
      enable: true
      title: 订单服务
      version: "1.0.0"
      dockers:
        - "com.example.order.admin 后台接口"
        - "com.example.order.api 前端接口"
```

- 引入 SYS 后自动提供“系统模块”。App 也可通过 [分组声明文件](app/sys/src/main/resources/META-INF/dlz/swagger-groups) 提供自己的分组。同名业务组可以写多行，合并扫描不同包。未配置 `dockers` 时，用 `base-packages` 指定“业务接口”的包范围，留空时扫描应用接口。可用 `base-path` 和 `exclude-path` 筛选分组路径。分组仅用于整理文档，完整 JSON 不受分组过滤。
- 在“系统模块 → 授权接口 → 获取认证令牌”中提交登录表单。在文档授权中填入 `jwt-auth` 的完整请求头值 `bearer <infos.access_token>`。登录和验证码无需 JWT，其他接口以应用实际权限为准。参见[示例调试步骤](test/README.md#登录和验证权限)。
- 新代码使用 OpenAPI 3 的 `@Tag`、`@Operation`。旧代码的 `@Api(tags=...)` 和 `@ApiOperation(value=..., notes=...)` 可继续提供中文标签和说明。需要隐藏的控制器或方法使用 `@Hidden`。
- 文档账号由 `dlz.boot.swagger.basic` 配置，只保护文档页面与数据。它和调用业务接口的 JWT 各自独立。插件不会改写业务权限，DLZ 登录拦截器的文档放行路径见[完整配置示例](docs/examples/plugin-swagger/application-swagger.yml)。生产环境无需文档时设置 `dlz.boot.swagger.enable=false`，应用其他静态页面仍可访问。

### 只用数据库，不引入 sys

在 starter 之外加入下列依赖，提供 JDBC 驱动和 `spring.datasource.*`。DB 8 starter 自带自动配置，可使用 `BaseDbController`、分页和数据库工具。仅在使用日志落库时才需要对应日志表。

```xml
<dependency>
    <groupId>top.dlzio</groupId>
    <artifactId>dlz-db-spring-boot-starter</artifactId>
    <version>8.0.0</version>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
```

### 从拆分版升级

新版 `dlz-boot-core` 仅提供公共契约。旧版 Web、认证、日志、缓存、文件和 Excel 等能力由 Base 提供。移除原子模块依赖，选择对应 starter。鉴权注解统一使用 `com.dlz.boot.base.auth.annotation.PreAuth`。只使用通用工具的非 Web 工程可直接依赖 `top.dlzio:dlz-kit:6.8.0`。只使用日志的老应用需核对基础认证规则，避免原公开接口变成需要登录。

## 同一套业务接口

```yaml
dlz:
  boot:
    directory:
      users:
        42: Alice
      departments:
        3: 研发部
    dictionaries:
      order:
        paid: 已支付
    parameters:
      order.limit: "10"
```

```java
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.ParameterProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class Orders {
    private final DictionaryProvider dictionaries;
    private final ParameterProvider parameters;

    Orders(DictionaryProvider dictionaries, ParameterProvider parameters) {
        this.dictionaries = dictionaries;
        this.parameters = parameters;
    }

    @PreAuth("hasPermission('order:read')")
    @GetMapping("/orders")
    public String orders() {
        return dictionaries.find("order", "paid").orElse("paid")
                + " / " + parameters.getInt("order.limit", 10);
    }
}
```

无 sys 时，应用完成用户校验后才把可信身份放入服务端会话。角色和权限由应用授予。基础模块不提供预设账号或登录页面。

```java
TokenUser user = new TokenUser();
user.setUserId(42L);
user.setAccount("alice");
user.setRoles(List.of("reader"));
user.setPermission(List.of("order:read"));
request.getSession().setAttribute(SessionUserExtractor.SESSION_USER, user);
```

引入 starter 后，普通控制器默认需要登录。使用 `@PreAuth("permitAll()")` 公开方法，或通过 `dlz.boot.secure.skip-url` 放行未声明权限的路径。方法注解优先于类注解。未登录返回 HTTP 401，权限不足返回 403。

| 接口 | 轻量实现 | sys 实现 |
| --- | --- | --- |
| `ITokenUserExtractor` | 服务端 Session | 请求头 `jwt-auth` 或同名 Cookie 中的 JWT |
| `RoleProvider` | 用户角色别名 | 系统角色、管理员规则 |
| `PermissionChecker` | 用户权限码集合 | 角色菜单和权限码、管理员规则 |
| `UserProvider` | `dlz.boot.directory.users` | 按 ID 查询用户名称 |
| `DeptProvider` | `dlz.boot.directory.departments` | 按 ID 查询部门名称 |
| `DictionaryProvider` | `dlz.boot.dictionaries` | 系统及业务字典缓存 |
| `ParameterProvider` | `dlz.boot.parameters` | 系统参数缓存 |

业务中注入 `CurrentUser` 可用 `require()` 获取当前用户，或通过 `hasPermission("order:read")` 检查权限。使用 `users.name(42L)` 查单个名称，列表页传入 `users.names(ids)` 批量取名。

每个接口可独立声明应用自己的 Bean，优先顺序为应用、sys、轻量实现。默认字典查不到返回空集合，参数缺失可由调用方指定默认值。业务参数只读取指定配置段。替换身份来源时应提供所选角色和权限实现需要的字段。

## 切换到 sys

Boot 2 已内置 SYS。Boot 3 和 4 保留 starter，按[版本对照表](#选择-starter)添加对应的 SYS 应用。宿主需提供 JDBC 驱动、数据源、已有系统表及独立的 JWT 签名密钥。密钥至少 32 字节，通过外部密钥配置注入。缺失时启动失败。令牌不再从 URL 查询参数读取。系统 SQL 资源会加入应用的 SQL 搜索路径。

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
dlz:
  boot:
    jwt:
      sign-key: ${DLZ_JWT_SIGN_KEY}
```

### 数据库与账号迁移

- **新建空库**可选 [MySQL 初始化脚本](docs/database/db.sql) 或 [SQLite 初始化脚本](docs/database/db-sqlite.sql)。含删除表语句，切勿在存量库执行。使用初始化数据的应用请在对外开放前更换示例账号密码、检查初始密码参数和管理员权限。
- **已有 MySQL 8 库**先备份，在副本上通过 mysql 客户端选定目标库，执行 [升级脚本](docs/database/mysql-6-to-7.sql)。需要建表、修改表及创建、调用和删除存储过程的权限。脚本修改删除标记列、扩展密码字段、补齐日志及其他缺失的系统表和字段，保留旧库的附加表。正式切换前应停写，DDL 会隐式提交，旧版仍使用 `is_deleted`，请预留备份恢复窗口。脚本不会自动运行。
- 若表中同时存在 `is_deleted` 和 `deleted`，脚本会中断。核对数据并解决冲突。如果上次执行留下了同名过程，确认它是此次生成的 `dlz_upgrade_boot7` 后再清理并重试。SQLite 初始化脚本不承担存量 SQLite 数据迁移。
- 新密码使用 BCrypt 存储。旧版 40 位摘要可继续用原登录方式校验。客户端改用 64 位 SHA-256 摘要时，首次登录还需提交旧格式的 `legacyPwd`，成功后升级该记录。兼容 128 位带盐格式。`pwdExpired` 为密码到期提示，`account.passwordExpireDays` 默认 90，未记录改密时间会提示过期。
- 重置密码优先使用 `account.initPassword` 和可选的 `account.passwordRandom`。未配置初始密码时会随机生成。导入新账号若未配置初始密码，可通过管理员重置流程交付初始密码。覆盖导入保留原密码。区划覆盖导入只更新同编码记录，保留未导入的区划。

### JWT 会话

默认无状态，退出清除 Cookie，已发出的令牌到期前仍可校验。需要主动失效时设置 `dlz.boot.jwt.state=true`。此时刷新会替换旧的一对令牌，退出会注销本次会话。`dlz.boot.jwt.single=true` 会开启会话记录并限制同一用户只保留最新一次登录。签发令牌对使用 `TokenUtil.issue(user)`。

默认会话缓存位于进程内，重启后有状态会话失效。多实例部署需提供共享 `ICache`，同时处理跨节点的刷新和注销并发。目前测试覆盖单进程。

## 日志与任务

无论是否引入 sys，默认都不向 `sys_log_api`、`sys_log_error`、`sys_log_usual` 写入。可用 `@EventListener` 监听 `ApiLogEvent`、`ErrorLogEvent`、`UsualLogEvent`。事件包含当前操作人和跟踪标识，默认不采集请求参数和请求体。注入 `UsualLogPublisher` 后可调用 `publishEvent("INFO", "order.created", "创建订单")`。调用方负责对自定义内容脱敏。

需要落库时，按上面的方式接入数据库或引入 sys，准备三张日志表，并明确设置 `dlz.boot.log.db-enabled=true`。`dlz.boot.log.api-log` 和 `dlz.boot.log.error-log` 控制对应事件的产生。sys 可通过 `GET /ma-log/usual/detail?id=...` 和 `GET /ma-log/usual/list` 查询已有普通日志。`/ma-auth/loginCheck` 维护的是用户在线状态表 `sys_login_log`，独立于日志落库开关。

异步及定时任务通过 `dlz.boot.async-enabled`、`dlz.boot.scheduling-enabled` 分别启用，默认关闭。

## 迁移与验证

- 原来使用 `BaseController` 里的 DB 方法时改为继承 `BaseDbController`。文件上传、下载辅助方法位于文件插件的 `FileController`。数据库查询迁移至 DB 8。
- 当前环境配置样本见 [docs/examples](docs/examples/)，按需拷入业务应用调整。避免直接照搬示例中的放行列表与环境参数。从 6.x 升级的完整差异清单见 [6.x → 7 升级指南](docs/migration/6-to-7.md)。
- [无系统库的应用测试](core/web/src/test/java/example/BaseApplicationTest.java) 与 [系统接入测试](app/sys/src/test/java/example/SystemApplicationTest.java) 演示身份、字典和权限的切换。[日志落库测试](core/web/src/test/java/example/LogDatabaseTest.java) 验证开关及三张日志表。

## 缓存和 HTTP 迁移

缓存已并入 base。默认使用内存，应用提供的 ICache 优先。按需设置 `dlz.cache.anno=true` 开启缓存注解，注解位于 `com.dlz.boot.cache` 下。

### 从内存切换到 Redis

已有 base 的应用只需添加 `top.dlzio:dlz-redis:6.8.0`，在 `application.yml` 配置并重启。

```yaml
dlz:
  cache:
    type: redis
  redis:
    host: 127.0.0.1
    port: 6379
    prefix: shop.prod
```

注入 `ICache`，使用 `cache.put("orders", "42", "paid", 60)` 缓存 60 秒，再用 `cache.get("orders", "42", String.class)` 读取。仅缓存无需启用队列。原 `dlz.cache.redis.*` 独立连接配置仍可使用。详见 [缓存配置、Bean 回读、注解、前缀迁移和验证](docs/base/cache.md)。

队列及定时器使用相同的 Kit 插件，另需启用 `@EnableRedisQueue`。参见 [Redis 队列和定时器](docs/base/redis.md)。请核对宿主最终解析的 Jedis 版本。若宿主覆盖了插件的依赖版本，可在业务项目的 `dependencyManagement` 中显式指定 `redis.clients:jedis:5.0.2`。

### HTTP 迁移

HTTP 调用迁移至 Kit 的 `Http.GET.send(url)` 或 `Http.POST.url(url).json(data).execute()`。GA 使用 Java 17 HttpClient 处理 PATCH 等请求。目标地址由服务端 `dlz.boot.ga.host` 指定，客户端请求头不能覆盖。

## 本机验证

`mvn -Ptest verify` 覆盖 Boot 3 和 Boot 4 的独立应用启动、基础认证、内存缓存、SQLite 日志与系统测试，以及共享示例中的 SYS 登录、GE 代码配置列表、OpenAPI 文档和待办权限。独立应用的[同一组 HTTP 测试](test/starter/src/test/java/example/StarterApplicationTest.java)直接验证不带 sys、DB、Redis 的类路径。使用隔离的本机 Redis 7 测试库，额外传入 `"-Ddlz.test.redis.port=端口号"` 可执行 Redis 缓存和队列集成测试。未提供端口时跳过仅依赖外部 Redis 的用例。

## 文档导航

- [文档总索引](docs/README.md)
- [base 模块使用手册（20 篇）](docs/base/README.md)
- [缓存（内存 / Redis 切换与缓存注解）](docs/base/cache.md) · [Redis 队列与定时器](docs/base/redis.md)
- [数据库脚本说明](docs/database/README.md) · [6.x → 7 升级指南](docs/migration/6-to-7.md)
- [配置样例](docs/examples/)（`app-sys` / `demo` / `plugin-swagger`）

## 参与贡献与许可证

- 贡献代码与反馈问题前请阅读 [CONTRIBUTING.md](CONTRIBUTING.md)。
- 本项目基于 [Apache License 2.0](LICENSE) 开源（与 dlz 系列其他项目保持一致，各发布模块 POM 已自带或继承许可证声明）。
