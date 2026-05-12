package com.dlz.boot.base.util.builder;

import java.util.HashMap;
import java.util.Map;

/**
 * @author dk
 */
public class MapBuilder {

	public static <K, V> Builder<K, V> builder() {
		return new Builder<>();
	}

	public static final class Builder<K, V> {
		private Map<K, V> map;
		private boolean underConstruction;

		private Builder() {
			map = new HashMap();
			underConstruction = true;
		}

		public Builder<K, V> put(K k, V v) {
			if (!underConstruction) {
				throw new IllegalStateException("Underlying map has already been built");
			}
			map.put(k, v);
			return this;
		}

		public Map<K, V> build() {
			if (!underConstruction) {
				throw new IllegalStateException("Underlying map has already been built");
			}
			underConstruction = false;
			return map;
		}
	}

}
