package com.dlz.example.app.demo.controller;

import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.example.app.demo.entity.User;
import com.dlz.boot.base.api.BaseController;
import com.dlz.boot.base.api.R;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.kit.cache.CacheHolder;
import com.dlz.kit.json.JSONMap;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@RequestMapping("/test")
@Tag(name = "基础示例")
public class TestController extends BaseController {
    @PreAuth("permitAll()")
    @Operation(summary = "公开接口")
    @GetMapping("/t")
    public R<String> detail() {
        return R.data("xxx");
    }

    @PreAuth("isAdministrator()")
    @Operation(summary = "清空缓存（仅管理员）")
    @GetMapping("/t3")
    public R<String> clearCache() {
        CacheHolder.clearAll();
        return R.data("");
    }

    @PreAuth("permitAll()")
    @Operation(summary = "分页查询示例用户")
    @GetMapping("/page")
    public R<Page<User>> page() {
        return R.data(DB.pojo.selectWrapper(User.class).page(1, 10).queryBeanPage());
    }

    @Operation(summary = "提交 JSON 参数")
    @PostMapping("/t4")
    public R<String> echo(@RequestBody JSONMap param) {
        return R.data("");
    }

    @PreAuth("hasPermission('order:read')")
    @Operation(summary = "验证订单读取权限")
    @GetMapping("/t2")
    public R<String> t2() {
        return R.data("ok");
    }
}
