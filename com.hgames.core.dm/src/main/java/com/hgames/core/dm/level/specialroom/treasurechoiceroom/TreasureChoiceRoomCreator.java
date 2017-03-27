package com.hgames.core.dm.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;
import com.hgames.rhogue.zone.NineOrTenCellsZone;
import com.hgames.rhogue.zone.Zones;

import squidpony.SquidTags;
import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class TreasureChoiceRoomCreator extends AbstractSpecialRoomCreator {

	@Override
	public int minRoomSize() {
		return 9;
	}

	@Override
	public int maxRoomSize() {
		return 24;
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.TREASURE_CHOICE_ROOM;
	}

	@Override
	protected int getOccurencesBound() {
		return Level.MAX_DEPTH / 2;
	}

	@Override
	protected boolean redCarpetifyZone() {
		return false;
	}

	@Override
	protected SpecialRoomCreatorResult create(SpecialRoomCreatorInput input, Zone candidate) {
		final List<NineOrTenCellsZone> centers = findCenters(input, candidate);
		if (centers == null) {
			if (Global.DEBUG)
				Global.infoLog(SquidTags.GENERATION, "Could not place a " + getSpecialRoomKind()
						+ " zone with " + getHowManyItems(candidate) + " item(s)");
			return null;
		}
		final SpecialRoomCreatorResult result = new SpecialRoomCreatorResult(candidate, null);
		result.addRedCarpetZones(centers);
		return result;
	}

	private /* @Nullable */ List<NineOrTenCellsZone> findCenters(SpecialRoomCreatorInput input,
			Zone candidate) {
		int howManyItems = getHowManyItems(candidate);
		while (2 <= howManyItems) {
			final List<NineOrTenCellsZone> result0 = findCenters0(input, candidate, howManyItems);
			if (result0 == null) {
				howManyItems--;
				continue;
			}
			/* Success */
			final int sz = result0.size();
			final List<NineOrTenCellsZone> result = new ArrayList<NineOrTenCellsZone>(result0.size());
			for (int i = 0; i < sz; i++) {
				final NineOrTenCellsZone ith = result0.get(i);
				assert ith.includesCenter();
				result.add(ith.removeCenter());
			}
			return result;
		}
		return null;
	}

	private /* @Nullable */ List<NineOrTenCellsZone> findCenters0(SpecialRoomCreatorInput input,
			Zone candidate, int howManyItems) {
		final List<Coord> all = candidate.getAll();
		final RNG stable = input.getStableRNG();
		final List<NineOrTenCellsZone> subs = new ArrayList<NineOrTenCellsZone>(howManyItems);
		int frustration = 0;
		while (frustration < 16) {
			assert subs.isEmpty();
			for (Coord inZone : stable.getRandomStartIterable(all)) {
				final NineOrTenCellsZone sub = new NineOrTenCellsZone(inZone, true);
				System.out.println("Trying zone at " + inZone);
				if (Zones.anyIntersectsWith(subs, sub)) {
					/* Sub zones overlap */
					continue;
				}
				if (!candidate.contains(sub)) {
					/* Sub zone isn't entirely included in 'candidate' */
					continue;
				}
				subs.add(sub);
				if (howManyItems <= subs.size())
					/* Success */
					return subs;
			}

			frustration++;
			subs.clear();
		}

		/* Failure */
		return null;
	}

	private int getHowManyItems(Zone candidate) {
		final int sz = candidate.size();
		if (sz < 10)
			return 2;
		else if (sz < 20)
			return 3;
		else
			return 4;
	}
}
