package com.hgames.core;

import com.hgames.rhogue.Tags;

/**
 * @author smelC
 * @param <T>
 */
public class Future<T> {

	private volatile boolean set;
	private volatile T value;

	private Future() {
		this.set = false;
		this.value = null;
	}

	private Future(T val) {
		this.set = true;
		this.value = val;
	}

	public static <T> Future<T> unitialized() {
		return new Future<T>();
	}

	public static <T> Future<T> of(T val) {
		return new Future<T>(val);
	}

	public void set(T val) {
		if (set && val != value)
			/*
			 * Don't make that an error, I use it (races in between global and
			 * local high scores).
			 */
			Global.log(Tags.NET, "A Future's value shouldn't be set twice (or is that a benign race?)",
					false);
		set = true;
		value = val;
	}

	public boolean isSet() {
		return set;
	}

	public T get() {
		if (!set)
			Global.log(Tags.NET, "Retrieving a Future's value before it has been set", true);
		return value;
	}

}
