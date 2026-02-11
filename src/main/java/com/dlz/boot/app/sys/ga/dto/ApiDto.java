package com.dlz.boot.app.sys.ga.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;


/**
 * 全生命周期项目Controller
 *
 * @author mrp
 * @date 2021-10-26
 */
@Getter
@Setter
public class ApiDto{
	String i;//url
	String m;//method
	Object b;//body
	Map<String,String> h;//header
	Map<String,Object> p;//param
}
