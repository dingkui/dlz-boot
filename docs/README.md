# DLZ Boot 文档中心

**DLZ Boot 7.0.0** 需要 JDK 17+，以 Spring Boot 3.3.13 为开发基线，兼容 Spring Boot 4.0.0。

首次使用建议从根目录 [README](../README.md) 开始，选择与宿主版本匹配的 starter，按需添加 SYS 应用。本页是仓库内全部有效文档的索引。

## 按场景查找

| 我想…… | 入口 |
| --- | --- |
| 复制业务 App、替换系统能力、确认无 SYS 也能运行 | [模块边界与独立接入](architecture.md) |
| 为 Spring Boot 2.7.18 按需构建兼容 starter | [dlz-boot2-starter](../starters/dlz-boot2-starter/README.md) |
| 引入依赖、选择 starter、接入认证与权限 | [README · 业务应用接入](../README.md#业务应用接入) |
| 选择 Boot 3、4 的 SYS 和 Swagger 坐标 | [README · 可选模块](../README.md#可选模块) |
| 在 SYS 中管理数据源、编辑模板、生成代码并接入 GE | [SYS 代码生成指南](../app/sys/CODE.md) |
| 运行待办示例，验证登录、角色和 CRUD | [demo · 启动示例](../demo/admin/README.md) · [登录和权限](../test/README.md#登录和验证权限) |
| 验证多版本兼容和 Base 独立启动 | [test · 运行测试](../test/README.md#运行测试) |
| 了解 base 模块的某个能力包（响应、认证、JSON、缓存、Excel、工具类等） | [base 模块文档索引](base/README.md) |
| 使用缓存、把内存缓存切换为 Redis、使用缓存注解 | [cache — 缓存能力](base/cache.md) |
| 使用 Redis 消息队列、延迟投递与轻量定时器 | [redis — 队列与定时器](base/redis.md) |
| 初始化新数据库，或把 MySQL 6.x 库升级到 7 | [数据库脚本说明](database/README.md) |
| 从 DLZ Boot 6.x 升级到 7 | [6.x → 7 升级指南](migration/6-to-7.md) |
| 查看/复制当前配置样例（base、sys、demo、swagger） | [配置样例目录](examples/) |
| 查 DLZ-DB 8 的链式 API 与 SQL 语法 | [dlz-db 官方仓库与文档](https://github.com/dingkui/dlz-db)（Gitee 镜像：[dlzio/dlz-db](https://gitee.com/dlzio/dlz-db)） |

## 目录结构

```text
docs/
├── architecture.md  模块边界、接入方式和验证
├── base/         base 模块使用手册（20 篇，含缓存与 Redis 队列，见 base/README.md）
├── database/     MySQL / SQLite 初始化脚本与 MySQL 6 → 7 升级脚本
├── migration/    版本升级指南（当前为 6.x → 7）
├── examples/     当前版本配置文件样例（非完整应用，按需拷入业务工程）
└── README.md     本索引
```

## base 模块文档一览

完整导航见 [base/README.md](base/README.md)。常用几篇：

- [api](base/api.md)：统一响应 `R` 与数据包装
- [auth](base/auth.md)：会话身份、`@PreAuth` 权限注解
- [config](base/config.md)：自动配置与 `dlz.boot.*` 配置项
- [db](base/db.md)：数据库基础能力与 `BaseDbController`
- [error](base/error.md)：异常与统一错误处理
- [log](base/log.md)：日志事件与可选落库
- [cache](base/cache.md)：缓存能力（内存 / Redis 切换与缓存注解）
- [redis](base/redis.md)：Redis 队列、延迟投递与轻量定时器
- [util](base/util.md)：通用工具类

## 数据库脚本

详见 [database/README.md](database/README.md)。

| 文件 | 用途 |
| --- | --- |
| `db.sql` | MySQL 8 全新初始化（含建表与初始数据，含删表语句，勿用于存量库） |
| `db-sqlite.sql` | SQLite 全新初始化 |
| `mysql-6-to-7.sql` | 已有 MySQL 6.x 库升级到 7 的表结构迁移（执行前必读 [升级指南](migration/6-to-7.md) 并备份） |

## 待补文档（7.x 规划）

以下模块目前以 README 章节和源码测试示例为主，独立手册后续补齐：

- `sys` 系统管理模块：角色菜单、JWT 有状态会话、多数据源细节（当前见 README「切换到 sys」与 [app/sys](../app/sys) 源码）
- SYS 和 Swagger 各自只有一份源码。Boot 3 使用各模块自己的 POM，Boot 4 的适配 POM 位于 [starters](../starters/) 下。依赖选择见 [README · 可选模块](../README.md#可选模块)，本机访问方式见[待办示例](../test/README.md)。

## 关于 6.x 历史文档

6.6.x 时代的架构、配置、工具类等长文档（原 `docs/01`～`07`）**不随开源主分支分发**，以免其中的 JDK 1.8、Undertow 和旧配置项误导使用。历史版本内容可通过 git 标签（如 `6.6.5`）查看。
