-- SYS 认证、部门、角色、菜单、字典与 GE 代码生成配置。
CREATE TABLE sys_user (
    id INTEGER PRIMARY KEY, account TEXT UNIQUE, password TEXT, code TEXT, user_type INTEGER DEFAULT 0,
    name TEXT, real_name TEXT, avatar TEXT, email TEXT, phone TEXT, birthday TEXT, sex INTEGER,
    role_id TEXT, dept_id TEXT, post_id TEXT, create_user INTEGER, create_dept INTEGER,
    create_time TEXT DEFAULT CURRENT_TIMESTAMP, update_user INTEGER, update_time TEXT,
    status INTEGER DEFAULT 1, deleted INTEGER DEFAULT 0, pwd_update_time TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE sys_dept (
    id INTEGER PRIMARY KEY, parent_id INTEGER DEFAULT 0, full_name TEXT, dept_name TEXT,
    ancestors TEXT, dept_category INTEGER, sort INTEGER, remark TEXT, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_dict (
    id INTEGER PRIMARY KEY, parent_id INTEGER DEFAULT 0, code TEXT, dict_key TEXT, dict_value TEXT,
    sort INTEGER, remark TEXT, is_sealed INTEGER DEFAULT 0, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_dict_biz (
    id INTEGER PRIMARY KEY, parent_id INTEGER DEFAULT 0, code TEXT, dict_key TEXT, dict_value TEXT,
    sort INTEGER, remark TEXT, is_sealed INTEGER DEFAULT 0, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_role (
    id INTEGER PRIMARY KEY, tenant_id TEXT DEFAULT '000000', parent_id INTEGER DEFAULT 0,
    role_name TEXT, role_alias TEXT, sort INTEGER, remark TEXT, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_menu (
    id INTEGER PRIMARY KEY, parent_id INTEGER DEFAULT 0, code TEXT, name TEXT, alias TEXT,
    path TEXT, source TEXT, sort INTEGER, category INTEGER, action INTEGER DEFAULT 0,
    is_open INTEGER DEFAULT 1, remark TEXT, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_role_menu (
    id INTEGER PRIMARY KEY, menu_id INTEGER, role_id INTEGER, UNIQUE(role_id, menu_id)
);
CREATE TABLE sys_param (
    id INTEGER PRIMARY KEY, param_name TEXT, param_key TEXT, param_value TEXT, remark TEXT,
    create_user INTEGER, create_dept INTEGER, create_time TEXT, update_user INTEGER,
    update_time TEXT, status INTEGER, deleted INTEGER DEFAULT 0
);
CREATE TABLE sys_code (
    id INTEGER PRIMARY KEY, datasource_id INTEGER, service_name TEXT, name TEXT, code_name TEXT,
    table_name TEXT, table_prefix TEXT, pk_name TEXT, base_mode INTEGER, wrap_mode INTEGER,
    package_name TEXT, api_path TEXT, web_path TEXT, columns TEXT, setting TEXT, options TEXT,
    deleted INTEGER DEFAULT 0
);

INSERT INTO sys_role(id, role_name, role_alias, sort) VALUES
    (1, '演示管理员', 'administrator', 1), (2, '只读成员', 'reader', 2);
INSERT INTO sys_dept(id, dept_name) VALUES (101, '研发部'), (102, '运营部');
INSERT INTO sys_user(id, account, name, real_name, role_id, dept_id) VALUES
    (1001, 'devadmin', '演示管理员', '演示管理员', '1', '101,102'),
    (1002, 'devreader', '只读成员', '只读成员', '2', '102');
INSERT INTO sys_dict(id, parent_id, code, dict_key, dict_value, sort) VALUES
    (1, 0, 'yes_no', '', '是否', 0), (2, 1, 'yes_no', '0', '否', 1), (3, 1, 'yes_no', '1', '是', 2);
INSERT INTO sys_dict_biz(id, parent_id, code, dict_key, dict_value, sort) VALUES
    (10, 0, 'task_state', '', '待办状态', 0),
    (11, 10, 'task_state', '0', '未完成', 1), (12, 10, 'task_state', '1', '已完成', 2);
INSERT INTO sys_param(id, param_key, param_value, status) VALUES (1, 'demo.title', '团队待办', 1);

INSERT INTO sys_code(id, service_name, name, code_name, table_name, table_prefix, pk_name, package_name)
    VALUES (1, 'demo', 'tasks', '待办事项', 'demo_task', 'demo_', 'id', 'com.dlz.example.app.demo');
INSERT INTO sys_menu(id, parent_id, code, name, alias, path, sort, category) VALUES
    (10, 0, 'demo', '业务示例', 'demo', '/demo', 1, 1),
    (11, 10, 'tasks', '待办事项', 'tasks', '/demo/tasks', 1, 1),
    (12, 10, 'code', '开发配置', 'code', '/ge/code/list', 2, 1),
    (21, 11, 'task_view', '查看', 'view', '/demo/tasks/list', 1, 2),
    (22, 11, 'task_add', '新增', 'add', '/demo/tasks/save', 2, 2),
    (23, 11, 'task_edit', '编辑', 'edit', '/demo/tasks/update', 3, 2),
    (24, 11, 'task_delete', '删除', 'delete', '/demo/tasks/remove', 4, 2),
    (25, 10, 'order:read', '读取订单', 'read', '/test/t2', 5, 2);
INSERT INTO sys_role_menu(role_id, menu_id) SELECT 1, id FROM sys_menu;
INSERT INTO sys_role_menu(role_id, menu_id) VALUES (2, 10), (2, 11), (2, 21);
