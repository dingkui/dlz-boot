package com.dlz.boot.app.sys.ga.dto;

import com.dlz.comm.json.JSONMap;
import lombok.Getter;
import lombok.Setter;


/**
 * 全生命周期项目Controller
 *
 * @author mrp
 * @date 2021-10-26
 */
@Getter
@Setter
public class HttpDto {
	byte[] body;//body
	JSONMap headers;//header
	int status=200;
}
