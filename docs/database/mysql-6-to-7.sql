-- 仅在已备份的 DLZ 6.x 或早期 7.x 数据库副本上预演。要求 MySQL 8 和当前库的 DDL 权限。
-- 用 mysql 命令行客户端在选定的库执行。DDL 会隐式提交，旧程序切换前请停止写入。
-- 跳过不存在的可选模块表。两个删除标志并存时中止，由管理员核对数据后再执行。
-- 启用代码生成器时，升级完成后另行执行 app/sys/src/main/resources/db/code-templates.sql 初始化模板。
DELIMITER //
CREATE PROCEDURE dlz_upgrade_boot7()
BEGIN
    DECLARE finished BOOLEAN DEFAULT FALSE;
    DECLARE target_table VARCHAR(64);
    DECLARE old_flags CURSOR FOR
        SELECT table_name FROM information_schema.columns
         WHERE table_schema = DATABASE() AND column_name = 'is_deleted'
           AND table_name IN ('sys_attach','sys_client','sys_code','sys_datasource','sys_dept','sys_dict','sys_dict_biz','sys_menu','sys_notice','sys_oss','sys_param','sys_post','sys_role','sys_scope_api','sys_scope_data','sys_sms','sys_sql','sys_top_menu','sys_user');
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = TRUE;

    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = DATABASE() AND column_name IN ('is_deleted','deleted')
                 AND table_name IN ('sys_attach','sys_client','sys_code','sys_datasource','sys_dept','sys_dict','sys_dict_biz','sys_menu','sys_notice','sys_oss','sys_param','sys_post','sys_role','sys_scope_api','sys_scope_data','sys_sms','sys_sql','sys_top_menu','sys_user')
               GROUP BY table_name HAVING COUNT(*) > 1) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Both is_deleted and deleted exist. Reconcile columns first.';
    END IF;
    OPEN old_flags;
    flag_loop: LOOP
        FETCH old_flags INTO target_table;
        IF finished THEN LEAVE flag_loop; END IF;
        SET @dlz_rename = CONCAT('ALTER TABLE ', target_table, ' RENAME COLUMN is_deleted TO deleted');
        PREPARE rename_flag FROM @dlz_rename;
        EXECUTE rename_flag;
        DEALLOCATE PREPARE rename_flag;
    END LOOP;
    CLOSE old_flags;
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
               AND table_name='sys_user' AND column_name='password'
               AND data_type='varchar' AND character_maximum_length < 255) THEN
        ALTER TABLE sys_user MODIFY COLUMN password VARCHAR(255) NULL;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_user')
       AND NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_user' AND column_name='pwd_update_time') THEN
        ALTER TABLE sys_user ADD COLUMN pwd_update_time DATETIME NULL;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_log_api')
       AND NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_log_api' AND column_name='success') THEN
        ALTER TABLE sys_log_api ADD COLUMN success TINYINT(1) NULL;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_log_api')
       AND NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_log_api' AND column_name='error_msg') THEN
        ALTER TABLE sys_log_api ADD COLUMN error_msg VARCHAR(255) NULL;
    END IF;
    -- 保留已有代码生成配置。GE 资源名和页面配置由管理员执行生成时写入。
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_code') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_code' AND column_name='name') THEN
            ALTER TABLE sys_code ADD COLUMN `name` VARCHAR(128) NULL COMMENT 'GE 资源名';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_code' AND column_name='columns') THEN
            ALTER TABLE sys_code ADD COLUMN `columns` MEDIUMTEXT NULL COMMENT '数据库字段定义';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_code' AND column_name='setting') THEN
            ALTER TABLE sys_code ADD COLUMN `setting` MEDIUMTEXT NULL COMMENT '生成设置';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_code' AND column_name='options') THEN
            ALTER TABLE sys_code ADD COLUMN `options` MEDIUMTEXT NULL COMMENT 'GE 页面配置';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_code' AND column_name='deleted') THEN
            ALTER TABLE sys_code ADD COLUMN `deleted` INT DEFAULT 0;
        END IF;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_datasource') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_datasource' AND column_name='deleted') THEN
            ALTER TABLE sys_datasource ADD COLUMN `deleted` INT DEFAULT 0;
        ELSEIF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_datasource' AND column_name='deleted' AND column_default IS NULL) THEN
            ALTER TABLE sys_datasource ALTER COLUMN deleted SET DEFAULT 0;
        END IF;
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='sys_sql') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='sql_role') THEN
            ALTER TABLE sys_sql ADD COLUMN `sql_role` VARCHAR(1000) NULL;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='name') THEN
            ALTER TABLE sys_sql ADD COLUMN `name` VARCHAR(255) NULL;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='deleted') THEN
            ALTER TABLE sys_sql ADD COLUMN `deleted` INT DEFAULT 0;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='remark') THEN
            ALTER TABLE sys_sql ADD COLUMN `remark` TEXT NULL;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='create_date') THEN
            ALTER TABLE sys_sql ADD COLUMN `create_date` DATETIME DEFAULT CURRENT_TIMESTAMP;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='update_date') THEN
            ALTER TABLE sys_sql ADD COLUMN `update_date` DATETIME NULL;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='creator_id') THEN
            ALTER TABLE sys_sql ADD COLUMN `creator_id` VARCHAR(64) NULL;
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
                       AND table_name='sys_sql' AND column_name='updater_id') THEN
            ALTER TABLE sys_sql ADD COLUMN `updater_id` VARCHAR(64) NULL;
        END IF;
    END IF;
END//
DELIMITER ;
CALL dlz_upgrade_boot7();
DROP PROCEDURE dlz_upgrade_boot7;

CREATE TABLE IF NOT EXISTS `sys_region`  (
  `code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区划编号',
  `parent_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父区划编号',
  `ancestors` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '祖区划编号',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区划名称',
  `province_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省级区划编号',
  `province_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省级名称',
  `city_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '市级区划编号',
  `city_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '市级名称',
  `district_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区级区划编号',
  `district_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区级名称',
  `town_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '镇级区划编号',
  `town_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '镇级名称',
  `village_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '村级区划编号',
  `village_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '村级名称',
  `region_level` int(2) NULL DEFAULT NULL COMMENT '层级',
  `sort` int(2) NULL DEFAULT NULL COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '行政区划表';

CREATE TABLE IF NOT EXISTS sys_sql (
  id INT NOT NULL AUTO_INCREMENT,
  sql_key VARCHAR(190) NOT NULL,
  sql_value MEDIUMTEXT,
  sql_role VARCHAR(1000),
  name VARCHAR(255),
  create_date DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_date DATETIME,
  creator_id VARCHAR(64),
  updater_id VARCHAR(64),
  remark TEXT,
  deleted INT DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sql_key (sql_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_login_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(255),
  last_login_time DATETIME,
  online CHAR(1) DEFAULT '0',
  PRIMARY KEY (id),
  UNIQUE KEY uk_login_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
