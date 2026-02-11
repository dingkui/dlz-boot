package com.dlz.boot.app.sys.auth.dto;

import com.dlz.boot.core.secure.TokenUser;
import lombok.Data;

import java.util.List;

@Data
public class AuthUserInfo extends TokenUser{
    private String avatar;//头像
    private List<String> permission;//权限名称
}
