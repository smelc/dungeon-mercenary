package com.hgames.core.dm.mutprimitive;

/**
 * @author smelC
 */
public class MutableBoolean {

	public boolean b;

	public MutableBoolean() {
		this(false);
	}

	public MutableBoolean(boolean val) {
		this.b = val;
	}

	public static MutableBoolean create(boolean val) {
		return new MutableBoolean(val);
	}

	@Override
	public String toString() {
		return String.valueOf(b);
	}

}
