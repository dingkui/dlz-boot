# Boot 2 All-in-One

这个兼容模块面向 JDK 17、Spring Boot 2.7.18 和 Spring MVC。主线开发使用 Boot 3，同一套源码在构建时转换为 Boot 2 可用的普通依赖 JAR。默认构建只处理 Boot 3 和 4。

## 构建与验证

在仓库根目录运行。第一条命令只安装本模块及公共 POM，第二条命令运行兼容测试并打包 [SQLite 示例](../../test/boot2/README.md)，第三条启动应用。

```shell
mvn -Pboot2 -pl starters/dlz-boot2-starter -am clean install
mvn "-Pboot2,test" -pl test/boot2 -am verify
java -jar test/boot2/target/dlz-boot2-demo-admin-7.0.0.jar
```

打开 [本机待办页面](http://127.0.0.1:18702/)。可执行应用在 `test/boot2/target`，供其他项目引入的库在 `starters/dlz-boot2-starter/target/dlz-boot2-starter-7.0.0.jar`。单独使用 `-Pboot2` 会在主线构建中追加兼容模块，配合 `-pl` 才只构建所需项目。示例不会安装或发布。

## 业务工程接入

宿主管理 Spring Boot 2.7.18 的版本，DLZ 兼容包显式指定版本。

```xml
<dependency>
    <groupId>top.dlzio</groupId>
    <artifactId>dlz-boot2-starter</artifactId>
    <version>7.0.0</version>
</dependency>
```

- 此 JAR 合并 Core、Web、SYS、Swagger 的 DLZ Boot 源码。三方库、DLZ Kit 和 DB 仍通过 Maven 解析。不要同时引入旧的 Boot 2 分包、独立 `dlz-boot-core` 或 Boot 3、4 starter，避免重复类。
- 默认启用 SYS。宿主提供 JDBC 驱动、数据源、系统表、独立 JWT 密钥，详见 [SYS 接入](../../README.md#切换到-sys)。只需基础能力时，请在 Boot 3 或 4 项目中单独引入[对应的 starter](../../README.md#选择-starter)。日志默认不落库。
- 兼容包默认关闭 [GE 代码管理](../../app/sys/CODE.md)接口。仅在受控开发环境中显式设置 `dlz.boot.app.code.enabled=true` 并授予管理员角色。[示例配置](../../demo/admin/src/main/resources/application.yml) 开启该选项，示例宿主仅放行只读配置列表。
- Swagger 使用 springdoc 1.7 和 Knife4j UI，分组、文档保护与 [主线用法](../../README.md#使用-knife4j-调试接口) 一致。

## 适配位置

[assemble.xml](assemble.xml) 在 Maven 的 `generate-sources` 阶段同步以下目录的主源码，排除应用测试和 Demo。没有单独维护的 Boot 2 业务源码。

- `core/core/src` 和 `core/web/src`
- `app/sys/src`（含 GE 代码管理）
- `addon/swagger/src`

`target/generated-sources/boot2` 内将 Servlet 和 Validation 包名转换为 `javax`，调整 springdoc 的分组 API。`target/generated-resources/boot2` 内合并各模块的自动配置清单，保留系统 SQL、Swagger 分组与代码模板，生成的控制器使用 Boot 2 的校验注解。手工修改生成文件会在下次构建时被覆盖。
