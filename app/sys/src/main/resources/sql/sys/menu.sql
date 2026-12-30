<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
	<sql sqlId="key.menu.lazyList"><![CDATA[
        SELECT
            menu.*,
            (SELECT CASE WHEN count( 1 ) > 0 THEN 1 ELSE 0 END
            FROM sys_menu WHERE parent_id = menu.id AND deleted = 0 )
                AS "has_children"
        FROM
            sys_menu menu
        WHERE menu.deleted = 0
            [and menu.parent_id = #{parentId}]
            [and menu.name like concat(concat('%', #{name}),'%')]
            [and menu.code like concat(concat('%', #{code}),'%')]
            [and menu.alias like concat(concat('%', #{alias}),'%')]
        ORDER BY menu.sort
    ]]></sql>

	<sql sqlId="key.menu.lazyMenuList"><![CDATA[
        SELECT
            menu.*,
            ( SELECT CASE WHEN count( 1 ) > 0 THEN 1 ELSE 0 END
                FROM sys_menu
                WHERE parent_id = menu.id AND deleted = 0  AND category = 1
            ) AS "has_children"
        FROM
            sys_menu menu
        WHERE menu.deleted = 0 AND menu.category = 1
            [and menu.parent_id = #{parentId}]
            [and menu.name like concat(concat('%', #{name}),'%')]
            [and menu.code like concat(concat('%', #{code}),'%')]
            [and menu.alias like concat(concat('%', #{alias}),'%')]
        ORDER BY menu.sort
    ]]></sql>

	<sql sqlId="key.menu.tree"><![CDATA[
        select id, parent_id, name as title, id as "value", id as "key"
        from sys_menu
        where deleted = 0
          [and category = #{category}]
    ]]></sql>
	<sql sqlId="key.menu.roleMenu"><![CDATA[
        select * from sys_menu
        where deleted = 0
          [and id IN ( SELECT menu_id FROM sys_role_menu WHERE role_id IN (${roleId}))]
          [AND id IN ( SELECT menu_id FROM sys_top_menu_setting WHERE top_menu_id = #{topMenuId})]
    ]]></sql>

    <sql sqlId="key.menu.buttons"><![CDATA[
        SELECT id, parent_id,CODE,NAME,alias,path,source,action,sort
          FROM sys_menu
         WHERE deleted = 0
           and category = 2
           and parent_id IN (SELECT id FROM sys_menu WHERE deleted = 0)
          [AND id IN (SELECT rm.menu_id FROM sys_role_menu rm JOIN sys_role r ON rm.role_id = r.id WHERE r.deleted = 0 AND rm.role_id IN (${roles}))]
    ]]></sql>

    <sql sqlId="key.menu.rights"><![CDATA[
        SELECT code FROM sys_menu
        WHERE deleted = 0
          and  category = 2
          [and id IN (SELECT rm.menu_id FROM sys_role_menu rm JOIN sys_role r ON rm.role_id = r.id WHERE r.deleted = 0 AND rm.role_id IN (${roles}))]
    ]]></sql>

    <!-- 获取角色对应的菜单id -->
    <sql sqlId="key.menu.role_menus"><![CDATA[
        select menu_id from sys_role_menu where role_id in (${roles})
        UNION ALL
        select parent_id from sys_menu where deleted = 0 and id in ( select menu_id from sys_role_menu where role_id in (${roles}))
    ]]></sql>

    <sql sqlId="key.menu.grantTopTreeByRole"><![CDATA[
        select id, parent_id, name as title, id as "value", id as "key"
        from sys_menu
        where category = 1
          and deleted = 0
          and id in (${key.menu.role_menus})
        order by sort
    ]]></sql>

    <sql sqlId="key.menu.grantDataScopeTree"><![CDATA[
        SELECT id, parent_id,NAME AS title, id AS "value",id AS "key"
        FROM sys_menu
        WHERE category = 1
          AND deleted = 0
          AND id IN ( SELECT menu_id FROM sys_scope_data WHERE deleted = 0 AND menu_id IS NOT NULL )

        UNION ALL

        SELECT id, menu_id AS parent_id, scope_name AS title, id AS "value", id AS "key"
        FROM sys_scope_data
        WHERE deleted = 0
          AND menu_id IS NOT NULL
    ]]></sql>

    <sql sqlId="key.menu.grantApiScopeTree"><![CDATA[
        SELECT id, parent_id,NAME AS title, id AS "value",id AS "key"
        FROM sys_menu
        WHERE category = 1
          AND deleted = 0
          AND id IN ( SELECT menu_id FROM sys_scope_api WHERE deleted = 0 AND menu_id IS NOT NULL )
        UNION ALL
        SELECT id, menu_id AS parent_id, scope_name AS title, id AS "value", id AS "key"
        FROM sys_scope_api
        WHERE deleted = 0
          AND menu_id IS NOT NULL
    ]]></sql>

    <sql sqlId="key.menu.grantDataScopeTreeByRole"><![CDATA[
        SELECT id, parent_id,NAME AS title, id AS "value",id AS "key"
        FROM sys_menu
        WHERE category = 1
          AND deleted = 0
          AND id IN ( SELECT menu_id FROM sys_scope_data WHERE deleted = 0 AND menu_id IS NOT NULL )
          AND id IN ( ${${key.menu.role_menus})

        UNION ALL

        SELECT id, menu_id AS parent_id, scope_name AS title, id AS "value", id AS "key"
        FROM sys_scope_data
        WHERE deleted = 0
          AND menu_id IN ( ${${key.menu.role_menus})
          AND menu_id IS NOT NULL
    ]]></sql>

    <sql sqlId="key.menu.grantApiScopeTreeByRole"><![CDATA[
        SELECT id, parent_id,NAME AS title, id AS "value",id AS "key"
        FROM sys_menu
        WHERE category = 1
          AND deleted = 0
          AND id IN ( SELECT menu_id FROM sys_scope_api WHERE deleted = 0 AND menu_id IS NOT NULL )
          AND id IN ( ${${key.menu.role_menus})

        UNION ALL

        SELECT id, menu_id AS parent_id, scope_name AS title, id AS "value", id AS "key"
        FROM sys_scope_api
        WHERE deleted = 0
          AND menu_id IN ( ${${key.menu.role_menus})
          AND menu_id IS NOT NULL
    ]]></sql>

    <sql sqlId="key.menu.authRoutes"><![CDATA[
        SELECT GROUP_CONCAT(r.role_alias) as alias,m.path
        FROM sys_role_menu rm
            LEFT JOIN sys_menu m ON rm.menu_id = m.id
            LEFT JOIN sys_role r ON rm.role_id = r.id
        WHERE rm.role_id IN (${roles})
          AND m.path IS NOT NULL
          and m.deleted = 0
        GROUP BY m.path
    ]]></sql>

</sqlList>
