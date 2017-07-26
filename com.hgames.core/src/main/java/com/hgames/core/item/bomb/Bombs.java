package com.hgames.core.item.bomb;

import java.util.EnumMap;

import com.hgames.core.item.bomb.Bomb.BombKind;

/**
 * Constant unplanted bombs, with quantity 1; to save kittens.
 * 
 * @author smelC
 */
public class Bombs {

	private static final EnumMap<BombKind, Bomb> BOMBS = new EnumMap<BombKind, Bomb>(BombKind.class);

	static {
		for (BombKind k : BombKind.values())
			BOMBS.put(k, new Bomb.Impl(k, null));
	}

	public static Bomb getReadOnly(BombKind k) {
		return BOMBS.get(k);
	}

}
