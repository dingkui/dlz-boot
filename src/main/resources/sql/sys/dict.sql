<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
    <!--项目服务信息表-分页-->
	<sql sqlId="key.dict.parentTree"><![CDATA[
        select id, parent_id, dict_value as title, id as "value", id as "key"
          from sys_dict_biz
         where is_deleted = 0
           and is_sealed = 0
           and parent_id = 0
         order by sort
    ]]></sql>
    <!--项目服务信息表-分页-->
	<sql sqlId="key.dict.tree"><![CDATA[
        select id, parent_id, dict_value as title, id as "value", id as "key"
          from sys_dict_biz
         where is_deleted = 0
           and is_sealed = 0
         order by sort
    ]]></sql>

</sqlList>
