package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.app.sys.auth.aspect.RoleConstant;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.cache.CacheHolder;
import com.dlz.comm.json.JSONMap;
import com.dlz.framework.db.holder.BeanInfoHolder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/cache")
@Api(value = "缓存管理", tags = "缓存管理")
@PreAuth(RoleConstant.IS_ADMINISTRATOR)
public class CacheController extends BaseController {

    @GetMapping({"/clearAll"})
    @ApiOperation(value = "清除所有系统缓存", notes = "清除系统缓存")
    public R<Boolean> clearAll() {
        CacheHolder.clearAll();
        BeanInfoHolder.clearAll();
        return R.status(true);
    }

    @GetMapping({"/list"})
    @ApiOperation(value = "所有系统缓存", notes = "所有系统缓存")
    public R<List<JSONMap>> list() {
        return R.data(CacheHolder.cacheInfos());
    }
    @GetMapping({"/clear/{cacheName}"})
    @ApiOperation(value = "清除缓存", notes = "清除缓存")
    public R<Boolean> clear(@PathVariable String cacheName) {
        CacheHolder.clear(cacheName);
        return R.status(true);
    }

    @GetMapping({"/clearMenu"})
    @ApiOperation(value = "清除系统菜单缓存", notes = "清除系统菜单缓存")
    public R<Boolean> clearMenu() {
        SysCacheEnums.MENU.clear();
        return R.status(true);
    }

    @GetMapping({"/clearParam"})
    @ApiOperation(value = "清除系统参数缓存", notes = "清除系统参数缓存")
    public R<Boolean> clearParam() {
        SysCacheEnums.PARAM.clear();
        return R.status(true);
    }

    @GetMapping({"/clearDict"})
    @ApiOperation(value = "清除系统字典缓存", notes = "清除系统字典缓存")
    public R<Boolean> clearDict() {
        SysCacheEnums.DICT.clear();
        return R.status(true);
    }

    @GetMapping({"/clearUser"})
    @ApiOperation(value = "清除系统用户缓存", notes = "清除系统用户缓存")
    public R<Boolean> clearUser() {
        SysCacheEnums.USER.clear();
        return R.status(true);
    }

    @GetMapping({"/clearBiz"})
    @ApiOperation(value = "清除所有业务缓存", notes = "清除所有业务缓存")
    public R<Boolean> clearBiz() {
        SysCacheEnums.DICT_BIZ.clear();
        return R.status(true);
    }
}
