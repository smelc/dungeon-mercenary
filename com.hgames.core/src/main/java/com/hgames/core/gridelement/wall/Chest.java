package com.hgames.core.gridelement.wall;

import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.Item;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.team.Team;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

/**
 * @author smelC
 */
public final class Chest extends IMapCell.Wall implements IGuardable {

	public final int x;
	public final int y;

	/** The item in the chest, if any */
	protected/* @Nullable */Item item;

	/** Initially the chest is closed */
	protected boolean openedByPlayer = false;

	private static final long serialVersionUID = -9038915855256838938L;

	public Chest(int x, int y, /* @Nullable */Item item) {
		this.x = x;
		this.y = y;
		this.item = item;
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

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.CHEST;
	}

	@Override
	public IGuardable getGuardable() {
		return this;
	}

	@Override
	public GuardableKind getGuardableKind() {
		return GuardableKind.CHEST;
	}

	public/* @Nullable */Item getItem() {
		return item;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.CHEST;
	}

	@Override
	public char getSymbol() {
		// Should be consistent with getFGTile
		return (!openedByPlayer || item != null) ? Constants.CHEST_FILLED : Constants.CHEST_EMPTY;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) stack.push(Tile.FLOOR, false);
		// Should be consistent with getSymbol
		stack.push(openedByPlayer ? (item == null ? Tile.CHEST_EMPTY : Tile.CHEST_FILLED)
				                  : Tile.CHEST_CLOSED,
				   cdc.awareImmobileAffected());
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.CHEST;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	public boolean openedByPlayer() {
		return openedByPlayer;
	}

	public void removeItemFromChest() {
		this.item = null;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return ItemOnWall.telepathyTrigger(item);
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

}