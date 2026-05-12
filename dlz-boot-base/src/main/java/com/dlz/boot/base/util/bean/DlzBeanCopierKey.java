package com.dlz.boot.base.util.bean;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * copy key
 *
 * @author dk
 */
@Getter
@EqualsAndHashCode
@AllArgsConstructor
public class DlzBeanCopierKey {
	private final Class<?> source;
	private final Class<?> target;
	private final boolean useConverter;
	private final boolean nonNull;
}
