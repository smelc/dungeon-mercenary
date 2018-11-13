package com.hgames.core.player;

import java.io.Serializable;

import com.hgames.core.Global;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.monster.MKind;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

/**
 * The state of a player, that lives throughout the whole game. It is included
 * in saves.
 * 
 * @author smelC
 */
public final class PlayerState implements Serializable {

	/** The class chosen at creation time */
	private final com.hgames.core.player.Class clazz;
	/** The stuff that killed the corresponding player, if dead */
	private /* @Nullable */ IAttacker killer;
	private /* @NUllable */ EnumMultiset<MKind> killList;

	private static final long serialVersionUID = 7133678431823324797L;

	public PlayerState(com.hgames.core.player.Class clazz) {
		this.clazz = clazz;
	}

	public void addToKillList(MKind mk) {
		if (killList == null)
			killList = EnumMultiset.noneOf(MKind.class);
		killList.add(mk);
	}

	public void clearKillList() {
		if (killList != null)
			killList.clear();
	}

	/** @return The thing that killed this player, if dead */
	public /* @Nullable */ IAttacker getKiller() {
		return killer;
	}

	public /* @Nullable */ EnumMultiset<MKind> getKillList() {
		return killList;
	}

	/** @return The player's class. */
	public com.hgames.core.player.Class getPlayerClass() {
		return clazz;
	}

	public boolean hasEmptyKillList() {
		return killList == null || killList.isEmpty();
	}

	public void setKiller(IAttacker killer) {
		if (this.killer != null)
			Global.errLog(Tags.GAME, "Erasing killer of player: " + this.killer);
		this.killer = killer;
	}

}
