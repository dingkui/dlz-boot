package com.dlz.boot.app.sys.auth.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型枚举
 *
 * @author dk
 */
@Getter
@AllArgsConstructor
public enum UserEnum {

    /**
     * web
     */
    MA("ma", 0),

    /**
     * web
     */
    WEB("web", 1),

    /**
     * app
     */
    APP("app", 2),

    /**
     * other
     */
    OTHER("other", 3),
    ;

    final String name;
    final int category;

	public static UserEnum valOf(String userType){
        if (userType == null) {
            return MA;
        }
        if (userType.equals(MA.name)) {
            return MA;
        } else if (userType.equals(WEB.name)) {
			return WEB;
		} else if (userType.equals(APP.name)) {
			return APP;
		}
		return OTHER;
	}

    public static UserEnum valOf(Integer userType) {
        if (userType == null) {
            return MA;
        }
        if (userType.equals(MA.category)) {
            return MA;
        } else if (userType.equals(WEB.category)) {
            return WEB;
        } else if (userType.equals(APP.category)) {
            return APP;
        }
        return OTHER;
    }
}
