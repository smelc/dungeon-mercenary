package com.hgames.gdx.closed.pool;

import java.util.Collection;

import com.badlogic.gdx.utils.Pool;

/**
 * @author smelC
 * @param <T>
 */
public abstract class CollectionPool<T extends Collection<?>> extends Pool<T> {
	@Override
	public void free(T object) {
		object.clear();
		super.free(object);
	}
}