package com.dlz.boot.app.sys.auth.dto;

import com.dlz.boot.base.auth.model.TokenUser;
import lombok.Data;

@Data
public class AuthUserInfo extends TokenUser{
    private boolean pwdExpired;
    private String avatar;//头像

}
