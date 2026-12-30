package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.boot.app.sys.ge.entity.Code;
import com.dlz.db.DB;
import com.dlz.db.internal.holder.SqlHolder;
import com.dlz.db.model.ResultMap;
import com.dlz.db.util.SnowFlakeUtil;
import com.dlz.kit.cache.CacheHolder;
import com.dlz.kit.cache.CacheUtil;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/** 将生成结果写入当前应用的 GE 配置表，不连接业务表、执行模板 SQL 或分配角色。 */
public final class GeRegistration {
    private static final Pattern SERVICE = Pattern.compile("[a-zA-Z0-9_]+(?:-[a-zA-Z0-9_]+)*");
    private static final Pattern RESOURCE = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
    private static final Pattern SELECT = Pattern.compile("(?is)\\s*select\\s+[^;\\s][^;]*");

    private GeRegistration() {}

    public static synchronized void register(Code code, String resource, String option, String sql, boolean includeMenu) {
        if (code == null || code.getId() == null || code.getServiceName() == null
                || !SERVICE.matcher(code.getServiceName()).matches()
                || resource == null || !RESOURCE.matcher(resource).matches()) {
            throw new IllegalArgumentException("请指定已保存的代码配置、服务名和 GE 资源名");
        }
        if (sql == null || !SELECT.matcher(sql).matches() || sql.contains("${")) {
            throw new IllegalArgumentException("GE 列表仅接受不带分号的单条 SELECT 查询，参数请使用 #{参数名}");
        }
        String service = code.getServiceName();
        String key = service + "." + resource + ".list";
        String label = StringUtils.hasText(code.getCodeName()) ? code.getCodeName() : resource;
        String table = DB.tx.run(() -> {
            ResultMap current = DB.jdbc.one("SELECT name, options, table_name AS tbl FROM sys_code "
                    + "WHERE id = ? AND service_name = ? AND deleted = 0", code.getId(), service);
            if (current == null) throw new IllegalArgumentException("代码配置不存在或已删除");
            // GE 按裸资源名鉴权，同一权限码不能指向不同业务表。
            if (!DB.jdbc.list("SELECT id FROM sys_code WHERE name = ? AND id <> ? AND deleted = 0",
                    resource, code.getId()).isEmpty()) {
                throw new IllegalArgumentException("GE 资源名已被其他配置占用：" + resource);
            }
            if (!resource.equals(current.getStr("name")) || !StringUtils.hasText(current.getStr("options"))) {
                DB.jdbc.execute("UPDATE sys_code SET name = ?, options = CASE WHEN options IS NULL OR TRIM(options) = '' "
                        + "THEN ? ELSE options END WHERE id = ? AND service_name = ? AND deleted = 0",
                        resource, option, code.getId(), service);
            }
            if (DB.jdbc.one("SELECT id FROM sys_sql WHERE sql_key = ?", key) == null) {
                DB.jdbc.execute("INSERT INTO sys_sql (sql_key, sql_value, sql_role, name, deleted) VALUES (?, ?, ?, ?, 0)",
                        key, sql, "administrator", label);
            }
            if (includeMenu) {
                String path = "/ge/" + service + "/" + resource;
                long page = menu(0, resource + "_page", label, resource, path, 0, 0);
                menu(page, resource, "查询", "list", path, 1, 2);
                menu(page, resource + "_view", "查看", "view", path, 2, 2);
                menu(page, resource + "_add", "新增", "add", path, 3, 1);
                menu(page, resource + "_edit", "编辑", "edit", path, 4, 2);
                menu(page, resource + "_delete", "删除", "delete", path, 5, 3);
            }
            return current.getStr("tbl");
        });
        Runnable refresh = () -> {
            var mappings = CacheHolder.get("code");
            if (mappings != null) mappings.remove(service, resource);
            if (StringUtils.hasText(table)) CacheUtil.evict("sys.code", table);
            CacheUtil.evict("sys.sql", key);
            // 遵循宿主的 use-db-sql 开关和加载查询；只在配置提交后刷新。
            SqlHolder.loadDbSql();
            if (includeMenu) CacheUtil.clear("sys.menu");
        };
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { refresh.run(); }
            });
        } else {
            refresh.run();
        }
    }

    private static long menu(long parent, String code, String label, String alias, String path, int sort, int action) {
        int category = parent == 0 ? 1 : 2;
        ResultMap existing = DB.jdbc.one("SELECT id, parent_id AS pid, category, path FROM sys_menu "
                + "WHERE code = ? AND deleted = 0", code);
        if (existing != null) {
            if (!path.equals(existing.getStr("path")) || !Integer.valueOf(category).equals(existing.getInt("category"))
                    || (parent != 0 && !Long.valueOf(parent).equals(existing.getLong("pid")))) {
                throw new IllegalArgumentException("菜单权限码已用于其他页面：" + code);
            }
            return existing.getLong("id");
        }
        long id = Long.parseLong(SnowFlakeUtil.id());
        DB.jdbc.execute("INSERT INTO sys_menu (id, parent_id, code, name, alias, path, sort, category, action, is_open, deleted) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0)", id, parent, code, label, alias, path, sort, category, action);
        return id;
    }
}
