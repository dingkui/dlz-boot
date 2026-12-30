-- 业务示例独立建表。
CREATE TABLE user (
    id INTEGER PRIMARY KEY, name TEXT, age INTEGER, create_time DATETIME, sex TEXT,
    flag TEXT, score TEXT, dept_id TEXT, deleted INTEGER DEFAULT 0
);
INSERT INTO user(name, age) VALUES ('张三', 25), ('李四', 26);

CREATE TABLE demo_task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL CHECK(length(title) BETWEEN 1 AND 100),
    done INTEGER NOT NULL DEFAULT 0 CHECK(done IN (0, 1))
);
INSERT INTO demo_task(title, done) VALUES ('配置角色菜单', 1), ('验证待办接口', 0);
