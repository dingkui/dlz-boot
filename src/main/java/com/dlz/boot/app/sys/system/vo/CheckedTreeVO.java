package com.dlz.boot.app.sys.system.vo;

import lombok.Data;

import java.util.List;

/**
 * CheckedTreeVO
 *
 * @author dk
 */
@Data
public class CheckedTreeVO {

	private List<String> menu;

	private List<String> dataScope;

	private List<String> apiScope;

}
