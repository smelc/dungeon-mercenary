package com.hgames.core.lighting;

import com.hgames.lib.collection.array.ArrayBuilder;

/**
 * @author smelC
 */
public class FOVCellsArrayBuilder implements ArrayBuilder<FOVCell> {

	static final ArrayBuilder<FOVCell> INSTANCE = new FOVCellsArrayBuilder();

	@Override
	public FOVCell[] build(int length) {
		return new FOVCell[length];
	}

	@Override
	public FOVCell[][] build(int width, int height, boolean shallow) {
		return shallow ? new FOVCell[width][] : new FOVCell[width][height];
	}

}
