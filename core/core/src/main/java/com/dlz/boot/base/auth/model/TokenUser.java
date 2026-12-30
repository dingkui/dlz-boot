package com.dlz.boot.base.auth.model;

import com.dlz.boot.base.api.Kv;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户实体
 *
 * @author dk
 */
@Data
public class TokenUser implements Serializable {
	private static final long serialVersionUID = 1L;
	private Long userId;//用户id
	private String userType;//用户类型

	private String account;//登录名
	private String name;//姓名 昵称

	private String postId;//部门ID（多个逗号分隔）
	private String deptId;//部门ID（多个逗号分隔）
	private String roleId;//角色ID（多个逗号分隔）

	private List<String> roles;//角色（英文名）
	private List<String> permission;//服务端会话权限码
	private Kv infos= Kv.create();//其他信息
}
