# GE 代码管理

SYS 在 `/ge/code` 下管理资源、数据源和生成模板。生成器直接使用 DLZ-DB 8 和 Lombok。Boot 2 的 All-in-One starter 已包含 SYS。Boot 3、4 项目需要引入对应的 SYS 应用。旧项目应移除单独的 Develop 依赖。

## 在开发环境启用

1. 初始化系统表，或按[迁移说明](../../docs/migration/6-to-7.md)升级现有库。管理库需要 `sys_code`、`sys_sql`、`sys_datasource` 和 `sys_menu`。生成权限不会向 `sys_role_menu` 写入授权。
2. 在管理库执行 [code-templates.sql](src/main/resources/db/code-templates.sql)。脚本适用于 MySQL 和 SQLite，重复执行只补齐缺少的模板。使用 Spring SQL 初始化时，文件在 `classpath:db/code-templates.sql`。
3. 开启下面的代码管理开关，用管理员登录。代码生成可以连接数据库和覆盖输出目录中的同名文件，建议在独立开发环境中执行并审查变更。正式环境关闭代码管理后，已经登记的 GE 资源仍能使用。[Demo 宿主](../../demo/admin/README.md)在三个版本中都只保留配置列表，不能直接用来写文件或维护模板。

```yaml
dlz:
  boot:
    app:
      code:
        enabled: true
  db:
    # 需要按 SQL key 查询时开启，确保 sys_sql 在应用启动前已存在。
    use-db-sql: true
    sql: SELECT sql_key AS k, sql_value AS s FROM sys_sql WHERE deleted = 0
```

## 最小示例

假定当前业务库有 `demo_asset(id, asset_name, amount)`，其中 `id` 是自增整数主键。使用 `POST /ge/code/submit` 保存配置。

```json
{
  "serviceName": "demo",
  "name": "asset",
  "codeName": "资产台账",
  "tableName": "demo_asset",
  "tablePrefix": "demo_"
}
```

通过 `GET /ge/code/list` 获取配置 ID。假定返回 7，调用 `POST /ge/code/gen?ids=7` 即能生成下列内容，无需指定源码目录。

| 内容 | 位置和用法 |
| --- | --- |
| Option | `sys_code.options` 保存 DLZ CRUD JSON。通过 `GET /ge/demo/option_asset` 读取，Vue 3 页面可直接使用 `<DlzCrud ge="demo/asset" />` |
| 默认数据查询 | `POST /ge/demo/list_asset` 使用 GE 表查询。详情、新增、修改、删除使用既有 GE 接口 |
| 自定义 SQL | `sys_sql.sql_key = demo.asset.list`，初始 `sql_role = administrator`。启用数据库 SQL 后用 `POST /ge/page/demo.asset.list` 查询，参数示例为 `{"page":{"current":1,"size":10,"orders":[]},"param":{}}`。自定义查询与 GE 默认列表各有入口 |
| 菜单 | `asset_page` 指向 `/ge/demo/asset`。传 `menu=false` 跳过菜单和按钮 |
| 按钮 | 查询 `asset`、查看 `asset_view`、新增 `asset_add`、修改 `asset_edit`、删除 `asset_delete`。通过角色管理按需分配。SQL 的角色限制单独维护 |

GE 在当前应用数据源读表，使用一张表、一个资源名和自增整数主键 `id`。资源名参与权限码生成，应在系统中唯一。重复执行保留已有的非空 option 和同名 SQL，已占用的菜单权限码不能改指其他页面。需要调整已登记的 SQL 时，编辑对应的 `sys_sql` 记录并刷新 SQL 配置。自定义参数用 `#{参数名}` 绑定。不要让前端提交 SQL 片段。表级 GE 适用于可以整表授权的资源，有行级或字段级限制的业务应使用专用接口。

## 源码和页面

- 有 `apiPath` 时，生成到该项目的 `src/main/java`，默认输出实体和 Controller。设置 `wrapMode=2` 时增加 VO 和 Wrapper。`baseMode=2` 仅在主键和审计字段兼容时继承 BaseEntity。`packageName` 指定 Java 根包。
- 有 `webPath` 时，在前端项目 `src/views/<模块>/` 生成 Vue 3 单文件组件和 `*.option.json`，使用 `@dlzio/crud`。GE 页面复用宿主的请求和鉴权配置。独立控制器页面使用 `bootProvider`，从 DLZ Boot UI 的 `src/core/session` 引入 `request` 和 `can`。其他宿主请替换成自己的请求及权限实现。
- `POST /ge/code/gen-code?ids=7` 用于独立生成 DLZ-DB 代码，必须配置后端输出目录。可以用 `datasourceId` 选择其他 JDBC 库，仅在读取元数据时连接该库；模板始终来自管理库。支持普通单列输入主键和自增主键，复合主键或无主键的表会报错。独立生成不会登记 GE 记录。`dlz.boot.app.code.generate-sys-menu=true` 可额外输出菜单草稿，导入前核对路径。
- 生成后不需要 MyBatis-Plus、Mapper 或 XML。升级已有项目时，请手动审查旧生成文件。生成器不清理历史文件。

## 模板和数据源

所有管理操作都需要 `administrator`。模板可以修改正文和启用状态，生成时重新从数据库读取。固定模板键决定允许输出的文件种类。

| 接口 | 用法 |
| --- | --- |
| `GET /ge/code/template/list` | 按 `templateKey`、`name`、`enabled` 筛选摘要，支持 `current` 和 `size` |
| `GET /ge/code/template/detail?templateKey=sql` | 读取正文 |
| `POST /ge/code/template/submit` | 以 JSON 新增、更新或停用。示例为 `{"templateKey":"sql","content":"SELECT {{sqlColumns}} FROM {{tableName}} ORDER BY {{pkName}} DESC","enabled":1}` |
| `/ge/code/datasource` | GET 用 `/list`、`/detail`、`/select`，POST 用 `/save`、`/update`、`/remove`。数据库密码只写入，不在响应中返回 |

模板键为 `entity`、`controller`、`vo`、`wrapper`、`option`、`crud`、`sql`、`menu`。`menu` 控制导出的 SQL 脚本。在线登记通过参数化写入维护权限数据，不执行模板中的 SQL。所选输出缺少必要模板时，生成会给出对应的模板名。

模板支持 `{{entity}}` 等变量、`{{#hasWrapper}}…{{/hasWrapper}}` 条件、`{{^hasWrapper}}…{{/hasWrapper}}` 反向条件、`{{#entityColumns}}…{{/entityColumns}}` 字段循环。变量不会二次求值。完整示例见[初始模板](src/main/resources/db/code-templates.sql)和[可用变量](src/main/java/com/dlz/boot/app/sys/ge/code/support/TemplateRenderer.java)。
