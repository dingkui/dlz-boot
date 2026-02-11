package com.dlz.boot.app.sys.system.service;

import com.dlz.boot.app.sys.system.entity.User;

public interface IRemoteLoginService {
    /**
     * 登录
     * @param username
     * @param password
     * @return
     */
    User login(String username, String password);
}
