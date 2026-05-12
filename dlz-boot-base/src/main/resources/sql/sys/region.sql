<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
	<sql sqlId="key.region.lazyList"><![CDATA[
    SELECT
        region.*,
        ( SELECT CASE WHEN count( 1 ) > 0 THEN 1 ELSE 0 END FROM sys_region WHERE parent_code = region.code )
            AS "has_children"
    FROM
        sys_region region
    where 1=1
       [and region.parent_code = #{parentCode}]
       [and region.code like concat(concat('%', #{code}),'%')]
       [and region.name like concat(concat('%', #{name}),'%')]
    ]]></sql>
	<sql sqlId="key.region.lazyTree"><![CDATA[
        SELECT
            region.code AS "id",
            region.parent_code AS "parent_id",
            region.name AS "title",
            region.code AS "value",
            region.code AS "key",
            ( SELECT CASE WHEN count( 1 ) > 0 THEN 1 ELSE 0 END FROM sys_region WHERE parent_code = region.code ) AS "has_children"
        FROM
            sys_region region
        where 1=1
           [and region.parent_code = #{parentCode}]
           [and region.code like concat(concat('%', #{code}),'%')]
           [and region.name like concat(concat('%', #{name}),'%')]
        ORDER BY region.code
    ]]></sql>

</sqlList>
