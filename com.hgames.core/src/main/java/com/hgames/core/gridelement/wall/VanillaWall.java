package com.hgames.core.gridelement.wall;

import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.monster.IGuardable;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

/**
 * @author smelC
 */
public final class VanillaWall extends IMapCell.Wall {

	protected short bloodSpatter = 0;
	protected short foregroundColor;
	/** The tainting chosen or 0 for none */
	protected short tainting;
	public /*@Nullable*/ Tile alternateTile;

	private static final long serialVersionUID = -2738408100720934907L;

	/**
	 * @param foregroundColor
	 *            An index valid with
	 *            {@link ILevelColors#getWalls(com.hgames.core.level.colors.ILevelColors.Layer)}
	 *            when given FG. 0 is always valid.
	 * @param tainting
	 *            Whether a more tainted texture should be used (if > 0)
	 */
	public VanillaWall(short foregroundColor, short tainting) {
		this.foregroundColor = foregroundColor;
		this.tainting = tainting;
	}

	/** A not tainted wall */
	public VanillaWall(short foregroundColor) {
		this(foregroundColor, (short) 0);
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return bloodSpatter == 0 ? FGColorProviderKind.VANILLA_WALL : FGColorProviderKind.BLOOD_SPATTER;
	}

	public int getForegroundColor() {
		return foregroundColor;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return null;
	}

	@Override
	public char getSymbol() {
		return Constants.WALL;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		final Tile base = getWallTile();
		final boolean classic = cdc.classic();
		if (alternateTile == null) {
			if (classic) {
				stack.push(0 == tainting ? base : base.taint((short) (tainting - 1)), false);
				stack.pushBloodSpatter(bloodSpatter, cdc.getBloodSpatterLevel());
			}
		} else {
			if (classic) stack.push(Tile.FLOOR, false);
			stack.push(alternateTile, cdc.awareImmobileAffected());
		}
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.VANILLA;
	}

	@Override
	public void increaseBloodSpatter() {
		bloodSpatter = increaseBloodSpatter0(bloodSpatter);
	}

	public void setForegroundColor(short colorIdx) {
		this.foregroundColor = colorIdx;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		if (bloodSpatter == 0) {
			return this;
		} else {
			final IBloodSpatterColorProvider bscp = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
			bscp.setSource(FGColorProviderKind.VANILLA_WALL, this);
			return bscp;
		}
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	protected boolean canBeOmittedFromSave() {
		return bloodSpatter == 0 && foregroundColor == 0 && tainting == 0 && alternateTile == null;
	}

}
