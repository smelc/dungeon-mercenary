package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Utils;
import com.hgames.shared.color.ChestColorProvider;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.team.Team;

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
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.CHEST;
	}

	@Override
	public IColorProvider toIColorProvider() {
		return openedByPlayer() ? ChestColorProvider.OPENED : ChestColorProvider.CLOSED;
	}

	@Override
	public IColorProvider getFGColorProvider(Item phantom) {
		return toIColorProvider();
	}

	@Override
	public char getSymbol() {
		return (openedByPlayer && item == null) ? Constants.CHEST_WHITE : Constants.CHEST_BLACK;
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
		return getSymbol();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.CHEST;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return ItemOnRack.telepathyTrigger(item);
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
	public AllTerrainKind getTerrainKind() {
		return AllTerrainKind.CHEST;
	}
}