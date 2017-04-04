package com.hgames.core.dm.dungeonmercenary;

import java.io.Serializable;
import java.util.EnumMap;

/**
 * @author smelC
 */
final class EnumFloatMap<T extends Enum<T>> implements Serializable {

	private final EnumMap<T, Float> map;

	private static final long serialVersionUID = -1929501409047628485L;

	EnumFloatMap(Class<T> clazz) {
		this.map = new EnumMap<T, Float>(clazz);
	}

	/**
	 * @param clazz
	 * @return A fresh empty instance.
	 */
	public static <T extends Enum<T>> EnumFloatMap<T> noneOf(Class<T> clazz) {
		return new EnumFloatMap<T>(clazz);
	}

	float get(T t) {
		final Float f = map.get(t);
		return f == null ? 0f : f;
	}

	void add(T t, float f) {
		final Float inThere = map.get(t);
		map.put(t, inThere == null ? f : inThere + f);
	}

}
