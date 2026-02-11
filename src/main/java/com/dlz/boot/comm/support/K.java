package com.dlz.boot.comm.support;

import java.util.Collection;
import java.util.HashSet;

/**
 * 链式Set
 *
 * @author dk
 */
public class K<T> extends HashSet<T>{

	/**
	 * 创建Kv
	 *
	 * @return Kv
	 */
	public static <T> K<T> create() {
		return new K();
	}


	/**
	 * 添加值
	 * @return 本身
	 */
	public K set(T attr) {
		this.add(attr);
		return this;
	}

	/**
	 * 设置全部
	 * @return 本身
	 */
	public K setAll(Collection<T> info) {
		if (info != null) {
			this.addAll(info);
		}
		return this;
	}
}
