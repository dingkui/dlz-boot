package com.dlz.boot.app.sys.ge.code;

import com.dlz.boot.app.sys.ge.entity.CodeTemplate;
import com.dlz.boot.app.sys.ge.code.support.TemplateRenderer;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(TemplateController.PATH)
@Api(tags = "代码模板")
@PreAuth("isAdministrator()")
public class TemplateController {
    public static final String PATH = "/ge/code/template";

    @GetMapping("/list")
    @ApiOperation("分页查询模板摘要")
    public R<Page<CodeTemplate>> list(
            @RequestParam(name = "templateKey", required = false) String templateKey,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "enabled", required = false) Integer enabled,
            @RequestParam(name = "current", defaultValue = "1") int current,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        if (current < 1 || size < 1) return R.fail(400, "页码和每页数量必须大于 0");
        if (StringUtils.hasText(templateKey) && !TemplateRenderer.KEYS.contains(templateKey)) {
            return R.fail(400, "不支持的模板标识");
        }
        return R.data(DB.pojo.selectWrapper(CodeTemplate.class,
                        CodeTemplate::getTemplateKey, CodeTemplate::getName, CodeTemplate::getEnabled)
                .in(CodeTemplate::getTemplateKey, TemplateRenderer.KEYS)
                .eq(StringUtils.hasText(templateKey), CodeTemplate::getTemplateKey, templateKey)
                .like(StringUtils.hasText(name), CodeTemplate::getName, name)
                .eq(enabled != null, CodeTemplate::getEnabled, enabled)
                .orderByAsc(CodeTemplate::getTemplateKey)
                .page(current, size).queryBeanPage());
    }

    @GetMapping("/detail")
    @ApiOperation("读取模板正文")
    public R<CodeTemplate> detail(@RequestParam("templateKey") String templateKey) {
        if (!TemplateRenderer.KEYS.contains(templateKey)) return R.fail(400, "不支持的模板标识");
        CodeTemplate template = DB.pojo.selectById(CodeTemplate.class, templateKey);
        return template == null ? R.fail(404, "模板不存在") : R.data(template);
    }

    @PostMapping(value = "/submit", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiOperation("新增、修改或启停模板")
    public R<Void> submit(@RequestBody CodeTemplate template) {
        String key = template.getTemplateKey();
        if (key == null || !TemplateRenderer.KEYS.contains(key)) return R.fail(400, "不支持的模板标识");
        Integer enabled = template.getEnabled();
        if (enabled != null && enabled != 0 && enabled != 1) return R.fail(400, "enabled 只能是 0 或 1");
        CodeTemplate stored = DB.pojo.selectById(CodeTemplate.class, key);
        if (stored == null || template.getName() != null) {
            String name = template.getName();
            if (!StringUtils.hasText(name) || name.length() > 100 || name.contains("<") || name.contains(">")) {
                return R.fail(400, "模板名称必须为 1 到 100 个字符的纯文本");
            }
            template.setName(name.trim());
        }
        if (stored != null && template.getName() == null && template.getContent() == null && enabled == null) {
            return R.fail(400, "请提供需要修改的模板字段");
        }
        // 停用时无需重新提交正文，重新启用则校验库中保存的版本。
        if (stored == null || template.getContent() != null || Integer.valueOf(1).equals(enabled)) {
            String content = template.getContent();
            if (content == null && stored != null) content = stored.getContent();
            if (!StringUtils.hasText(content)) return R.fail(400, "模板正文不能为空");
            try {
                TemplateRenderer.validate(key, content);
            } catch (IllegalArgumentException invalid) {
                return R.fail(400, invalid.getMessage());
            }
        }
        if (stored == null) {
            if (enabled == null) template.setEnabled(1);
            DB.pojo.insert(template);
            return R.status(true);
        }
        return R.status(DB.pojo.updateById(template) > 0);
    }
}
