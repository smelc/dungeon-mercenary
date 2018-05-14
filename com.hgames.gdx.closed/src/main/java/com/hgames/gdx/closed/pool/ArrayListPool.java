package com.hgames.gdx.closed.pool;

import java.util.ArrayList;

import com.hgames.core.Global;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 * @param <T>
 */
public class ArrayListPool<T> extends CollectionPool<ArrayList<T>> {

	private final /* @Nullable */ Class<?> clazz;

	public ArrayListPool(/* @Nullable */ Class<?> clazz) {
		this.clazz = clazz;
	}

	@Override
	protected ArrayList<T> newObject() {
		if (Global.DEBUG)
			Global.infoLog(Tags.MEMORY,
					"Allocating an ArrayList<" + (clazz == null ? "unknown" : clazz.getSimpleName()) + ">");
		return new ArrayList<T>();
	}

}