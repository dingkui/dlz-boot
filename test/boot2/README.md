# Spring Boot 2 兼容性验证

使用 JDK 17 和 Spring Boot 2.7.18。这个[宿主 POM](pom.xml) 通过 [dlz-boot2-starter](../../starters/dlz-boot2-starter/README.md) 引入基础能力、SYS 和 Swagger。额外启用 `boot2` 才会构建兼容包。

启动与配置复用 [demo/admin](../../demo/admin/README.md)，业务代码来自 [demo/app-demo](../../demo/app-demo/)。在仓库根目录执行以下命令。

```sh
mvn "-Pboot2,test" -pl test/boot2 -am verify
java -jar test/boot2/target/dlz-boot2-demo-admin-7.0.0.jar
```

打开 [团队待办](http://127.0.0.1:18702/)，选择管理员或只读成员即可登录。也可以访问 [Knife4j 中文文档](http://127.0.0.1:18702/doc.html)、[Swagger UI](http://127.0.0.1:18702/swagger-ui/index.html) 或 [公开分页接口](http://127.0.0.1:18702/test/page)。默认只允许本机访问，SQLite 内存库在进程退出后清空。

使用[演示账号](../README.md#登录和验证权限)验证登录、路由、权限、待办和文档。三个版本共用[完整测试](../src/test/java/com/dlz/example/)，改动业务逻辑后可执行[全量验证](../README.md#运行测试)。
