package com.dlz.example.app.demo.controller;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.CurrentUser;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.boot.base.util.function.Func;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/** 仅从已认证身份获取 ID，用户和部门名称由宿主提供。 */
@RestController
@RequiredArgsConstructor
@Tag(name = "个人信息")
public class ProfileController {
    private final CurrentUser current;
    private final UserProvider users;
    private final DeptProvider departments;

    public record Profile(String name, List<String> departments) {}

    @GetMapping("/demo/me")
    @PreAuth("hasAuth()")
    @Operation(summary = "查看我的姓名和部门")
    public R<Profile> me() {
        var user = current.require();
        var name = users.name(user.getUserId()).orElse(user.getName());
        var ids = Func.toLongList(user.getDeptId()).stream().filter(Objects::nonNull).distinct().toList();
        var names = departments.names(ids);
        var labels = ids.stream().map(names::get).filter(Objects::nonNull).toList();
        return R.data(new Profile(name, labels));
    }
}
