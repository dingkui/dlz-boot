# 参与贡献（Contributing）

感谢关注 DLZ Boot。提交代码、文档或问题反馈前，请先阅读本说明。

## 1. 环境与构建

- **JDK 17+**
- **Maven 3.8+**
- 框架依赖的 `dlz-kit`、`dlz-db` 等组件版本统一维护在[根 POM](pom.xml)。

常用命令（在包含 `pom.xml` 的本仓库根目录执行）：

| 命令 | 作用 |
| --- | --- |
| `mvn package` | 构建 Core、Boot 3 和 4 的 starter、SYS 和 Swagger，执行模块测试，默认不构建示例 |
| `mvn install` | 将框架安装到本地 Maven 仓库，供其他应用使用 |
| `mvn -Pdemo -pl demo/admin -am package` | 构建 Boot 3 可执行示例及其依赖 |
| `mvn -Pboot2 -pl starters/dlz-boot2-starter -am install` | 仅安装 Boot 2 兼容包和父 POM |
| `mvn -Ptest verify` | 验证 Boot 3 和 4 的框架、独立业务包和完整示例 |
| `mvn "-Pboot2,test" verify` | 在主线验证基础上增加 Boot 2 兼容包和示例测试 |

默认导入 Maven 工程即可在 IDE 中运行模块测试。根目录执行 `mvn test` 运行主线模块测试，执行 `mvn -pl core/web -am test` 单独验证 Web 及其依赖。仅打包时可加 `-DskipTests`。

Maven 的 `demo` profile 引入默认示例。`test` 已包含 `demo` 和兼容性测试，增加 `boot2` 后还会验证 Boot 2。示例和测试模块均跳过 install 和 deploy。首次切换分支或升级模块结构，建议先清理旧的 `target`。

## 2. 模块与代码修改位置

- [starters/](starters/) 按 Spring Boot 主版本平铺。主线 `dlz-boot3-starter` 和 `dlz-boot4-starter` 均须支持无 SYS 的独立启动。
- **跨版本契约**放在 `core/core/src`，不得依赖 Servlet、数据库或具体 App。保留公共包名，业务代码可移植性由 [独立装配测试](test/starter/app-without-sys/) 验证。
- **Boot 2 兼容 starter** 通过 `-Pboot2` 按需构建，包含 SYS。新增共享源码目录、自动配置清单或版本相关 API 时，核对 [assemble.xml](starters/dlz-boot2-starter/assemble.xml) 和 [dlz-boot2-starter 验证步骤](starters/dlz-boot2-starter/README.md)。
- **共享源码**位于 `core/web/src` 和 `app/sys/src`。以 Spring Boot 3.3.13 为开发基线，直接编译共享源码。Spring Boot 4.0.0 根据 [starters/dlz-boot4-starter/compat.xml](starters/dlz-boot4-starter/compat.xml) 在相应模块的 `target` 下生成适配源码。请在共享源码或适配规则中修改，构建会覆盖生成的副本。
- [demo/admin](demo/admin/README.md) 负责启动、配置和组装，业务代码只维护在 [demo/app-demo](demo/app-demo/)。[test/](test/README.md) 复用这两部分进行兼容性测试。两个 `test/starter/boot*` 工程只引入对应的 starter，验证无 SYS、DB、Redis 时的依赖和自动配置。
- **SYS 和 Swagger** 各自维护一份共享源码。Boot 3 使用模块自身的 POM，Boot 4 的构建配置位于 `starters/dlz-boot4-starter`。Boot 4 的 SYS 使用 `starters/dlz-boot4-starter/compat.xml`，Swagger 直接编译共享源码。对应关系见[可选模块](README.md#可选模块)。
- **代码生成**归属 [SYS 的 GE 包](app/sys/src/main/java/com/dlz/boot/app/sys/ge/)。管理接口默认关闭，受控开发环境可设置 `dlz.boot.app.code.enabled=true`。修改模板时同步检查[模板初始化脚本](app/sys/src/main/resources/db/code-templates.sql)和[代码生成指南](app/sys/CODE.md)。
- **待办示例**的控制器和权限注解在 [TaskController.java](demo/app-demo/src/main/java/com/dlz/example/app/demo/controller/TaskController.java)。修改权限时同步核对 [sys.sql](demo/admin/src/main/resources/db/sys.sql) 中的角色菜单和测试账号。示例通过 [DemoConfiguration.java](demo/admin/src/main/java/com/dlz/example/config/DemoConfiguration.java) 限制开放的 SYS 接口，代码生成管理只允许访问受限的只读列表 `GET /ge/code/list`。
- **包名与自动装配**：保持已有 Java 包名兼容；应用默认不扫描整个 `com.dlz.boot`，新增能力通过自动配置或注解按需生效，不要依赖宿主包扫描。

## 3. 编码与安全约定

- 只做扩充式演进：不随意修改已有公开接口签名、配置项含义和默认值。确需破坏性变更时，请在 PR 描述和 `docs/migration/` 文档中写明影响与迁移办法。
- 认证安全：普通接口默认需要登录；公开接口显式使用 `@PreAuth("permitAll()")` 或配置 `skip-url`，不要为图方便放开拦截。
- SQL 操作使用参数占位（`?` / `#{key}`），禁止把前端传入值直接拼进 SQL；`sys` 的 SQL 与表结构变更需同步评估 MySQL 初始化脚本和升级脚本。
- 日志与异常：默认使用日志事件机制（`ApiLogEvent` / `ErrorLogEvent` / `UsualLogEvent`），不要默认开启敏感请求参数落库；自定义日志内容注意脱敏。
- 仓库中严禁提交密钥、Token、真实内网地址或生产连接信息；测试密码使用 `${...}` 环境变量占位。

## 4. 测试约定

- 新增测试统一使用 **JUnit 5（`org.junit.jupiter`）**。
- 参考现有测试类：
  - 无系统库的基础能力：`core/web/src/test/java/example/BaseApplicationTest.java`
  - 系统接入与认证：`app/sys/src/test/java/example/SystemApplicationTest.java`
  - Boot 3 和 Boot 4 的 Base 独立启动测试见 `test/starter/src/test/java/example/StarterApplicationTest.java`
  - 各版本的 SYS 登录、角色、代码配置列表、OpenAPI 和待办验证可参考共享的 [DemoApplicationTest.java](test/src/test/java/com/dlz/example/DemoApplicationTest.java)
- 涉及 Redis 的集成测试通过 `-Ddlz.test.redis.port=<端口>` 指向**本机隔离的 Redis 实例**；未指定端口时，依赖外部 Redis 的用例会跳过，不要在测试里硬连默认 `6379` 写脏数据。

## 5. Git 与 Pull Request

- 从最新主开发分支拉取特性分支：`feature/xxx`（新功能）、`fix/xxx`（修复）、`hotfix/xxx`（紧急修复）。
- 提交信息遵循 Conventional Commits（与仓库历史一致）：

  ```text
  <type>(<scope>): <subject>
  ```

  `type` 常用值：`feat`、`fix`、`docs`、`style`、`refactor`、`test`、`chore`。例如：

  ```text
  feat(sys): 支持在线会话强制下线
  fix(cache): 修复 Redis 前缀在独立连接下的拼接错误
  docs(base): 补充 cache 模块缓存注解说明
  ```

- PR 前请确认：
  - [ ] `mvn -Ptest verify` 本地通过，新增逻辑有对应测试覆盖
  - [ ] 改动 Base 公共代码时，已验证 Boot 3 和 Boot 4 的 starter 均可正常运行
  - [ ] 相关配置项或行为变化已同步更新 README、`docs/` 对应文档；涉及数据库结构的已更新脚本说明
  - [ ] 无无关格式化改动，不夹带 `.idea`、`target` 等本地文件

## 6. Issue 反馈

- 报 Bug 请附上 Spring Boot 具体版本（3.3 或 4.0）、使用的 starter、JDK 版本、最小可复现代码或配置（脱敏后）、期望与实际行为。
- 功能建议请先说明使用场景和为什么现有扩展点（自定义 Bean / SPI / 配置）无法满足，避免直接与特定业务耦合。

## 7. 许可证

本项目基于 [Apache License 2.0](LICENSE) 开源。提交代码即表示你同意所贡献内容按同一许可证授权。
