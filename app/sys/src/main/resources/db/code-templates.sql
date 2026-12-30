-- 适用于 SQLite 和 MySQL。重复初始化只补缺少的模板，保留管理员修改和停用状态。
CREATE TABLE IF NOT EXISTS sys_code_template (
    template_key VARCHAR(32) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 1
);

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'entity','DLZ 实体','package {{packageName}}.entity;

{{#hasSuperEntity}}import com.dlz.boot.base.api.BaseEntity;
{{/hasSuperEntity}}{{^hasSuperEntity}}import com.dlz.db.core.anno.IdType;
import com.dlz.db.core.anno.TableId;
{{/hasSuperEntity}}import com.dlz.db.core.anno.TableField;
import com.dlz.db.core.anno.TableName;
import lombok.Getter;
import lombok.Setter;
{{^hasSuperEntity}}
import java.io.Serializable;
{{/hasSuperEntity}}
@Getter
@Setter
@TableName(value = "{{tableName}}", comment = "{{tableComment}}")
public class {{entity}} {{#hasSuperEntity}}extends BaseEntity{{/hasSuperEntity}}{{^hasSuperEntity}}implements Serializable{{/hasSuperEntity}} {
    private static final long serialVersionUID = 1L;
{{#entityColumns}}
    {{#primaryKey}}@TableId(value = "{{name}}", type = IdType.{{#autoIncrement}}AUTO{{/autoIncrement}}{{^autoIncrement}}INPUT{{/autoIncrement}}){{/primaryKey}}{{^primaryKey}}@TableField(value = "{{name}}", comment = "{{comment}}"){{/primaryKey}}
    private {{javaType}} {{propertyName}};
{{/entityColumns}}}',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='entity');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'controller','业务控制器','package {{packageName}}.controller;

import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import {{packageName}}.entity.{{entity}};
{{#hasWrapper}}import {{packageName}}.vo.{{entity}}VO;
import {{packageName}}.wrapper.{{entity}}Wrapper;
{{/hasWrapper}}import {{validationPackage}}.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("{{apiPath}}")
public class {{entity}}Controller extends BaseDbController {
{{#hasWrapper}}    private final {{entity}}Wrapper wrapper = new {{entity}}Wrapper();
{{/hasWrapper}}
    @GetMapping("/detail")
    @PreAuth("hasPermission(''{{entityKey}}_view'')")
    public R<{{view}}> detail(@RequestParam("{{pkProperty}}") {{pkType}} key) {
        if (ObjectUtils.isEmpty(key)) return R.fail("请填写主键");
        {{entity}} row = DB.pojo.selectById({{entity}}.class, key);
        return row == null ? R.fail("记录不存在") : result(row);
    }

    @GetMapping({"/list", "/page"})
    @PreAuth("hasPermission(''{{entityKey}}_view'')")
    public R<Page<{{view}}>> list(@RequestParam Map<String, Object> params, Query query) {
        if (query.getCurrent() == null || query.getCurrent() < 1 || query.getSize() == null
                || query.getSize() < 1 || query.getSize() > 100 || (long) query.getCurrent() * query.getSize() > Integer.MAX_VALUE) {
            return R.fail("页码或每页条数无效");
        }
        Page<{{entity}}> page = mkQuery({{entity}}.class, query, params).queryBeanPage();
        return R.data({{#hasWrapper}}wrapper.pageVO(page){{/hasWrapper}}{{^hasWrapper}}page{{/hasWrapper}});
    }

    @PostMapping("/save")
    @PreAuth("hasPermission(''{{entityKey}}_add'')")
    public R<{{view}}> save(@Valid @RequestBody {{entity}} input) {
        {{entity}} row = writable(input);
{{#generatedKey}}        row.set{{pkSuffix}}(null);
{{/generatedKey}}{{^generatedKey}}        if (ObjectUtils.isEmpty(row.get{{pkSuffix}}())) return R.fail("请填写主键");
{{/generatedKey}}        return result(DB.pojo.insert(row));
    }

    @PostMapping("/update")
    @PreAuth("hasPermission(''{{entityKey}}_edit'')")
    public R<{{view}}> update(@Valid @RequestBody {{entity}} input) {
        if (ObjectUtils.isEmpty(input.get{{pkSuffix}}())) return R.fail("请填写主键");
        {{entity}} row = writable(input);
        return DB.pojo.updateById(row) == 1 ? result(row) : R.fail("记录不存在");
    }

    /** 兼容旧前端。根据实际写入操作再次校验权限。 */
    @PostMapping("/submit")
    @PreAuth("hasPermission(''{{entityKey}}_add'') or hasPermission(''{{entityKey}}_edit'')")
    public R<{{view}}> submit(@Valid @RequestBody {{entity}} input) {
{{#generatedKey}}        boolean editing = input.get{{pkSuffix}}() != null;
{{/generatedKey}}{{^generatedKey}}        if (ObjectUtils.isEmpty(input.get{{pkSuffix}}())) return R.fail("请填写主键");
        boolean editing = DB.pojo.existsById({{entity}}.class, input.get{{pkSuffix}}());
{{/generatedKey}}        if (!AuthUtil.hasPermission(editing ? "{{entityKey}}_edit" : "{{entityKey}}_add")) {
            throw new SecureException(ResultCode.FORBIDDEN);
        }
        return editing ? update(input) : save(input);
    }

    @PostMapping("/remove")
    @PreAuth("hasPermission(''{{entityKey}}_delete'')")
    public R<Void> remove(@RequestParam("ids") List<{{pkType}}> ids) {
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(ObjectUtils::isEmpty)) {
            return R.fail("请选择要删除的记录");
        }
        return R.status(DB.pojo.deleteByIds({{entity}}.class, ids) > 0);
    }

    private {{entity}} writable({{entity}} input) {
        {{entity}} row = new {{entity}}();
        BeanUtils.copyProperties(input, row, "deleted"{{#hasSuperEntity}}, "createUser", "createDept", "createTime", "updateUser", "updateTime"{{/hasSuperEntity}});
        return row;
    }

    private R<{{view}}> result({{entity}} row) {
        return R.data({{#hasWrapper}}wrapper.entityVO(row){{/hasWrapper}}{{^hasWrapper}}row{{/hasWrapper}});
    }
}',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='controller');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'vo','展示对象','package {{packageName}}.vo;

import {{packageName}}.entity.{{entity}};
import lombok.Getter;
import lombok.Setter;

/** 在此扩展仅用于展示的字段。 */
@Getter
@Setter
public class {{entity}}VO extends {{entity}} {
    private static final long serialVersionUID = 1L;
}',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='vo');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'wrapper','展示对象转换','package {{packageName}}.wrapper;

import com.dlz.boot.base.api.BaseEntityWrapper;
import {{packageName}}.entity.{{entity}};
import {{packageName}}.vo.{{entity}}VO;
import org.springframework.beans.BeanUtils;

public class {{entity}}Wrapper extends BaseEntityWrapper<{{entity}}, {{entity}}VO> {
    @Override
    public {{entity}}VO entityVO({{entity}} row) {
        {{entity}}VO view = new {{entity}}VO();
        BeanUtils.copyProperties(row, view);
        return view;
    }
}',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='wrapper');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'option','DLZ CRUD 配置','{
  "title": {{titleJson}},
  "rowKey": "{{pkProperty}}",
{{#ge}}  "ge": "{{serviceName}}/{{entityKey}}",
{{/ge}}  "table": { "index": true, "actions": { "fixed": "right" } },
  "form": { "columns": 2 },
  "column": {{columnsJson}}
}',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='option');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'crud','Vue 3 页面','<script setup lang="ts">
import { DlzCrud, {{^ge}}bootProvider, {{/ge}}type CrudOption } from ''@dlzio/crud''
{{^ge}}import { request, can } from ''../../core/session''
{{/ge}}import schema from ''./{{entityKey}}.option.json''

const option: CrudOption = {
  ...(schema as CrudOption),
{{^ge}}  provider: bootProvider(''{{apiPath}}'', { request, rowKey: ''{{pkProperty}}'' }),
  permission: {
    add: can(''{{entityKey}}_add''), detail: can(''{{entityKey}}_view''),
    edit: can(''{{entityKey}}_edit'') && can(''{{entityKey}}_view''), remove: can(''{{entityKey}}_delete'')
  },
{{/ge}}}
</script>

<template>
  <DlzCrud {{^ge}}v-if="can(''{{entityKey}}_view'')" {{/ge}}:option="option" />
</template>',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='crud');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'sql','GE 自定义分页查询','SELECT {{sqlColumns}}
FROM {{tableName}}
{{#logicalDelete}}WHERE deleted = 0
{{/logicalDelete}}ORDER BY {{pkName}} DESC',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='sql');

INSERT INTO sys_code_template(template_key,name,content,enabled)
SELECT 'menu','GE 菜单和按钮权限','INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{menuId}},0,''{{entityKey}}_page'',''{{menuName}}'',''menu'',''/ge/{{serviceName}}/{{entityKey}}'',0,1,0,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0);
INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{queryMenuId}},(SELECT id FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0),''{{entityKey}}'',''查询'',''list'',''/ge/{{serviceName}}/{{entityKey}}'',1,2,0,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}'' AND deleted=0);
INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{viewMenuId}},(SELECT id FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0),''{{entityKey}}_view'',''查看'',''view'',''/ge/{{serviceName}}/{{entityKey}}'',2,2,2,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}_view'' AND deleted=0);
INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{addMenuId}},(SELECT id FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0),''{{entityKey}}_add'',''新增'',''add'',''/ge/{{serviceName}}/{{entityKey}}'',3,2,1,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}_add'' AND deleted=0);
INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{editMenuId}},(SELECT id FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0),''{{entityKey}}_edit'',''编辑'',''edit'',''/ge/{{serviceName}}/{{entityKey}}'',4,2,2,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}_edit'' AND deleted=0);
INSERT INTO sys_menu (id,parent_id,code,name,alias,path,sort,category,action,is_open,deleted)
SELECT {{removeMenuId}},(SELECT id FROM sys_menu WHERE code=''{{entityKey}}_page'' AND deleted=0),''{{entityKey}}_delete'',''删除'',''delete'',''/ge/{{serviceName}}/{{entityKey}}'',5,2,3,1,0
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE code=''{{entityKey}}_delete'' AND deleted=0);',1
WHERE NOT EXISTS (SELECT 1 FROM sys_code_template WHERE template_key='menu');
