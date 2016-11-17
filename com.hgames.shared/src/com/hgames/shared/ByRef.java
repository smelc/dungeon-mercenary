package com.hgames.shared;

/**
 * @author smelC
 * @param <T>
 */
/* Please do not make me Serializable, I REALLY shouldn't be */
public class ByRef<T> {

	private T ref;

	public ByRef(T t) {
		this.ref = t;
	}

	public static <T> ByRef<T> make(T t) {
		return new ByRef<T>(t);
	}

	public void set(T t) {
		this.ref = t;
	}

	public T get() {
		return this.ref;
	}

	@Override
	public String toString() {
		return ref == null ? "null" : ref.toString();
	}
}
