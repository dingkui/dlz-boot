-- 代码管理测试示例，手动初始化空 SQLite 库。历史表名与 GE 兼容。
CREATE TABLE IF NOT EXISTS sys_code (
    id INTEGER PRIMARY KEY, datasource_id INTEGER, service_name TEXT, name TEXT, code_name TEXT,
    table_name TEXT, table_prefix TEXT, pk_name TEXT, base_mode INTEGER, wrap_mode INTEGER,
    package_name TEXT, api_path TEXT, web_path TEXT, columns TEXT, setting TEXT, options TEXT,
    deleted INTEGER DEFAULT 0
);
CREATE TABLE IF NOT EXISTS sys_datasource (
    id INTEGER PRIMARY KEY, name TEXT, driver_class TEXT, url TEXT, username TEXT, password TEXT,
    remark TEXT, create_user INTEGER, create_dept INTEGER, create_time TEXT, update_user INTEGER,
    update_time TEXT, status INTEGER, deleted INTEGER DEFAULT 0
);
CREATE TABLE IF NOT EXISTS sys_sql (
    id INTEGER PRIMARY KEY AUTOINCREMENT, sql_key TEXT UNIQUE, sql_value TEXT,
    remark TEXT, deleted INTEGER DEFAULT 0, sql_role TEXT, name TEXT,
    create_date TEXT DEFAULT CURRENT_TIMESTAMP, update_date TEXT, creator_id TEXT, updater_id TEXT
);
