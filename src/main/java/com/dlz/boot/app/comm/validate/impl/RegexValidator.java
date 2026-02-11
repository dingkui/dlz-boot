package com.dlz.boot.app.comm.validate.impl;

import com.dlz.boot.app.comm.validate.IValidator;

import java.util.regex.Pattern;

/**
 * 正则表达式校验
 *
 * @author dk
 * @date 2022/4/20
 */
public class RegexValidator implements IValidator<String> {
	private final Pattern pattern;
	private final String msg="格式有误";
	public RegexValidator(String regex){
		this.pattern = Pattern.compile(regex);
	}
	public RegexValidator(){
		this.pattern=null;
	}
	@Override
	public boolean isValid(String value, Object... paras) {
		if(this.pattern!=null){
			return pattern.matcher(value).matches();
		}
		return Pattern.matches((String)paras[0],value);
	}

	@Override
	public String getMessage(Object... paras) {
		return String.format(msg);
	}
}
