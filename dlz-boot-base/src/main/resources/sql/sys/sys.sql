<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
    <!--项目服务信息表-分页-->
	<sql sqlId="key.sys.routes"><![CDATA[
        SELECT GROUP_CONCAT(r.role_alias) as alias, m.path
        FROM sys_role_menu rm
            LEFT JOIN sys_menu m ON rm.menu_id = m.id
            LEFT JOIN sys_role r ON rm.role_id = r.id
        WHERE m.path IS NOT NULL
          and m.is_deleted = 0
          AND rm.role_id IN (${roleIds})
        GROUP BY m.path
    ]]></sql>
	<sql sqlId="key.role.list"><![CDATA[
        select id, parent_id, role_name as title, id as "value", id as "key"
        from sys_role
        where is_deleted = 0
        [and role_alias <> #{excludeRole}]
    ]]></sql>
</sqlList>
