package com.hgames.core.level.specialroom.packedmonsters;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <I>
 * @param <T>
 */
class PackedMonstersRoomDoorStepHandler<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	private final boolean dogsOrSkeletons;
	/** Where the door unlocking the room is */
	private final Coord door;
	private boolean shouldBeRemoved = false;

	private static final long serialVersionUID = 2673773619729029977L;

	PackedMonstersRoomDoorStepHandler(boolean dogsOrSkeletons, Coord door) {
		this.dogsOrSkeletons = dogsOrSkeletons;
		this.door = door;
	}

	@Override
	public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (placementOrMove || !ae.isPlayer() || !door.equals(cdest)) return;
		if (shouldBeRemoved) { assert false; return; }
		final IMessageService ms = game.getMessageService();
		final IMessages msgs = game.getMessages();
		ms.write(dogsOrSkeletons ? msgs.youHearDogsBarking() : msgs.bundle_get("you_hear_bones_sounds"));
	}

	@Override
	public void unlocked(Game<I, T> game, IAnimate element, Coord coord, IDoor __) {
		if (door.equals(coord))
			shouldBeRemoved = true;
	}

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

}
