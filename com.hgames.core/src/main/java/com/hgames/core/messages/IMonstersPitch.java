package com.hgames.core.messages;

import com.hgames.core.monster.MKind;

/**
 * Flavorfull descriptions of monsters.
 * 
 * @author smelC
 */
public interface IMonstersPitch {

	/**
	 * @param mkind
	 * @return The flavorfull short description of {@code mkind} or null if
	 *         unavailable.
	 */
	public /* @Nullable */ String getPitch(MKind mkind);

}
