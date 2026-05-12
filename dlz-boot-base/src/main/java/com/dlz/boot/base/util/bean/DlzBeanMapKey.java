package com.dlz.boot.base.util.bean;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

/**
 * bean map key，提高性能
 *
 * @author dk
 */
@EqualsAndHashCode
@AllArgsConstructor
public class DlzBeanMapKey {
	private final Class type;
	private final int require;
}
