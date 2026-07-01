package com.dlz.boot.app.sys.system.service.impl;


import com.dlz.boot.app.sys.auth.enums.UserEnum;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.*;
import com.dlz.boot.app.sys.system.excel.UserExcel;
import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.app.sys.system.vo.UserVO;
import com.dlz.boot.app.sys.system.wrapper.UserWrapper;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.boot.base.util.crypto.DigestUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.dto.Page;
import com.dlz.db.modal.wrapper.PojoQuery;
import com.dlz.kit.consts.Str;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.DateUtil;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
@AllArgsConstructor
public class UserServiceImpl implements IUserService {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(User user) {
        if (StringUtils.isNotEmpty(user.getPassword())) {
            user.setPassword(DigestUtil.encrypt(user.getPassword()));
        }
        long userCount = DB.Pojo.selectW(User.class).eq(User::getAccount, user.getAccount()).count();
        if (userCount > 0 && StringUtils.isEmpty(user.getId())) {
            throw new ValidateException(StringUtils.formatMsg("当前用户 [{}] 已存在!", user.getAccount()));
        }
        DB.Pojo.insert(user);
        return submitUserDept(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(User user) {
        return updateUserInfo(user) && submitUserDept(user);
    }

    @Override
    public boolean updateUserInfo(User user) {
        final String password = user.getPassword();
        if (StringUtils.isNotEmpty(password)) {
            if (password.length() == 32) {
                user.setPassword(DigestUtil.sha1Hex(password));
            } else {
                user.setPassword(DigestUtil.encrypt(password));
            }
        } else {
            user.setPassword(null);
        }
        DB.Pojo.updateById(user);
        return true;
    }

    private boolean submitUserDept(User user) {
        final List<UserDept> uerDeptList = Arrays.stream(user.getDeptId().split(",")).map(deptId -> {
            UserDept userDept = new UserDept();
            userDept.setUserId(user.getId());
            userDept.setDeptId(Long.valueOf(deptId));
            return userDept;
        }).collect(Collectors.toList());
        DB.Pojo.deleteW(UserDept.class).eq(UserDept::getUserId, user.getId()).execute();
        DB.Batch.pojoInsert(uerDeptList);
        return true;
    }


    @Override
    public Page<UserVO> selectUserSearch(UserVO user, Query query) {
        final PojoQuery<User> queryWrapper = DB.Pojo.selectW(User.class).page(query.toPage());
        if (StringUtil.isNotBlank(user.getName())) {
            queryWrapper.like(User::getName, user.getName());
        }
        if (StringUtil.isNotBlank(user.getDeptName())) {
            String deptIds = SysCache.getDeptIds(user.getDeptName());
            if (StringUtil.isNotBlank(deptIds)) {
                queryWrapper.in(User::getDeptId, Func.toStrList(deptIds));
            }
        }
        if (StringUtil.isNotBlank(user.getPostName())) {
            String postIds = SysCache.getPostIds(user.getPostName());
            if (StringUtil.isNotBlank(postIds)) {
                queryWrapper.in(User::getPostId, Func.toStrList(postIds));
            }
        }
        Page<User> pages = queryWrapper.queryPage(User.class);
        return UserWrapper.build().toVo(pages);
    }


    @Override
    public boolean grant(String userIds, String roleIds) {
        return DB.Pojo.updateW(User.class)
                .set(User::getRoleId, roleIds)
                .in(User::getId, userIds).execute() > 0;
    }

    @Override
    public String resetPassword(String userIds) {
        Integer len = ParamCache.getInt(ParamCache.DEFAULT_PARAM_PASSWORD_RANDOM, 0);
        String nPass = ParamCache.getStr(ParamCache.DEFAULT_PARAM_PASSWORD, "123456");
        if (len > 0) {
            nPass += getRandom(len);
        }
        DB.Pojo.updateW(User.class)
                .set(User::getPassword, DigestUtil.encrypt(nPass))
                .set(User::getUpdateTime, DateUtil.now())
                .in(User::getId, userIds).execute();
        return nPass;
    }

    private static String getRandom(Integer len) {
        if (len == 0) {
            return "";
        }
        if (len > 10) {
            len = 10;
        }
        int max = ValUtil.toInt(Math.pow(ValUtil.toDouble(10), len.doubleValue()));
        int min = ValUtil.toInt(Math.pow(ValUtil.toDouble(10), len.doubleValue() - 1));
        Integer randomInt = new Random().nextInt(max - min) + min;
        return randomInt.toString();
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword, String newPassword1) {
        User user = getById(userId);
        if (!newPassword.equals(newPassword1)) {
            throw new ValidateException("请输入正确的确认密码!");
        }
        if (!user.getPassword().equals(DigestUtil.hex(oldPassword))) {
            throw new ValidateException("原密码不正确!");
        }

        return DB.Pojo.updateW(User.class).set(User::getPassword, DigestUtil.hex(newPassword)).eq(User::getId, userId).execute() > 0;
    }

    @Override
    public boolean removeUser(String userIds) {
        if (Func.contains(Func.toLongArray(userIds), AuthUtil.getUserId())) {
            throw new ValidateException("不能删除本账号!");
        }
        return DB.Pojo.updateW(User.class).set(User::getDeleted, 1).in(User::getId, Func.toLongList(userIds)).execute() > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importUser(List<UserExcel> data, Boolean isCovered) {
        data.forEach(userExcel -> {
            User user = Objects.requireNonNull(BeanUtil.copy(userExcel, User.class));
            // 设置用户平台
            user.setUserType(DictCache.USER_TYPE.getIntKey(userExcel.getUserTypeName(), 1));
            // 设置部门ID
            user.setDeptId(Func.toStrWithEmpty(SysCache.getDeptIds(userExcel.getDeptName()), Str.EMPTY));
            // 设置岗位ID
            user.setPostId(Func.toStrWithEmpty(SysCache.getPostIds(userExcel.getPostName()), Str.EMPTY));
            // 设置角色ID
            user.setRoleId(Func.toStrWithEmpty(SysCache.getRoleIds(userExcel.getRoleName()), Str.EMPTY));
            // 覆盖数据
            if (isCovered) {
                // 查询用户是否存在
                User oldUser = SysCache.getUser(userExcel.getAccount());
                if (oldUser != null && oldUser.getId() != null) {
                    user.setId(oldUser.getId());
                    this.updateUser(user);
                    if (!user.getDeptId().equals(oldUser.getDeptId())) {

                        DB.Pojo.deleteW(UserDept.class).eq(UserDept::getUserId, user.getId()).execute();
                        final List<UserDept> collect = Func.toLongList(user.getDeptId()).stream().map(deptId -> {
                            UserDept userDept = new UserDept();
                            userDept.setUserId(user.getId());
                            userDept.setDeptId(deptId);
                            return userDept;
                        }).collect(Collectors.toList());
                        DB.Batch.pojoInsert(collect);
                    }
                    return;
                }
            }
            final List<UserDept> collect = Func.toLongList(user.getDeptId()).stream().map(deptId -> {
                UserDept userDept = new UserDept();
                userDept.setUserId(user.getId());
                userDept.setDeptId(deptId);
                return userDept;
            }).collect(Collectors.toList());
            DB.Batch.pojoInsert(collect);
            // 获取默认密码配置
            String initPassword = ParamCache.getStr(ParamCache.DEFAULT_PARAM_PASSWORD, "123456");
            user.setPassword(initPassword);
            this.submit(user);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean registerGuest(User user, Long oauthId) {
        UserOauth userOauth = DB.Pojo.selectById(UserOauth.class, oauthId);
        if (userOauth == null || userOauth.getId() == null) {
            throw new ValidateException("第三方登陆信息错误!");
        }
        user.setRealName(user.getName());
        user.setAvatar(userOauth.getAvatar());
        user.setRoleId(Str.MINUS_ONE);
        user.setDeptId(Str.MINUS_ONE);
        user.setPostId(Str.MINUS_ONE);
        boolean userTemp = this.submit(user);
        userOauth.setUserId(user.getId());
        DB.Pojo.updateById(userOauth);
        return userTemp;
    }

    @Override
    public boolean updatePlatform(Long userId, Integer userType, String userExt) {
        UserEnum userEnum = UserEnum.valOf(userType);
        if (userEnum == UserEnum.APP) {
            UserWeb userWeb = new UserWeb();
            UserWeb query = userWeb.selectOne(w -> w.eq(UserWeb::getUserId, userId));
            if (StringUtils.isNotEmpty(query)) {
                userWeb.setId(query.getId());
            }
            userWeb.setUserId(userId);
            userWeb.setUserExt(userExt);
            userWeb.insertOrUpdate();
        } else if (userEnum == UserEnum.APP) {
            UserApp userApp = new UserApp();
            UserApp query = userApp.selectOne(w -> w.eq(UserApp::getUserId, userId));
            if (StringUtils.isNotEmpty(query)) {
                userApp.setId(query.getId());
            }
            userApp.setUserId(userId);
            userApp.setUserExt(userExt);
            userApp.insertOrUpdate();
        } else {
            UserOther userOther = new UserOther();
            UserOther query = userOther.selectOne(w -> w.eq(UserOther::getUserId, userId));
            if (StringUtils.isNotEmpty(query)) {
                userOther.setId(query.getId());
            }
            userOther.setUserId(userId);
            userOther.setUserExt(userExt);
            userOther.insertOrUpdate();
        }
        return true;
    }

    @Override
    public UserVO platformDetail(User user) {
        User detail = DB.Pojo.selectW(User.class).eq(User::getId, user.getId()).queryBean();
        UserVO userVO = UserWrapper.build().entityVO(detail);
        UserEnum userEnum = UserEnum.valOf(userVO.getUserType());
        if (userEnum == UserEnum.WEB) {
            UserWeb query = new UserWeb().selectOne(w -> w.eq(UserWeb::getUserId, user.getId()));
            if (StringUtils.isNotEmpty(query)) {
                userVO.setUserExt(query.getUserExt());
            }
        } else if (userEnum == UserEnum.APP) {
            UserApp query = new UserApp().selectOne(w -> w.eq(UserApp::getUserId, user.getId()));
            if (StringUtils.isNotEmpty(query)) {
                userVO.setUserExt(query.getUserExt());
            }
        } else {
            UserOther query = new UserOther().selectOne(w -> w.eq(UserOther::getUserId, user.getId()));
            if (StringUtils.isNotEmpty(query)) {
                userVO.setUserExt(query.getUserExt());
            }
        }
        return userVO;
    }

    @Override
    public User getById(Long userId) {
        return DB.Pojo.selectW(User.class).eq("id", userId).queryBean();
    }

}
