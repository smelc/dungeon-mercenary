package com.hgames.core.dm.level.specialroom.closingroomtrap;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.level.IEventHandler;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.lib.collection.Collections;
import com.hgames.lib.collection.list.Lists;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class ClosingRoomTrapCreator extends AbstractSpecialRoomCreator {

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return 20;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.CLOSING_ROOM_TRAP;
	}

	@Override
	protected int getOccurencesBound() {
		return 1;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return true;
	}

	@Override
	protected SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		if (!input.isWallDoorEncircled(candidate))
			return null;
		final LightLevelPlacement placement = input.getPlacement();
		final Set<Coord> encirclingDoors = input.getEncirclingDoors(candidate);
		final List<Item> escapeItems = getEscapeItem(input, encirclingDoors);
		final boolean placed = placement.placeItems(input.getPool(), candidate, escapeItems, false);
		if (!placed)
			/* Could not place escape items */
			return null;
		final IEventHandler stepEffect = new ClosingRoomTrapStepEffect(candidate);
		return new SpecialRoomCreatorResult(candidate, stepEffect);
	}

	private List<Item> getEscapeItem(SpecialRoomCreatorInput input, Set<Coord> encirclingDoors) {
		final RNG stable = input.getStableRNG();
		final int nbDoors = encirclingDoors.size();
		if (nbDoors <= 2 && stable.nextBoolean()
				&& !Collections.containsAny(input.getPathBetweenStairs(), encirclingDoors)) {
			final List<Item> result = new ArrayList<Item>(nbDoors);
			for (int i = 0; i < nbDoors; i++)
				result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));
			return result;
		} else
			return Lists.<Item> newSingletonArrayList(
					SpellImpl.newSpellForItemPlacement(SpellKind.TELEPORTATION));
	}

}
