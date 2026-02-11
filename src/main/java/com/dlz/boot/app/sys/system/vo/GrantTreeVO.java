package com.dlz.boot.app.sys.system.vo;

import com.dlz.comm.util.tree.TreeComm;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * GrantTreeVO
 *
 * @author dk
 */
@Data
public class GrantTreeVO implements Serializable {
	private static final long serialVersionUID = 1L;

	private List<TreeComm> menu;

	private List<TreeComm> dataScope;

	private List<TreeComm> apiScope;

}
