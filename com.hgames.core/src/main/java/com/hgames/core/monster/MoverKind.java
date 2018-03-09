package com.hgames.core.monster;

import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum MoverKind {
	/** Monsters that fly */
	FLYER,
	/** Monsters that walk on land and can swim */
	WALKER,
	/** Monsters that live in water */
	WATERBORN;

	/**
	 * @param initial
	 *            Whether this is for initial placement. If yes this definition is
	 *            stricter.
	 * @param checkSafety
	 *            Whether to return {@code false} if {@code this} can be
	 *            {@code terrain} but it's unsafe.
	 * @return Whether {@code this} can be on {@code terrain}.
	 */
	public boolean canBeOn(FloorTerrain.Kind terrain, boolean initial, boolean checkSafety) {
		switch (terrain) {
		case LAVA:
			switch (this) {
			case FLYER:
				return true;
			case WALKER:
			case WATERBORN:
				return !checkSafety;
			}
			throw Exceptions.newUnmatchedISE(this);
		case DEEP_WATER:
			switch (this) {
			case FLYER:
			case WATERBORN:
				return true;
			case WALKER:
				if (initial)
					return false;
				return !checkSafety;
			}
			throw Exceptions.newUnmatchedISE(this);
		case BENCH:
		case CHASM_NEIGHBOR:
		case GRASS:
		case GRAVAS:
		case HIGH_GRASS:
		case MUD:
		case SHALLOW_WATER:
		case TOMB:
			switch (this) {
			case FLYER:
			case WALKER:
				return true;
			case WATERBORN:
				return !initial;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
		throw Exceptions.newUnmatchedISE(terrain);
	}
}
