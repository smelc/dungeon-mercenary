package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.monster.IGuardable;
import com.hgames.core.dm.team.Team;

/**
 * @author smelC
 */
public final class Chest extends IMapCell.Wall implements IGuardable {

	public final int x;
	public final int y;

	/** Initially the chest is closed */
	protected boolean openedByPlayer = false;

	/** The item in the chest, if any */
	protected/* @Nullable */Item item;

	private static final long serialVersionUID = -9038915855256838938L;

	public Chest(int x, int y, /* @Nullable */Item item) {
		this.x = x;
		this.y = y;
		this.item = item;
	}

	public boolean openedByPlayer() {
		return openedByPlayer;
	}

	public void addOpenedBy(Team team) {
		switch (team) {
		case NEUTRAL:
		case MONSTERS:
		case PLAYER_ALLIES:
			return;
		case PLAYER:
			openedByPlayer |= true;
			return;
		}
		throw Utils.newUnmatchedISE(team);
	}

	public/* @Nullable */Item getItem() {
		return item;
	}

	public void removeItemFromChest() {
		this.item = null;
	}

	@Override
	public GuardableKind getGuardableKind() {
		return GuardableKind.CHEST;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.CHEST;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.CHEST;
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public char getSymbol() {
		return (!openedByPlayer || item != null) ? Constants.CHEST_FILLED : Constants.CHEST_EMPTY;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.CHEST;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return ItemOnWall.telepathyTrigger(item);
	}

	@Override
	public IGuardable getGuardable() {
		return this;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	@Override
	public RawMapSymbol toRawMapSymbol() {
		return RawMapSymbol.WALL;
	}

}