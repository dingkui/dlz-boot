<?xml version="1.0" encoding="UTF-8" ?>
<!--=========================================================================-->
<!--  Copyright sw 2022 All Rights Reserved. -->
<!--  @version	1.00												 -->
<!--=========================================================================-->

<sqlList>
	<sql sqlId="key.notice.list"><![CDATA[
        SELECT
            n.*,
            d.dict_value AS categoryName
        FROM sys_notice n
            LEFT JOIN ( SELECT * FROM sys_dict WHERE CODE = 'notice' ) d ON n.category = d.dict_key
        WHERE n.is_deleted = 0
           [and n.title like concat(concat('%', #{title}), '%')]
           [and n.category = #{category}]
    ]]></sql>


</sqlList>
