-- SQLite数据库建表语句
-- 基于MySQL的db.sql转换而来

PRAGMA foreign_keys = OFF;

-- ----------------------------
-- Table structure for sys_attach
-- ----------------------------
DROP TABLE IF EXISTS sys_attach;
CREATE TABLE sys_attach (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    link TEXT,
    domain_name TEXT,
    name TEXT,
    original_name TEXT,
    extension TEXT,
    attach_size INTEGER,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER
);

-- ----------------------------
-- Table structure for sys_tenant_package
-- ----------------------------
DROP TABLE IF EXISTS sys_tenant_package;
CREATE TABLE sys_tenant_package (
    id TEXT PRIMARY KEY,
    package_name TEXT,
    menu_id TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER
);

-- ----------------------------
-- Table structure for sys_client
-- ----------------------------
DROP TABLE IF EXISTS sys_client;
CREATE TABLE sys_client (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id TEXT NOT NULL,
    client_secret TEXT NOT NULL,
    resource_ids TEXT,
    scope TEXT NOT NULL,
    authorized_grant_types TEXT NOT NULL,
    web_server_redirect_uri TEXT,
    authorities TEXT,
    access_token_validity INTEGER NOT NULL,
    refresh_token_validity INTEGER NOT NULL,
    additional_information TEXT,
    autoapprove TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER NOT NULL,
    deleted INTEGER NOT NULL
);

-- ----------------------------
-- Records of sys_client
-- ----------------------------
INSERT INTO sys_client VALUES (8675201, 'sword', 'sword_secret', NULL, 'all', 'refresh_token,password,authorization_code,captcha,social', 'http://localhost:8888', NULL, 3600, 604800, NULL, NULL, 675201, 5201, '2019-03-24 10:40:55', 675201, '2019-03-24 10:40:59', 1, 0);
INSERT INTO sys_client VALUES (8675202, 'saber', 'saber_secret', NULL, 'all', 'refresh_token,password,authorization_code,captcha,social', 'http://localhost:8080', NULL, 3600, 604800, NULL, NULL, 675201, 5201, '2019-03-24 10:42:29', 675201, '2019-03-24 10:42:32', 1, 0);

-- ----------------------------
-- Table structure for sys_code
-- 启用代码生成器时，另行执行 app/sys/src/main/resources/db/code-templates.sql 初始化模板。
-- ----------------------------
DROP TABLE IF EXISTS sys_code;
CREATE TABLE sys_code (
    id INTEGER PRIMARY KEY,
    datasource_id INTEGER,
    service_name TEXT,
    name TEXT,
    code_name TEXT,
    table_name TEXT,
    table_prefix TEXT,
    pk_name TEXT,
    base_mode INTEGER,
    wrap_mode INTEGER,
    package_name TEXT,
    api_path TEXT,
    web_path TEXT,
    columns TEXT,
    setting TEXT,
    options TEXT,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Records of sys_code
-- ----------------------------
INSERT INTO sys_code (id, datasource_id, service_name, code_name, table_name, table_prefix, pk_name,
                      package_name, base_mode, wrap_mode, api_path, web_path, deleted)
VALUES (738675201, 541634, 'dlz-demo', '通知公告', 'dlz_notice', 'dlz_', 'id', 'com.dlz.desktop', 1, 1, 'D:\gits\dlz\dlz-boot\develop', 'D:\Develop\WorkSpace\Git\Sword', 0);

-- ----------------------------
-- Table structure for sys_datasource
-- ----------------------------
DROP TABLE IF EXISTS sys_datasource;
CREATE TABLE sys_datasource (
    id INTEGER PRIMARY KEY,
    name TEXT,
    driver_class TEXT,
    url TEXT,
    username TEXT,
    password TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Records of sys_datasource
-- ----------------------------
INSERT INTO sys_datasource VALUES (541634, 'mysql', 'com.mysql.cj.jdbc.Driver', 'jdbc:mysql://localhost:3306/dlz?useSSL=false&useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&transformedBitIsBoolean=true&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true', 'root', 'root', 'mysql', 38675201, 5201, '2020-08-08 12:20:06', 38675201, '2020-08-08 12:20:06', 1, 0);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    parent_id INTEGER DEFAULT 0,
    ancestors TEXT,
    dept_category INTEGER,
    dept_name TEXT,
    full_name TEXT,
    sort INTEGER,
    remark TEXT,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO sys_dept VALUES (5201, '000000', 0, '0', 1, '测试', '江苏测试有限公司', 1, NULL, 0);
INSERT INTO sys_dept VALUES (5202, '000000', 5201, '0,5201', 1, '常州测试', '常州测试有限公司', 1, NULL, 0);
INSERT INTO sys_dept VALUES (5203, '000000', 5201, '0,5201', 1, '苏州测试', '苏州测试有限公司', 1, NULL, 0);

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    parent_id INTEGER DEFAULT 0,
    code TEXT,
    dict_key TEXT,
    dict_value TEXT,
    sort INTEGER,
    remark TEXT,
    is_sealed INTEGER DEFAULT 0,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_dict_biz
-- ----------------------------
DROP TABLE IF EXISTS sys_dict_biz;
CREATE TABLE sys_dict_biz (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT,
    parent_id INTEGER DEFAULT 0,
    code TEXT,
    dict_key TEXT,
    dict_value TEXT,
    sort INTEGER,
    remark TEXT,
    is_sealed INTEGER DEFAULT 0,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_log_api
-- ----------------------------
DROP TABLE IF EXISTS sys_log_api;
CREATE TABLE sys_log_api (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    service_id TEXT,
    server_host TEXT,
    server_ip TEXT,
    env TEXT,
    type TEXT DEFAULT '1',
    title TEXT DEFAULT '',
    method TEXT,
    request_uri TEXT,
    user_agent TEXT,
    remote_ip TEXT,
    method_class TEXT,
    method_name TEXT,
    params TEXT,
    time TEXT,
    create_by TEXT,
    create_time TEXT DEFAULT CURRENT_TIMESTAMP,
    success INTEGER,
    error_msg TEXT
);

-- ----------------------------
-- Table structure for sys_log_error
-- ----------------------------
DROP TABLE IF EXISTS sys_log_error;
CREATE TABLE sys_log_error (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    service_id TEXT,
    server_host TEXT,
    server_ip TEXT,
    env TEXT,
    method TEXT,
    request_uri TEXT,
    user_agent TEXT,
    stack_trace TEXT,
    exception_name TEXT,
    message TEXT,
    line_number INTEGER,
    remote_ip TEXT,
    method_class TEXT,
    file_name TEXT,
    method_name TEXT,
    params TEXT,
    create_by TEXT,
    create_time TEXT DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Table structure for sys_log_usual
-- ----------------------------
DROP TABLE IF EXISTS sys_log_usual;
CREATE TABLE sys_log_usual (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    service_id TEXT,
    server_host TEXT,
    server_ip TEXT,
    env TEXT,
    log_level TEXT,
    log_id TEXT,
    log_data TEXT,
    method TEXT,
    request_uri TEXT,
    remote_ip TEXT,
    method_class TEXT,
    method_name TEXT,
    user_agent TEXT,
    params TEXT,
    create_by TEXT,
    create_time TEXT DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    parent_id INTEGER DEFAULT 0,
    code TEXT,
    name TEXT,
    alias TEXT,
    path TEXT,
    source TEXT,
    sort INTEGER,
    category INTEGER,
    action INTEGER DEFAULT 0,
    is_open INTEGER DEFAULT 1,
    remark TEXT,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    title TEXT,
    category INTEGER,
    release_time TEXT,
    content TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER
);

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS sys_oss;
CREATE TABLE sys_oss (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    category INTEGER,
    oss_code TEXT,
    endpoint TEXT,
    access_key TEXT,
    secret_key TEXT,
    bucket_name TEXT,
    app_id TEXT,
    region TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_param
-- ----------------------------
DROP TABLE IF EXISTS sys_param;
CREATE TABLE sys_param (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    param_name TEXT,
    param_key TEXT,
    param_value TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS sys_post;
CREATE TABLE sys_post (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    category INTEGER,
    post_code TEXT,
    post_name TEXT,
    sort INTEGER,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER
);

-- ----------------------------
-- Table structure for sys_process_leave
-- ----------------------------
DROP TABLE IF EXISTS sys_process_leave;
CREATE TABLE sys_process_leave (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    process_definition_id TEXT,
    process_instance_id TEXT,
    start_time TEXT,
    end_time TEXT,
    reason TEXT,
    task_user TEXT,
    apply_time TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER
);

-- ----------------------------
-- Table structure for sys_region
-- ----------------------------
DROP TABLE IF EXISTS sys_region;
CREATE TABLE sys_region (
    code TEXT PRIMARY KEY,
    parent_code TEXT,
    ancestors TEXT,
    name TEXT,
    province_code TEXT,
    province_name TEXT,
    city_code TEXT,
    city_name TEXT,
    district_code TEXT,
    district_name TEXT,
    town_code TEXT,
    town_name TEXT,
    village_code TEXT,
    village_name TEXT,
    region_level INTEGER,
    sort INTEGER,
    remark TEXT
);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    parent_id INTEGER DEFAULT 0,
    role_name TEXT,
    role_alias TEXT,
    sort INTEGER,
    remark TEXT,
    deleted INTEGER DEFAULT 0
);

-- ----------------------------
-- Table structure for sys_sql
-- ----------------------------
DROP TABLE IF EXISTS sys_sql;
CREATE TABLE sys_sql (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sql_key TEXT UNIQUE,
    sql_value TEXT,
    remark TEXT,
    deleted INTEGER DEFAULT 0,
    sql_role TEXT,
    name TEXT,
    create_date TEXT DEFAULT CURRENT_TIMESTAMP,
    update_date TEXT,
    creator_id TEXT,
    updater_id TEXT
);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT DEFAULT '000000',
    account TEXT,
    password TEXT,
    name TEXT,
    real_name TEXT,
    avatar TEXT,
    email TEXT,
    phone TEXT,
    birthday TEXT,
    sex INTEGER,
    role_id TEXT,
    dept_id TEXT,
    post_id TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0,
    code TEXT,
    user_type INTEGER,
    pwd_update_time TEXT
);

-- ----------------------------
-- Indexes
-- ----------------------------
CREATE INDEX idx_sys_user_account ON sys_user(account);
CREATE INDEX idx_sys_menu_code ON sys_menu(code);
CREATE INDEX idx_sys_dict_code ON sys_dict(code);
CREATE INDEX idx_sys_dept_parent ON sys_dept(parent_id);
CREATE INDEX idx_sys_role_tenant ON sys_role(tenant_id);

DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    menu_id INTEGER,
    role_id INTEGER
);

DROP TABLE IF EXISTS sys_role_scope;
CREATE TABLE sys_role_scope (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    scope_category INTEGER,
    scope_id INTEGER,
    role_id INTEGER
);

DROP TABLE IF EXISTS sys_scope_api;
CREATE TABLE sys_scope_api (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    menu_id INTEGER,
    resource_code TEXT,
    scope_name TEXT,
    scope_path TEXT,
    scope_type INTEGER,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

DROP TABLE IF EXISTS sys_scope_data;
CREATE TABLE sys_scope_data (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    menu_id INTEGER,
    resource_code TEXT,
    scope_name TEXT,
    scope_field TEXT,
    scope_class TEXT,
    scope_column TEXT,
    scope_type INTEGER,
    scope_value TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

DROP TABLE IF EXISTS sys_sms;
CREATE TABLE sys_sms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT,
    category INTEGER,
    sms_code TEXT,
    template_id TEXT,
    access_key TEXT,
    secret_key TEXT,
    region_id TEXT,
    sign_name TEXT,
    remark TEXT,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

DROP TABLE IF EXISTS sys_top_menu;
CREATE TABLE sys_top_menu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT,
    code TEXT,
    name TEXT,
    source TEXT,
    sort INTEGER,
    create_user INTEGER,
    create_dept INTEGER,
    create_time TEXT,
    update_user INTEGER,
    update_time TEXT,
    status INTEGER,
    deleted INTEGER DEFAULT 0
);

DROP TABLE IF EXISTS sys_top_menu_setting;
CREATE TABLE sys_top_menu_setting (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    top_menu_id INTEGER,
    menu_id INTEGER
);

DROP TABLE IF EXISTS sys_user_app;
CREATE TABLE sys_user_app (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    user_ext TEXT
);

DROP TABLE IF EXISTS sys_user_dept;
CREATE TABLE sys_user_dept (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    dept_id INTEGER
);

DROP TABLE IF EXISTS sys_user_oauth;
CREATE TABLE sys_user_oauth (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tenant_id TEXT,
    uuid TEXT,
    user_id INTEGER,
    username TEXT,
    nickname TEXT,
    avatar TEXT,
    blog TEXT,
    company TEXT,
    location TEXT,
    email TEXT,
    remark TEXT,
    gender TEXT,
    source TEXT
);

DROP TABLE IF EXISTS sys_user_other;
CREATE TABLE sys_user_other (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    user_ext TEXT
);

DROP TABLE IF EXISTS sys_user_web;
CREATE TABLE sys_user_web (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    user_ext TEXT
);

DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL UNIQUE,
    user_name TEXT,
    last_login_time TEXT,
    online TEXT DEFAULT '0'
);

PRAGMA foreign_keys = ON;
