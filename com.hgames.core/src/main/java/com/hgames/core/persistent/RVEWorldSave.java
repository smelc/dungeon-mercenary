package com.hgames.core.persistent;

import java.io.Serializable;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.item.Item;
import com.hgames.core.rogueversusevil.RVEItemGenerator;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class RVEWorldSave implements Serializable {

	/** Dungeons that have been beaten */
	private /* @Nullable */ Set<RVEDungeonKind> vanquisheds;

	/** Rewards, saved after being generated; to avoid closing the game during the rewards
	 * screen and reopening it to get different items.
	 */
	private /* @Nullable */ EnumMap<RVEDungeonKind, List<List<Item>>> rewards;

	private static final long serialVersionUID = 1603096299893475788L;

	public RVEWorldSave() {
		/* Nothing done */
	}

	public void addVanquished(RVEDungeonKind kind) {
		if (vanquisheds == null)
			vanquisheds = EnumSet.noneOf(RVEDungeonKind.class);
		vanquisheds.add(kind);
	}

	public List<List<Item>> getRewards(IRNG stable, RVEItemGenerator generator, RVEDungeonKind dungeon, int nbLists) {
		if (rewards == null)
			rewards = new EnumMap<RVEDungeonKind, List<List<Item>>>(RVEDungeonKind.class);
		if (rewards.containsKey(dungeon))
			/* There already */
			return rewards.get(dungeon);
		final List<List<Item>> result = generator.getItemsForRewardsScreen(stable, dungeon, nbLists);
		Global.infoLog(Tags.GAME, "Generated rewards for dungeon " + dungeon);
		rewards.put(dungeon, result);
		return result;
	}

	public boolean isVanquished(RVEDungeonKind kind) {
		return vanquisheds != null && vanquisheds.contains(kind);
	}

	@Override
	public String toString() {
		return "vanquisheds: " + vanquisheds;
	}

}
