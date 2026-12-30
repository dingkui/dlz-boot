package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.auth.enums.UserEnum;
import com.dlz.boot.app.sys.auth.utils.PasswordUtil;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.*;
import com.dlz.boot.app.sys.system.excel.UserExcel;
import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.app.sys.system.vo.UserVO;
import com.dlz.boot.app.sys.system.wrapper.UserWrapper;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.kit.consts.Str;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.DateUtil;
import com.dlz.kit.util.StringUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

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
            user.setPassword(PasswordUtil.hash(user.getPassword()));
            user.setPwdUpdateTime(DateUtil.now());
        }
        long userCount = DB.pojo.selectWrapper(User.class).eq(User::getAccount, user.getAccount()).count();
        if (userCount > 0 && StringUtils.isEmpty(user.getId())) {
            throw new ValidateException(StringUtils.formatMsg("当前用户 [{}] 已存在!", user.getAccount()));
        }
        DB.pojo.insert(user);
        SysCacheEnums.USER.clear();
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
            user.setPassword(PasswordUtil.hash(password));
            user.setPwdUpdateTime(DateUtil.now());
        } else {
            user.setPassword(null);
            user.setPwdUpdateTime(null);
        }
        boolean changed = DB.pojo.updateById(user) > 0;
        SysCacheEnums.USER.clear();
        return changed;
    }

    private boolean submitUserDept(User user) {
        if (user.getDeptId() == null) {
            return true;
        }
        DB.pojo.deleteWrapper(UserDept.class).eq(UserDept::getUserId, user.getId()).execute();
        if (StringUtils.isBlank(user.getDeptId())) {
            return true;
        }
        List<UserDept> departments = Arrays.stream(user.getDeptId().split(","))
                .map(String::trim).filter(value -> !value.isEmpty()).map(Long::valueOf).distinct()
                .map(id -> {
                    UserDept relation = new UserDept();
                    relation.setUserId(user.getId());
                    relation.setDeptId(id);
                    return relation;
                }).toList();
        if (!departments.isEmpty()) {
            DB.batch.insert(departments);
        }
        return true;
    }

    @Override
    public Page<UserVO> selectUserSearch(UserVO user, Query query) {
        final PojoQuery<User> queryWrapper = DB.pojo.selectWrapper(User.class).page(query.toPage());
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
        return DB.pojo.updateWrapper(User.class)
                .set(User::getRoleId, roleIds)
                .in(User::getId, userIds).execute() > 0;
    }

    @Override
    public String resetPassword(String userIds) {
        String nPass = initialPassword();
        DB.pojo.updateWrapper(User.class)
                .set(User::getPassword, PasswordUtil.hash(nPass))
                .set(User::getPwdUpdateTime, new java.util.Date(0))
                .set(User::getUpdateTime, DateUtil.now())
                .in(User::getId, userIds).execute();
        SysCacheEnums.USER.clear();
        return nPass;
    }

    private static String initialPassword() {
        String configured = ParamCache.getStr(ParamCache.DEFAULT_PARAM_PASSWORD);
        if (StringUtils.isBlank(configured)) {
            return java.util.UUID.randomUUID().toString();
        }
        int length = Math.min(10, ParamCache.getInt(ParamCache.DEFAULT_PARAM_PASSWORD_RANDOM, 0));
        if (length <= 0) {
            return configured;
        }
        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder password = new StringBuilder(configured);
        for (int i = 0; i < length; i++) {
            password.append(random.nextInt(10));
        }
        return password.toString();
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword, String newPassword1) {
        User user = getById(userId);
        if (StringUtils.isBlank(newPassword) || !newPassword.equals(newPassword1)) {
            throw new ValidateException("请输入正确的确认密码!");
        }
        if (user == null || !PasswordUtil.verify(user.getPassword(), oldPassword)) {
            throw new ValidateException("原密码不正确!");
        }

        boolean changed = DB.pojo.updateWrapper(User.class)
                .set(User::getPassword, PasswordUtil.hash(newPassword))
                .set(User::getPwdUpdateTime, DateUtil.now())
                .eq(User::getId, userId).eq(User::getPassword, user.getPassword()).execute() > 0;
        SysCacheEnums.USER.clear();
        return changed;
    }

    @Override
    public boolean removeUser(String userIds) {
        if (Func.contains(Func.toLongArray(userIds), AuthUtil.getUserId())) {
            throw new ValidateException("不能删除本账号!");
        }
        boolean removed = DB.pojo.updateWrapper(User.class).set(User::getDeleted, 1)
                .in(User::getId, Func.toLongList(userIds)).execute() > 0;
        if (removed) {
            SysCacheEnums.USER.clear();
        }
        return removed;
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
            // 用户保存后统一维护部门关系，避免使用未生成的用户 ID 写入关联表。
            if (Boolean.TRUE.equals(isCovered)) {
                User current = SysCache.getUser(userExcel.getAccount());
                if (current != null) {
                    user.setId(current.getId());
                    updateUser(user);
                    return;
                }
            }
            user.setPassword(initialPassword());
            submit(user);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean registerGuest(User user, Long oauthId) {
        UserOauth userOauth = DB.pojo.selectById(UserOauth.class, oauthId);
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
        DB.pojo.updateById(userOauth);
        return userTemp;
    }

    @Override
    public boolean updatePlatform(Long userId, Integer userType, String userExt) {
        UserEnum userEnum = UserEnum.valOf(userType);
        if (userEnum == UserEnum.WEB) {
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
        User detail = DB.pojo.selectById(User.class, user.getId());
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
        return DB.pojo.selectById(User.class, userId);
    }

}
