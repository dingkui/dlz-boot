<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
	<sql sqlId="key.dept.lazyList"><![CDATA[
        SELECT
            dept.*,
            (SELECT CASE WHEN count( 1 ) > 0 THEN 1 ELSE 0 END
            FROM sys_dept WHERE parent_id = dept.id AND is_deleted = 0 )
                AS "has_children"
        FROM
            sys_dept dept
        WHERE dept.is_deleted = 0
            [and dept.parent_id = #{parentId}]
            [and dept.dept_name like concat(concat('%', #{deptName}),'%')]
            [and dept.full_name like concat(concat('%', #{fullName}),'%')]
        ORDER BY dept.sort
    ]]></sql>

    <sql sqlId="key.dept.tree"><![CDATA[
    select id, parent_id, dept_name as title, id as "value", id as "key" from sys_dept where is_deleted = 0 ORDER BY sort
    ]]></sql>

     <sql sqlId="key.dept.lazyTree"><![CDATA[
        SELECT id,parent_id,dept_name AS title,id AS "value",id AS "key",
            (SELECT CASE WHEN count(1) > 0 THEN 1 ELSE 0 END
                FROM sys_dept
                WHERE parent_id = dept.id and is_deleted = 0
            ) AS "has_children"
        FROM sys_dept dept
        WHERE dept.parent_id = #{parentId} AND dept.is_deleted = 0
        ORDER BY dept.sort
    ]]></sql>

</sqlList>
