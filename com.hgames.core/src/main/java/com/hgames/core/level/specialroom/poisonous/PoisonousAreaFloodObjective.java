package com.hgames.core.level.specialroom.poisonous;

import com.hgames.rhogue.generation.map.dungeon.flood.IFloodObjective;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class PoisonousAreaFloodObjective implements IFloodObjective {

	protected int requiredNbSize;
	protected int currentSize;

	@Override
	public void record(Coord c) {
		currentSize++;
	}

	public void reset(int requiredSize) {
		requiredNbSize = requiredSize;
		currentSize = 0;
	}

	@Override
	public boolean isMet() {
		return requiredNbSize <= currentSize;
	}

}
