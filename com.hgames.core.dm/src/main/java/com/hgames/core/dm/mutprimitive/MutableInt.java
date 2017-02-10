package com.hgames.core.dm.mutprimitive;

/**
 * @author smelC
 */
public class MutableInt {

	public int i;

	public MutableInt() {

	}

	public MutableInt(int j) {
		this.i = j;
	}

	public static MutableInt create(int j) {
		return new MutableInt(j);
	}

	@Override
	public String toString() {
		return String.valueOf(i);
	}

}
