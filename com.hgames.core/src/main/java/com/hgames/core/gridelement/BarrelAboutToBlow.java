package com.hgames.core.gridelement;

import com.hgames.core.Global;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.team.Team;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class BarrelAboutToBlow implements BombOrBarrel {

	protected final Coord position;
	protected final BombKind bombKind;

	private static final long serialVersionUID = 5897553897239962363L;

	public BarrelAboutToBlow(Coord position, BarrelKind barrelKind) {
		this.position = position;
		BombKind bk = barrelKind.toBombKind();
		if (bk == null) {
			/*
			 * If you would like to explode a vanilla barrel, check
			 * IAttackSolver.Skeleton::explodeOrRemoveBarrelAt.
			 */
			Global.log(Tags.GAME,
					"A vanilla barrel should not be enqueued for blowing up on its own instead it should be removed from the grid",
					true);
			/* Defaulting */
			bk = BombKind.DYNAMITE;
		}
		this.bombKind = bk;
	}

	@Override
	public boolean isActivated() {
		return true;
	}

	@Override
	public Coord getPlantPosition() {
		return position;
	}

	@Override
	public int getRemaining() {
		return 0;
	}

	@Override
	public void tick() {
		Global.log(Tags.GAME, "A barrel shouldn't be ticked", true);
	}

	@Override
	public BombKind getBombKind() {
		return bombKind;
	}

	@Override
	public /* @Nullable */ Team getTeam() {
		return null;
	}

	@Override
	public final AttackerKind getAttackerKind() {
		return AttackerKind.BARREL;
	}

	@Override
	public final int getX() {
		return getPlantPosition().x;
	}

	@Override
	public final int getY() {
		return getPlantPosition().y;
	}

	@Override
	public boolean setCoord(Coord c) {
		return false;
	}

	@Override
	public boolean setX(int x) {
		return false;
	}

	@Override
	public boolean setY(int y) {
		return false;
	}

	@Override
	public final Coord toCoord() {
		return getPlantPosition();
	}

	@Override
	public boolean ensureCoord(int ensuredX, int ensuredY) {
		/* Because #position cannot be set */
		return getX() == ensuredX && getY() == ensuredY;
	}

	@Override
	public boolean isBombOrIsBarrel() {
		return false;
	}

	@Override
	public String toString() {
		return bombKind + "(" + position.x + "," + position.y + ")";
	}

}
