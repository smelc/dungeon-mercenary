package com.hgames.core.dm.level.specialroom.closingroomtrap;

import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.level.IStepEffect;
import com.hgames.core.dm.level.LightLevelPlacement;
import com.hgames.core.dm.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.dm.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.dm.level.specialroom.SpecialRoomKind;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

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
		final LightLevelPlacement placement = input.getPlacement();
		final Item escape = getEscapeItem(input);
		final Coord placedAt = placement.placeItem(candidate, escape, false);
		if (placedAt == null)
			/* Could not place escape spell */
			return null;
		final IStepEffect stepEffect = new ClosingRoomTrapStepEffect(candidate);
		return new SpecialRoomCreatorResult(candidate, stepEffect);
	}

	private Item getEscapeItem(SpecialRoomCreatorInput input) {
		// final RNG stable = input.getStableRNG();
		// if (stable.nextBoolean())
		return SpellImpl.newSpellForItemPlacement(SpellKind.TELEPORTATION);
		// else
		// /*
		// * Returning one bomb even if multiple doors are closed is safe,
		// * because we take care that the room's external border isn't on the
		// * mandatory path. -> tartelette because we have to extract doors
		// again.
		// */
		// return Bomb.Impl.unplantedBomb(BombKind.DYNAMITE);
	}

}
