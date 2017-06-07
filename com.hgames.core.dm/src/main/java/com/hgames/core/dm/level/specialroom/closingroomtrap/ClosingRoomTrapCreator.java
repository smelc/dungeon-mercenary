package com.hgames.core.dm.level.specialroom.closingroomtrap;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.PotionImpl;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.level.BarrelKind;
import com.hgames.core.dm.level.IEventHandler;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.core.dm.level.specialroom.SpecialRoomZoneRequest;
import com.hgames.core.dm.level.specialroom.treasurechoiceroom.TreasureChoiceRoomCreator;
import com.hgames.core.dm.pool.HPool;
import com.hgames.lib.collection.Collections;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.zone.Zones;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 * 
 * @see TreasureChoiceRoomCreator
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
	public SpecialRoomZoneRequest getSpecialZoneKind() {
		return SpecialRoomZoneRequest.CLASSICAL;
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
		final List<? extends Item> escapeItems = getEscapeItem(input, candidate, encirclingDoors);
		final boolean placed = placement.placeItems(input.getPool(), candidate, escapeItems, false);
		if (!placed)
			/* Could not place escape items */
			return null;
		final IEventHandler stepEffect = new ClosingRoomTrapStepEffect(candidate);
		return new SpecialRoomCreatorResult(candidate, true, stepEffect);
	}

	private List<? extends Item> getEscapeItem(SpecialRoomCreatorInput input, Zone candidate,
			Set<Coord> encirclingDoors) {
		final List<? extends Item> result = getEscapeItem0(input, candidate, encirclingDoors);
		return result == null ? getUnconditionalEscapeItem() : result;
	}

	private /* @Nullable */ List<? extends Item> getEscapeItem0(SpecialRoomCreatorInput input, Zone candidate,
			Set<Coord> encirclingDoors) {
		final RNG stable = input.getStableRNG();
		final int nbDoors = encirclingDoors.size();
		final int roll = stable.nextInt(4);
		if (roll == 0 && nbDoors <= 2
				&& !Collections.containsAny(input.getPathBetweenStairs(), encirclingDoors)) {
			/* Enough bombs to blow up all doors */
			final List<Item> result = new ArrayList<Item>(nbDoors);
			for (int i = 0; i < nbDoors; i++)
				result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));
			return result;
		} else if (roll == 1) {
			/*
			 * A dynamite barrel to explode the door and a spell to make the
			 * barrel explode
			 */
			final Level<?> level = input.getLevel();
			final LightLevelPlacement placement = input.getPlacement();
			final Spell spell = SpellImpl.newSpellForItemPlacement(
					stable.nextBoolean() ? SpellKind.FIREBOLT : SpellKind.LIGHTNING);
			final Set<Coord> mandatoryPath = input.getPathBetweenStairs();
			final int zsz = candidate.size();
			final HPool pool = input.getPool();
			final HashSet<Coord> buffer = pool.obtainSC();
			boolean success = false;
			for (Direction out : Direction.OUTWARDS) {
				final Set<Coord> corners = Zones.getCorner(candidate, out, buffer);
				if (!corners.isEmpty()) {
					final int nbBarrels = Math.max(3, 1 + Math.min(zsz / 4, stable.nextInt(3)));
					final Coord center = corners.iterator().next();
					if (adjacentToDoor(level, center))
						continue;
					final int placeds = placement.placeBarrels(mandatoryPath, center, BarrelKind.DYNAMITE,
							nbBarrels, false);
					if (1 <= placeds) {
						success = true;
						break;
					}
				}
			}
			pool.freeSC(buffer);
			if (success)
				return Lists.newSingletonArrayList(spell);
			else
				return null;
		} else if (roll == 2) {
			/* A chasm and a potion of health */
			final Level<?> level = input.getLevel();
			final LightLevelPlacement placement = input.getPlacement();
			for (Coord c : stable.getRandomStartIterable(candidate.getAll())) {
				if (!adjacentToDoor(level, c) && placement.placeChasm(c, false))
					return Lists.newSingletonArrayList(new PotionImpl(PotionKind.HEALTH));
			}
			return null;
		} else {
			/* A spell of teleportation */
			if (roll < 0 || 3 < roll) {
				Global.errLog(SquidTags.GENERATION,
						"Expected a roll in between 0 (inclusive) and 3 (inclusive). Received: " + roll);
				assert false;
			}
			return getUnconditionalEscapeItem();
		}
	}

	private List<Item> getUnconditionalEscapeItem() {
		return Lists
				.<Item> newSingletonArrayList(SpellImpl.newSpellForItemPlacement(SpellKind.TELEPORTATION));
	}

	private static boolean adjacentToDoor(Level<?> level, Coord inCorner) {
		for (Direction dir : Direction.values()) {
			final IMapCell mc = level.getMapCellAt(inCorner.x + dir.deltaX, inCorner.y + dir.deltaY);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				if (floor.hasAttribute(FloorAttribute.DOOR))
					return true;
				continue;
			}
		}
		return false;
	}

}
