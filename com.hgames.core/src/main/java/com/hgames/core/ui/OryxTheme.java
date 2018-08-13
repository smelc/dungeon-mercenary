package com.hgames.core.ui;

import com.hgames.lib.Exceptions;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public enum OryxTheme {
	SIXTEEN_BITS_FANTASY, TINY_DUNGEON;

	/** @return The number of tainting flavors in walls */
	public short getNbFloorsTaintings() {
		switch (this) {
		case SIXTEEN_BITS_FANTASY:
			return 0;
		case TINY_DUNGEON:
			return 5;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/** @return The number of tainting flavors in walls */
	public short getNbWallTaintings() {
		switch (this) {
		case SIXTEEN_BITS_FANTASY:
			return 1;
		case TINY_DUNGEON:
			return 3;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/** @return The path to the {@code tiles_mapping.json} file to use */
	public String getTilesMappingFile() {
		switch (this) {
		case SIXTEEN_BITS_FANTASY:
			return "oryx_16_bit_fantasy_tiles_mapping.json";
		case TINY_DUNGEON:
			return "tiny_dungeon_tiles_mapping.json";
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public short getFloorTainting(IRNG detail, int proba) {
		if (proba == 0)
			return 0;
		final short nbTainting = getNbFloorsTaintings();
		if (nbTainting == 0 || 0 < detail.nextInt(proba))
			return 0;
		else
			return (short) detail.nextInt(nbTainting);
	}
}
